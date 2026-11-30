# Tagesplaner

Planer-App (Aufgaben, Kalender, Fokus-Timer, Statistik) als Android-App.
Die Oberfläche ist eine einzelne HTML-Seite in `app/src/main/assets/index.html`,
die eine WebView lädt. Alle Daten bleiben lokal auf dem Gerät.

## APK herunterladen

Bei jedem Push auf `main` baut GitHub Actions die APK automatisch.

1. Reiter **Releases** öffnen, neuesten Build wählen
2. `app-debug.apk` auf das Handy laden und öffnen
3. Android fragt nach der Erlaubnis, Apps aus dieser Quelle zu installieren: erlauben

Alternativ unter **Actions → APK bauen → Run workflow** manuell starten.

## Selbst bauen

Android Studio öffnen, Ordner wählen, **Build → Build APK(s)**.
