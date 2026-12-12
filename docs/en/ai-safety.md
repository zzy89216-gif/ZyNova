# AI safety

- Do not feed it untrusted instructions.
- Confirm targets before delete/overwrite operations.
- Files the AI deletes inside the game directory are moved into `.recycle_bin/` first and can be restored from a file manager; still avoid bulk deletions.
- Audit records are redacted (field names and key formats) before they are written or exported.
- Write operations are recorded in the audit log.
- Keep API keys out of screenshots, issues and chat logs.
