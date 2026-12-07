# A.L.T.R.O.N. (AL) — Adaptive Logic & Tactical Reasoning Operating Network

**A.L.T.R.O.N. (short form: AL)** is a 100% free, open-source, local-first autonomous personal AI assistant built natively for Android (**Kotlin + Jetpack Compose**) with zero mandatory cloud subscriptions, zero WebViews/PWAs, and strict Zero-Trust safety gates.

- **Brand Direction:** Noir & Surgical Crimson (`90% Matte Carbon #09090B · 8% Bone White #F4F4F5 · 2% Surgical Crimson #E11D48`)
- **Primary Target Hardware:** OnePlus Nord CE5 (MediaTek Dimensity 8350 Apex, OxygenOS 15, 8 GB / 12 GB LPDDR5X RAM)
- **Current Milestone:** **Phase 1 — Native Android Foundation**

## Current Phase 1 Status (Honest Engineering Report)

### Working Now in Phase 1 APK
- Native Kotlin + Jetpack Compose Android application (`minSdk 26`, `targetSdk 35`)
- Modular architecture (`:app`, `:core`, `:data`, `:domain`, `:agent`, `:voice`, `:memory`, `:integrations`, `:accessibility`, `:feature`)
- Official **Noir & Surgical Crimson** design system & adaptive Delta-A launcher icon
- Live **Optical Core** (`Compose Canvas`) genuinely wired to the 6-state `AgentStateController`: `OFF`, `STANDBY`, `LISTENING`, `THINKING`, `SPEAKING`, `SAFETY_GATE`
- Minimalist conversation interface with local **SQLite** conversation history & Tier 1 audit log (`:data`)
- **Pure-Black `#000000` AMOLED Hands-Free Overlay**
- **Android Quick Settings Tile** (`ALTRON: ON / OFF`) & **Foreground Microphone Service** with persistent notification and instant `STOP` kill switch
- **Tier 1 Fast Path** native Android actions (timers, alarms, media volume, installed app launches, draft-only email/WhatsApp intents)
- **Zero-Trust Tactical Amber (`#F59E0B`) Tier 2 Safety Gate** for high-impact / external actions
- **Hardware Profiler** detecting OnePlus Nord CE5 RAM tier (8 GB -> Gemma 4 E2B / 12 GB -> Gemma 4 E4B)
- **Offline Data Residency:** Zero `INTERNET` permission in Phase 1; all data stays in app-private storage
- Automated **GitHub Actions CI** compiling, testing, and publishing a direct-download debug `.apk` artifact

### Not Yet Active (Scheduled for Phases 2–6)
- **Phase 2 (Offline AI Brain):** `com.google.ai.edge.litertlm:litertlm-android:0.18.0` (Gemma 4 E2B/E4B) & `llama.cpp` ARM64 NEON runtime weights are **not** bundled or executing inference yet. Phase 1 runs `Phase1DeterministicBrain` and clearly labels itself as deterministic Fast Path + local command engine.
- **Phase 3 (Voice Engine):** `sherpa-onnx` (`sherpa-onnx-2.0.3.aar`) KWS Zipformer, Silero VAD, IndicConformer STT, and custom Indian VITS/Piper TTS are scaffolded behind `VoicePipelineContract`; live wake-word spotting is **not** active until Phase 3 model packs are downloaded.
- **Phase 4 (Memory & Adaptation):** Room + EmbeddingGemma 2 vector graph and JSON workflow compilation are scaffolded in `:memory`.
- **Phase 5 (Android Autonomous Hands):** Opt-in `AccessibilityService` UI automation is scaffolded in `:accessibility` and disabled by default.

## Phone-Only Build Workflow (No Laptop Required)

1. Create a GitHub repository named `ALTRON-AI` from the GitHub mobile app or mobile browser.
2. Push this repository (see `docs/PHONE_ONLY_WORKFLOW.md` for 60-second GitHub Codespaces or Termux steps).
3. Open **Actions → Android Phase 1 Build & APK** in GitHub.
4. Download the `altron-phase1-debug.apk` artifact directly on your OnePlus Nord CE5 and install it.
