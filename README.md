# SHINIGAMI GUILD BOT — Companion App

This is a native Android Java starter project for a Free Fire guild companion.

## Included
- Guild UID and Player UID fields
- Local player-entry counter
- Activity log and manual request-status tracking
- Button to launch the installed official Free Fire / Free Fire MAX app
- GitHub Actions workflow that builds a debug APK

## Important limitation
This app does **not** connect to Garena's private game servers, automate game actions, send guild invitations, or join players automatically. It opens the official game so the user can complete permitted actions inside the game, then record the status here. Do not share game passwords, OTPs, session tokens, or account credentials with third-party tools.

## Build APK on GitHub
1. Open **Actions** and run **Build Android APK** (or push to `main`).
2. Open the completed workflow run and download artifact `SHINIGAMI-GUILD-BOT-debug`.
3. Extract the artifact and install `app-debug.apk` on your Android phone.

Package: `com.shinigami.guildbot`
Min SDK: 23 • Compile/Target SDK: 35
