# EnGuardia — Tu guardián offline contra estafas

Aplicación Android nativa (Kotlin + Jetpack Compose) diseñada para analizar SMS, mensajes de WhatsApp y enlaces sospechosos **100 % en local en tu dispositivo**, sin permisos de red (`INTERNET`), sin servidores remotos y sin telemetría.

## Motor Forense Local (6 Capas)

El analizador (`ScamDetector`) inspecciona primero los *codePoints* Unicode originales (capas 1–4) antes de construir el texto limpio (*skeleton*) para evaluar enlaces y plantillas de fraude:

1. **Capa 1 — ASCII Smuggling (`U+E0000–U+E007F`)**: Detecta etiquetas Unicode invisibles y decodifica el texto oculto.
2. **Capa 2 — Caracteres Invisibles y Espacios Anómalos**: Detecta `ZWSP`, `ZWNJ`, `ZWJ`, *Soft Hyphen*, `BOM`, selectores de variación sospechosos y espacios Unicode no estándar.
3. **Capa 3 — BiDi Spoofing (*Trojan Source*)**: Detecta controles bidireccionales (`U+202A–U+202E`, `U+2066–U+2069`) capaces de invertir visualmente dominios o extensiones.
4. **Capa 4 — Homoglifos y Scripts Mixtos**: Respeta texto normal en español, inglés, alemán y francés, y detecta mezcla o suplantación con alfabetos Cirílico, Griego, Armenio, Cherokee, Rúnico, Fullwidth y Símbolos Alfanuméricos Matemáticos.
5. **Capa 5 — URLs, Punycode y Acortadores**: Detecta `xn--`, dominios no ASCII, IPs directas, acortadores (`bit.ly`, `tinyurl.com`, `t.co`, `cutt.ly`, `rb.gy`, etc.) y TLDs de riesgo (`.xyz`, `.top`, `.vip`, `.click`, etc.).
6. **Capa 6 — Heurística de Smishing (España 2026)**: Evalúa sobre el *skeleton* limpio suplantaciones de DGT, Hacienda, Seguridad Social, Tarjeta Sanitaria, Correos, DHL, SEUR, Bizum y bancos españoles, urgencia, micro-pagos, robo de OTP y el patrón *"hijo en apuros"*.

## Almacenamiento y Privacidad

- **Cero permisos de red**: `AndroidManifest.xml` no declara `INTERNET` ni `ACCESS_NETWORK_STATE`.
- **Base de datos local Room**: El historial de análisis se guarda únicamente en el dispositivo con filtros por nivel de riesgo y búsqueda.
- **DataStore local**: Persiste el estado del tutorial de bienvenida (`enguardia_onboarding_done`).
- **Tipografías offline**: `Plus Jakarta Sans` y `JetBrains Mono` empaquetadas localmente en `app/src/main/res/font/`.

## Compilación de APK y Pruebas

### En AI Studio
- El sistema de compilación genera automáticamente el APK de depuración tras compilar, y puedes descargar el **APK / AAB** desde el menú de ajustes de AI Studio.

### En local o GitHub Actions
Ejecutar las pruebas unitarias del motor forense:
```bash
./gradlew :app:testDebugUnitTest
```

Generar el APK de depuración:
```bash
base64 -d debug.keystore.base64 > debug.keystore
./gradlew :app:assembleDebug
```
El APK generado quedará en `app/build/outputs/apk/debug/app-debug.apk`.

Se incluye además el flujo automático de GitHub Actions en `.github/workflows/build-apk.yml`, que ejecuta los tests y publica el APK como artefacto en cada *push* o *pull request*.

> **Nota sobre iOS (`.ipa`)**: Al haberse implementado de forma nativa para Android en Kotlin y Jetpack Compose, este repositorio compila únicamente binarios Android (`.apk` / `.aab`) y no genera `.ipa` para iOS (lo cual requeriría un proyecto iOS/Xcode independiente o un entorno multiplataforma como Capacitor o Kotlin Multiplatform en macOS).
