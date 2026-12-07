# A.L.T.R.O.N. (AL) — Technical Implementation Plan

## Verified Toolchain & Dependency Compatibility (Dec 2026)

| Component | Version / Coordinate | Rationale |
|---|---|---|
| Android Gradle Plugin (AGP) | `8.10.1` | Stable Kotlin/Compose DSL, zero CI breakage, targets API 35 (OxygenOS 15) |
| Gradle | `8.11.1` | Provisioned via `gradle/actions/setup-gradle@v6` without binary wrapper jar |
| Kotlin & Compose Plugin | `2.1.21` | Full Compose compiler plugin + `kotlinx.serialization` |
| Jetpack Compose BOM | `2025.05.00` | Material 3, Canvas, Animation, Edge-to-Edge |
| Phase 2 Target Brain | `com.google.ai.edge.litertlm:litertlm-android:0.18.0` | Verified on Google Maven (`minSdk 24`, Kotlin Flow streaming, tool use) |
| Phase 3 Target Voice | `k2-fsa/sherpa-onnx` (`sherpa-onnx-2.0.3.aar`) | Open-vocabulary KWS Zipformer + Silero VAD + Indic STT + VITS/Piper TTS |
| Phase 4 Target Memory | `androidx.room:room-*:2.8.5` + EmbeddingGemma 2 | Local ECL personal ontology & 128-768d vector recall |

## Module Dependency Graph (Acyclic)

```
:core (zero UI deps, pure state machine, theme tokens, hardware profiler, permission tiers)
  ▲
  ├── :domain (chat models, FastPathIntentParser, PromptInjectionSanitizer, SpokenTextNormalizer)
  │     ▲
  │     ├── :data (SQLiteOpenHelper local conversation history & audit repository)
  │     ├── :integrations (native Android Intents, AudioManager, CommunicationRouter)
  │     ├── :voice (WakeWordConfig, VoicePipelineContract, Android TTS barge-in adapter)
  │     ├── :memory (Phase 4 ECL & EmbeddingGemma 2 interfaces)
  │     ├── :accessibility (Phase 5 opt-in AccessibilityService scaffolding)
  │     └── :agent (AltronOrchestrator, LocalBrainEngine interface, Phase1DeterministicBrain)
  │           ▲
  │           └── :feature (Jetpack Compose Noir & Surgical Crimson UI, OpticalCore, SafetyDialog, AMOLED overlay)
  │                 ▲
  └─────────────────┴── :app (MainActivity, AltronQuickSettingsTile, AltronMicrophoneService, Adaptive Icon)
```

## Phase 1 Exit Criteria

1. `./gradlew testDebugUnitTest` passes all unit tests across `:core`, `:domain`, and `:agent`.
2. `./gradlew :app:assembleDebug` produces an installable `altron-phase1-debug.apk`.
3. Optical Core renders all 6 states (`OFF`, `STANDBY`, `LISTENING`, `THINKING`, `SPEAKING`, `SAFETY_GATE`) driven by real `AgentStateController` state transitions.
4. Quick Settings Tile toggles foreground microphone service ON/OFF and Notification `STOP` immediately releases the service and returns state to `OFF`.
5. Tier 2 commands (e.g., `"delete temp files"`, `"send WhatsApp to Papa"`) trigger the Tactical Amber `#F59E0B` Safety Gate with explicit `DENY` / `APPROVE` controls and never auto-execute.
