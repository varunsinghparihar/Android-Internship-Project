# Android Internship Project  
A single-Activity Android app built with Jetpack Compose, with 4 screens:
1. Home(MainScreen) 
2. List View(ListScreen) 
3. Detail of List Elements(DetailScreen) 
4. Open Links(BrowserScreen)

### Function of each screen 
1. The Home screen is just for navigation between List and Browser Activity.
2. The list fetches posts from the JSONPlaceholder REST API, caches them locally with Room, and keeps working offline.
3. The DetailScreen shows description of selected list element with name of element on top.
4. The BrowserScreen has text field where you can enter the url, and it will open it on browser.

## Screenshots
| Home | List | Offline Error | Detail | Browser |
|------|------|---------------|--------|---------|
| <img width="270" height="549" alt="Screenshot Home" src="https://github.com/user-attachments/assets/109b2b20-ec59-438a-829e-ff3b18370c50" /> | <img width="270" height="549" alt="Screenshot List Screen" src="https://github.com/user-attachments/assets/d0b739ad-1a9d-41ac-9a24-a1d64410597f" /> | <img width="270" height="549" alt="Screenshot Offline List" src="https://github.com/user-attachments/assets/7369f8cc-2f31-47c0-b8e1-d41a13ba1a06" /> | <img width="270" height="549" alt="Screenshot Detail Screen" src="https://github.com/user-attachments/assets/2e03268c-1868-453b-b28b-124c9d3865a8" /> | <img width="270" height="549" alt="Screenshot Browser" src="https://github.com/user-attachments/assets/78fcb4a3-b08c-47b2-9c02-27d1628e8d51" /> |
 
## Features
- All screens are build with Compose Navigation
- Live data from https://jsonplaceholder.typicode.com/posts in ListScreen
- Offline support: the list shows last-synced data without a connection 
- Pull-to-refresh in ListScreen to sync from the API
- Visible loading spinner and error message with Retry when internet is not available while opening first time
- BrowserScreen has implicit intent to open a URL

## Tech Stack
- Kotlin, Jetpack Compose, Navigation Compose
- Retrofit + Gson (networking)
- Room (local database)
- Coroutines and Flow
- ViewModel + StateFlow, `collectAsStateWithLifecycle` (MVVM)
- Manual `ViewModelProvider.Factory` for dependency injection (no Hilt)

## Push notifications (FCM)
- The app registers with FCM on launch and logs the device token (Logcat tag `FCM`).
- `MyFirebaseService` overrides `onNewToken` and `onMessageReceived`, and shows a notification via `NotificationCompat` on the `general_notifications` channel (Android 8+).
- Android 13+: the `POST_NOTIFICATIONS` permission is requested at startup.
- Tapping a notification deep-links to `detail/{postId}`, using the `postId` custom data key. If the user is logged out, they see login first.

### Testing
Sent from Firebase console → Messaging → Compose notification → Send test message (with custom data `postId = 2`):
- Foreground: notification shown ✅
- Background: notification shown in the system tray, tap opens the detail screen ✅
- Killed: notification shown, delivered after a short delay (normal Doze behaviour) ✅

Screenshots: 
| Notification Pannel | App(DetailScreen) |
|---------------------|-------------------|
| <img width="270" height="549" alt="notification" src="https://github.com/user-attachments/assets/5ad78012-8bb1-4c5d-b639-c9fc002288e4" /> | <img width="270" height="549" alt="Screenshot Post 2" src="https://github.com/user-attachments/assets/f6190773-b4ff-4ef0-b2a9-b9b3f2414be6" /> |

## Architecture (MVVM)
```
UI (Compose screens)
   ↓ events        ↑ StateFlow<UiState>
ViewModel (PostViewModel, DetailViewModel)
   ↓
Repository (PostRepository)
   ↓                    ↓
Retrofit (network)    Room (local cache)
```

- Each screen has a ViewModel exposing a StateFlow of Loading / Success / Error.
- Composables only render state and forward events like onRefresh() and onItemClick(id). They never touch Retrofit or Room.
- ViewModels get the PostRepository through a manual ViewModelProvider.Factory. The repository is created once in InternshipApp.
- Room is the single source of truth. A refresh writes API data into Room, and the UI observes Room through a Flow.
- State survives rotation because it lives in the ViewModel, so there is no re-fetch.

## Setup
1. Clone the repo: [`git clone <repo-url>`](https://github.com/varunsinghparihar/Android-Internship-Project.git)
2. Open it in Android Studio.
3. Let Gradle sync, then run on an emulator or device.
4. No API key is needed.

## Project Structure
```
com.example.internship_project/
├── MainActivity.kt
├── MainScreen.kt
├── authentication/
│   ├── Auth repository.kt
│   ├── AuthViewModel.kt
│   ├── GoogleSignIn.kt
│   └── LoginScreen.kt
├── browserActivity/
│   └── BrowserScreen.kt
├── recyclerViewActivity/
│   ├── ListScreen.kt
│   ├── DetailScreen.kt
│   ├── DetailViewModel.kt
│   ├── Factory.kt
│   └── API/
│       ├── Post.kt
│       ├── PostApi.kt (Retrofit interface + RetrofitInstance)
│       ├── PostEntity.kt
│       ├── PostDao.kt
│       ├── AppDatabase.kt
│       ├── PostRepository.kt
│       └── PostViewModel.kt (with PostUiState)
├── InternshipApp.kt
├── MyFirebaseService.kt
├── NotiHelper.kt
└── ui/theme/
```
