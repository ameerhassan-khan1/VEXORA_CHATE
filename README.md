# Vexora Android Client
Kotlin + Jetpack Compose + Material 3 client for https://vexora-ai-production.up.railway.app/

API: GET /health, POST /chat (session_id, message, optional image_base64), POST /memory (key, value).
No Gemini or Supabase keys are shipped in the Android client.
Build with JDK 17 and Android SDK 35: gradle :app:assembleDebug.
Sessions are cached in Preferences DataStore. Voice input uses Android speech recognition. The supplied backend contract does not expose video calling or streaming.