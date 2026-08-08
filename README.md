# Research Assistant

A clean, offline-first **Kotlin** Android app designed to be built and run entirely on your phone with **AIDE** (or AIDE-M / AndroidIDE).

## Features
- Privacy-friendly web search via **DuckDuckGo** (WebView)
- Local research notes (SharedPreferences + JSON)
- Search history
- Share / delete notes
- Material Design UI
- Minimal dependencies – works great on-device

## Screenshots
*(Add your own screenshots after building)*

## Project Structure
```
app/
├── build.gradle
└── src/main/
    ├── AndroidManifest.xml
    ├── java/com/example/researchassistant/
    │   ├── MainActivity.kt
    │   ├── NotesActivity.kt
    │   └── NoteAdapter.kt
    └── res/
        ├── layout/
        │   ├── activity_main.xml
        │   ├── activity_notes.xml
        │   └── item_note.xml
        ├── values/
        │   ├── strings.xml
        │   ├── colors.xml
        │   └── themes.xml
```

## How to Build with AIDE
1. Clone or download this repo to your phone.
2. Open in AIDE → Create / Open project.
3. Sync Gradle.
4. Run on your device.

**Permissions required:** Internet

## Tech Stack
- Kotlin
- AndroidX (AppCompat, Material, RecyclerView, ConstraintLayout)
- WebView for search
- SharedPreferences for notes & history

## License
MIT – free to use and modify.
