# Local Model Storage Policy (Keep Weights Out of Git)

Large model binaries (`.litertlm`, `.gguf`, `.onnx`, `.tflite`) are intentionally excluded via `.gitignore`.
Never commit multi-hundred-MB or multi-GB model files into this repository.

## Planned Offline Model Packs (Phases 2–4)

| Phase | Capability | Official Open-Source Target | Device Path on Android |
|---|---|---|---|
| Phase 2 | Local Multimodal Brain (8 GB RAM) | Gemma 4 E2B (LiteRT-LM `.litertlm`) via `litert-community` on Hugging Face | `/sdcard/Android/data/com.altron.ai/files/models/llm/` |
| Phase 2 | Local Multimodal Brain (12 GB RAM) | Gemma 4 E4B (LiteRT-LM `.litertlm`) or Q4 GGUF (`llama.cpp` fallback) | `/sdcard/Android/data/com.altron.ai/files/models/llm/` |
| Phase 3 | Wake-Word Spotter (~3 MB) | `sherpa-onnx-kws-zipformer-gigaspeech-3.3M-2024-01-01` | `/sdcard/Android/data/com.altron.ai/files/models/kws/` |
| Phase 3 | VAD | Silero VAD ONNX (`silero_vad.onnx`) | `/sdcard/Android/data/com.altron.ai/files/models/vad/` |
| Phase 3 | Trilingual Indian STT | AI4Bharat IndicConformer / Whisper-small int8 ONNX | `/sdcard/Android/data/com.altron.ai/files/models/stt/` |
| Phase 3 | Signature Indian TTS | Piper / VITS ONNX (`itantra-tts-onnx` / custom distilled ~60 MB) | `/sdcard/Android/data/com.altron.ai/files/models/tts/` |
| Phase 4 | Local Vector Memory | EmbeddingGemma 2 (165 MB–485 MB modular Apache 2.0) | `/sdcard/Android/data/com.altron.ai/files/models/embed/` |

> **Benchmarking Note:** Real tokens/sec, peak RAM, and thermal throttling must be benchmarked on the OnePlus Nord CE5 (Dimensity 8350 Apex) during Phase 2 before claiming production offline throughput.
