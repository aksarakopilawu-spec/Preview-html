# NitiKopi Croaster — Next Project

This folder is a separate workspace for the next development scope. Existing stable firmware, dashboard, and project files are not to be overwritten by work in this folder.

## Scope

1. **Dashboard V1.1 refinement**
   - Use the latest user-approved compact portrait mobile mockup as the visual baseline.
   - Preserve the approved layout details; do not redesign from memory or approximation.

2. **Roast session lifecycle**
   - START begins telemetry/session recording before CHARGE.
   - The main roasting timer starts at CHARGE, not START.
   - Keep the existing Croaster phase and roast-timing behavior compatible.
   - DROP ends roasting but does not finalize the session.
   - WAITING YIELD allows cooling and actual roastbean weighing.
   - FINALIZE confirms roastbean yield, calculates weight loss, and assigns the editable roast profile classification.

3. **DC igniter control**
   - Add ESP32 DevKit V1 control through an optocoupler module.
   - Momentary / hold-to-run behavior: output active only while pressed; release or fault makes it inactive.
   - Design and test fail-safe behavior and power isolation before operation.

4. **Automatic Google Drive PDF archive**
   - Generate the final roast report only after yield is entered and confirmed.
   - Upload the PDF to the user's Google Drive through a secure intermediary such as Google Apps Script.
   - Keep Google credentials off the ESP32.
   - Show roast report history in the dashboard; opening a report should open its Google Drive file.
   - Retain a retry/pending path for offline or failed uploads.

## Architecture constraints

- Preserve Croaster compatibility and WebSocket port 81 unless explicitly approved otherwise.
- Keep the dashboard HTML in the existing single active ESP32 SPIFFS slot.
- Keep roast-session persistence in the browser/phone (localStorage), not ESP32 SPIFFS.
- Do not store PDF archives on ESP32.
- Preserve existing stable files and backups. Prefer new files in this folder; inspect before any change to existing files.
- TFT work is complete and is outside this next-project scope.

## Status

Planning / workspace created. No firmware or dashboard implementation has been changed by creating this folder.
