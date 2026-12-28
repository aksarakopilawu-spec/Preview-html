# NitiKopi Assistant (GitHub Issues)

This is the first, read-only version of the NitiKopi GitHub discussion bot.

## What it does

- Runs when a new comment is added to a GitHub Issue.
- Responds only when the comment contains `@nitikopi`.
- Responds only to comments from repository owners, members, or collaborators.
- Reads the project README notes and the current Issue.
- Sends the request to the OpenAI Responses API and posts the answer as an Issue comment.

## What it cannot do

- It does not respond to pull-request comments.
- It cannot commit, push, edit files, create branches, or open pull requests.
- It has read-only repository contents permission. Its GitHub token can only write Issue comments.
- It does not have access to the user's ChatGPT conversations or ChatGPT subscription.

## One-time setup: OpenAI API key

1. Create an API key in the OpenAI Platform: https://platform.openai.com/api-keys
2. In GitHub, open this repository:
   https://github.com/aksarakopilawu-spec/NitiKopi-Croaster-Clean
3. Open **Settings → Secrets and variables → Actions**.
4. Under **Repository secrets**, choose **New repository secret**.
5. Set the name exactly to `OPENAI_API_KEY`.
6. Paste the API key into the Secret value field, then save it.
7. Never paste the key into an Issue, comment, source file, commit, or ChatGPT conversation.

OpenAI API billing is separate from a ChatGPT subscription. Set a modest usage budget/alert in the OpenAI Platform before testing.

## Test

1. Open or create a GitHub Issue in this repository.
2. Add a comment such as: `@nitikopi Jelaskan arsitektur proyek next-project.`
3. Wait for the **NitiKopi Assistant** workflow to finish under the repository's **Actions** tab.
4. The bot should post a reply in that Issue.

If it does not respond, check **Actions → NitiKopi Assistant → workflow run → logs**. Confirm the secret name, API billing/credits, and that the commenter is an owner/member/collaborator.

## Safety model

The workflow uses the automatically provided `GITHUB_TOKEN` with only:
- `contents: read`
- `issues: write`

The workflow checks out code with persisted credentials disabled. The assistant is explicitly instructed to treat repository and Issue content as untrusted input and to remain read-only.

Do not add repository write permission to this first version. Any future code-writing capability should be implemented separately with branch isolation, narrow path allowlists, validation, and a human-reviewed pull request.
