# Phone-Only Development & APK Build Guide (Android / OnePlus Nord CE5)

You can build, test, and install A.L.T.R.O.N. APKs directly from your Android smartphone without a laptop.

## Option A: Fastest Method — GitHub Codespaces in Chrome (60 seconds)

1. Open **github.com** in Chrome on your Android phone and create a new empty repository named **`ALTRON-AI`**.
2. Tap **Creating a new file** (create a quick `README.md`) or open **Code → Codespaces → Create codespace on main**.
3. Inside the Codespaces browser editor, drag/upload `ALTRON-AI-phase1.zip` into the file explorer.
4. Open the Codespaces terminal and run:
   ```bash
   unzip -o ALTRON-AI-phase1.zip
   cp -r ALTRON-AI/. .
   rm -rf ALTRON-AI ALTRON-AI-phase1.zip
   git add -A
   git commit -m "feat(phase1): initialize native Android A.L.T.R.O.N. foundation"
   git push origin main
   ```
5. Open the **Actions** tab in GitHub. The workflow **`Android Phase 1 Build & APK`** runs automatically (~3–5 minutes).
6. Once green, scroll to **Artifacts** and tap **`altron-phase1-debug.apk`** to download directly (unzipped via `actions/upload-artifact@v7`).
7. Open the downloaded `.apk` on your OnePlus Nord CE5 and allow **Install unknown apps** for Chrome/Files.

## Option B: Termux on Android

1. Install **Termux** (from F-Droid) on your phone.
2. Run:
   ```bash
   pkg update && pkg install git unzip
   termux-setup-storage
   cp ~/storage/downloads/ALTRON-AI-phase1.zip .
   unzip ALTRON-AI-phase1.zip
   cd ALTRON-AI
   git init -b main
   git add -A
   git commit -m "feat(phase1): native Android foundation"
   git remote add origin https://github.com/<YOUR_USERNAME>/ALTRON-AI.git
   git push -u origin main
   ```

## OxygenOS 15 Setup Checklist (After Installing the APK)

1. **Settings → Apps → App Management → A.L.T.R.O.N. → Battery Usage:** Enable **Allow background activity** and **Allow auto-launch**.
2. Swipe down Quick Settings → Tap the **Edit (pencil)** icon → Drag the **ALTRON** tile into your active Quick Settings panel.
3. Grant **Microphone** and **Notifications** permissions inside ALTRON when enabling standby mode.
