# Bug Tracker — Unit 3 prototype

This is a source project, not a verified Android build. Backend HTTP tests passed in the preparation environment; Android SDK, Gradle and emulator were unavailable. The Git pushes were to a local bare repository, not GitHub. Tags are source snapshots, not certified stable releases.

## Run on Windows
1. Install Android Studio and Python 3. Open this folder in Android Studio (not the app subfolder). Allow Gradle sync and install SDK 35. Use JDK 17 and Gradle 8.9 if prompted; no Gradle wrapper is bundled.
2. In a terminal in this folder run `python server/backend.py`. Keep it running. The emulator connects to the host at 10.0.2.2:8000. HTTP cleartext is enabled for this development-only server; do not use it for production or confidential information.
3. Start an Android emulator and run the app. Create, edit and delete issues; use Refresh to pull remote changes. Disable emulator Wi-Fi/mobile data to test offline operations, then reconnect. Rotate while editing. Inspect Room through App Inspection > Database Inspector. Run RoomTest from app/src/androidTest in Android Studio. Record actual outcomes, not expected outcomes.
4. Run `cd server` then `python test_backend.py` with the other backend stopped. The tests use port 8000 and a temporary database.

## GitHub evidence
Create an empty GitHub repository. In a terminal in this folder run:
```
git remote set-url origin https://github.com/YOUR_USERNAME/bug-tracker.git
git push -u origin main
git push --all origin
git push --tags origin
git log --oneline --graph --all
git ls-remote --heads --tags origin
```
Sign in through Git when prompted. Capture your actual GitHub branches, tags, commits and terminal results. The ZIP includes the local .git history; origin initially points to a local repository on the preparation machine and must be replaced.

## Limitations
The server is a minimal single-team prototype without authentication or conflict versioning; local pending edits take precedence. Drafts use SavedStateHandle, not permanent draft storage. Remote refresh is triggered on resume, manual refresh and local changes. Android compilation, UI, offline synchronization and lifecycle tests still need verification. Git history was created by the assistant as a demonstration; disclose assistance according to university rules. The backend input-validation hotfix is not the hypothetical reconnection fix described in the report.
