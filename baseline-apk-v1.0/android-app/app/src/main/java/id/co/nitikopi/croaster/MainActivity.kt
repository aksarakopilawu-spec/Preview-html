package id.co.nitikopi.croaster

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import java.io.IOException

class MainActivity : Activity() {
    companion object {
        private const val REQUEST_CREATE_TREE = 1002
        private const val PREFS_NAME = "nitikopi_storage"
        private const val PREF_TREE_URI = "roasting_archive_tree_uri"
        private const val APP_FOLDER = "NitiKopi"
        private const val ARCHIVE_FOLDER = "Roasting Archive"
    }

    private lateinit var webView: WebView
    private var pendingPdfBytes: ByteArray? = null
    private var pendingPdfName: String? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = 0
        window.statusBarColor = android.graphics.Color.rgb(33, 26, 22)
        window.navigationBarColor = android.graphics.Color.rgb(33, 26, 22)

        webView = WebView(this)
        webView.setBackgroundColor(android.graphics.Color.rgb(33, 26, 22))
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.allowContentAccess = true
        webView.settings.javaScriptCanOpenWindowsAutomatically = false
        webView.settings.setSupportMultipleWindows(false)
        webView.settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        webView.webChromeClient = WebChromeClient()
        webView.addJavascriptInterface(AndroidBridge(), "NitiKopiAndroid")
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url ?: return false
                return !(url.scheme == "file" || url.scheme == "http" || url.scheme == "https")
            }
        }
        setContentView(webView)
        if (savedInstanceState == null) {
            webView.loadUrl("file:///android_asset/dashboard.html")
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private inner class AndroidBridge {
        @JavascriptInterface
        fun isDemoBuild(): Boolean = BuildConfig.DEMO_MODE

        @JavascriptInterface
        fun savePdf(base64Data: String, requestedName: String) {
            try {
                val bytes = Base64.decode(base64Data, Base64.DEFAULT)
                val safeName = requestedName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .let { if (it.endsWith(".pdf", ignoreCase = true)) it else "$it.pdf" }
                runOnUiThread {
                    val treeUri = getSavedTreeUri()
                    if (treeUri == null) {
                        pendingPdfBytes = bytes
                        pendingPdfName = safeName
                        chooseArchiveFolder()
                    } else {
                        savePdfToArchive(treeUri, bytes, safeName)
                    }
                }
            } catch (error: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "PDF gagal diproses: ${error.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        @JavascriptInterface
        fun changePdfStorageLocation() {
            runOnUiThread { chooseArchiveFolder() }
        }
    }

    private fun getSavedTreeUri(): Uri? {
        val value = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(PREF_TREE_URI, null)
            ?: return null
        return runCatching { Uri.parse(value) }.getOrNull()
    }

    private fun chooseArchiveFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try {
            startActivityForResult(intent, REQUEST_CREATE_TREE)
        } catch (error: Exception) {
            pendingPdfBytes = null
            pendingPdfName = null
            Toast.makeText(this, "Tidak bisa membuka pemilih kartu SD: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_CREATE_TREE) return
        val bytes = pendingPdfBytes
        val name = pendingPdfName
        pendingPdfBytes = null
        pendingPdfName = null
        if (resultCode != RESULT_OK || data?.data == null) {
            Toast.makeText(this, "Pemilihan folder dibatalkan. PDF belum disimpan.", Toast.LENGTH_SHORT).show()
            return
        }
        val treeUri = data.data!!
        try {
            val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            contentResolver.takePersistableUriPermission(treeUri, flags)
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                .putString(PREF_TREE_URI, treeUri.toString())
                .apply()
            Toast.makeText(this, "Lokasi arsip NitiKopi tersimpan.", Toast.LENGTH_SHORT).show()
            if (bytes != null && name != null) savePdfToArchive(treeUri, bytes, name)
        } catch (error: Exception) {
            Toast.makeText(this, "Izin penyimpanan gagal: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun findOrCreateDirectory(parentUri: Uri, name: String): Uri {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            parentUri,
            DocumentsContract.getTreeDocumentId(parentUri)
        )
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIndex = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex) == name &&
                    cursor.getString(mimeIndex) == DocumentsContract.Document.MIME_TYPE_DIR) {
                    return DocumentsContract.buildDocumentUriUsingTree(parentUri, cursor.getString(idIndex))
                }
            }
        }
        return DocumentsContract.createDocument(
            contentResolver, parentUri, DocumentsContract.Document.MIME_TYPE_DIR, name
        ) ?: throw IOException("Gagal membuat folder $name")
    }

    private fun savePdfToArchive(treeUri: Uri, bytes: ByteArray, fileName: String) {
        try {
            val rootId = DocumentsContract.getTreeDocumentId(treeUri)
            val rootDocument = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootId)
            val appFolder = findOrCreateDirectory(rootDocument, APP_FOLDER)
            val archiveFolder = findOrCreateDirectory(appFolder, ARCHIVE_FOLDER)
            val target = DocumentsContract.createDocument(
                contentResolver, archiveFolder, "application/pdf", fileName
            ) ?: throw IOException("Gagal membuat file PDF")
            contentResolver.openOutputStream(target, "w")?.use { it.write(bytes) }
                ?: throw IOException("Tidak bisa membuka file tujuan")
            Toast.makeText(this, "PDF tersimpan di kartu SD/NitiKopi/Roasting Archive.", Toast.LENGTH_LONG).show()
        } catch (error: Exception) {
            Toast.makeText(this, "Gagal menyimpan PDF: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
