# Berea

Aplicación Android nativa (Kotlin + Jetpack Compose) de trivia y estudio bíblico por niveles y cartillas, con Biblia RV1960 integrada offline y curación colaborativa administrada. Inspirada en *Hechos 17:11*.

## Características principales
- **Autenticación y roles:** Firebase Auth (Google Sign-In + Correo/Contraseña + recuperación de clave) con perfiles en Firestore (`usuarios/{uid}`) y rol `usuario` / `admin`.
- **Panel Admin integrado:** toggle global de pista bíblica (`config/app.pistaBiblicaHabilitada`), revisión de sugerencias/correcciones (`sugerencias/{id}`) y edición directa de preguntas, respuestas, explicaciones y las 12 categorías oficiales subiendo la versión del volumen.
- **Arquitectura Offline-First:** Room (`berea_db`) como fuente de verdad local para las preguntas descargadas y los 31,210 versículos de la Biblia RV1960.
- **Diseño Color-Block Juvenil Plano:** colores sólidos sin degradados, encabezados con onda orgánica SVG, tipografías **Fredoka** + **Nunito**, modo claro/oscuro cálido y personajes ilustrados en WebP local.

## Stack técnico
- **Android:** Kotlin `2.2.10`, AGP `9.4.0`, Jetpack Compose + Material 3, Navigation Compose, Room `2.6.1` (KSP), Credential Manager.
- **Backend:** Firebase BoM `34.19.0` (Authentication + Cloud Firestore).
- **Paquete:** `com.chalco.jose.berea`

## Configuración local
1. Coloca tu `app/google-services.json` generado desde tu proyecto Firebase (con SHA-1 y SHA-256 de debug registrados).
2. Habilita **Authentication → Sign-in method → Correo electrónico/Contraseña** y **Google** en Firebase Console.
3. Despliega reglas con `firebase deploy --only firestore:rules`.
4. Compila con `./gradlew assembleDebug`.
