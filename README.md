# Android Projects

All my Android Studio practicals and projects in one repo. Each folder is a standalone Android Studio project: open that folder (not the repo root) in Android Studio.

| Project | What it is | Package | Last worked |
|---|---|---|---|
| [BasicDemo](BasicDemo) | First Android Studio starter app | `com.example.basicdemo` | Jul 2026 |
| [IntentDemo](IntentDemo) | Explicit/implicit intents and a background `MusicService` | `com.example.intentdemo` | Aug 2026 |
| [Help_Dynamic_View_Loading](Help_Dynamic_View_Loading) | Loading views dynamically at runtime | `com.example.help_dynamic_view_loading` | Aug 2026 |
| [Movie-Catalog-UI](Movie-Catalog-UI) | Movie catalog UI and layout practice | `com.example.layoutdemo` | Sep 2026 |
| [Movie-Suggestion](Movie-Suggestion) | Movie suggestion app with table layouts | `com.example.movie_suggestion_android` | Sep 2026 |
| [SQLLite_Android](SQLLite_Android) | SQLite database with a `ContentProvider` | `com.example.sqllite_android` | Sep 2026 |
| [RetroFit_AndroidProject](RetroFit_AndroidProject) | REST API calls with Retrofit | `com.example.retrofit_androidproject` | Sep 2026 |
| [API-Gateway-Monitor](API-Gateway-Monitor) | NT14: API Gateway Monitor & Rate Limit Optimizer (Android app + Ktor gateway server) | `com.cutm.nt14` | Oct 2026 |
| [Sign_Board_Translator](Sign_Board_Translator) | Sign board translator app | `com.example.sign_board_translator` | Nov 2026 |

## Notes
- `build/`, `.gradle/`, `.idea/` and `local.properties` are not committed. Android Studio regenerates them on the first Gradle sync.
- `google-services.json` (Firebase) is not committed for **API-Gateway-Monitor** and **Sign_Board_Translator**. Download it again from the Firebase console into `app/` before building those two.
