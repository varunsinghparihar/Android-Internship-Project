# Android Internship Project  
A single-Activity Android app built with Jetpack Compose, with 5 screens:
1. Home(MainScreen) 
2. List View(ListScreen) 
3. Detail of List Elements(DetailScreen) 
4. Open Links(BrowserScreen)
5. Login(LoginScreen)

### Function of each screen 
1. The Home screen is just for navigation between List and Browser Activity.
2. The list fetches posts from the JSONPlaceholder REST API, caches them locally with Room, and keeps working offline.
3. The DetailScreen shows description of selected list element with name of element on top.
4. The BrowserScreen has text field where you can enter the url, and it will open it on browser.
5. The LoginScreen lets the user register or sign in with email and password, or with Google; the rest of the app is only reachable when signed in.

## Screenshots
| Login | Home | List | Offline Error | Detail | Browser |
|-------|------|------|---------------|--------|---------|
| <img width="270" height="549" alt="Screenshot Login Screen" src="https://github.com/user-attachments/assets/029482df-d930-4707-aca6-7ef1e36e8242" /> | <img width="270" height="549" alt="New Screenshot Home" src="https://github.com/user-attachments/assets/b22494d4-81d3-4fb1-ad8d-f0fe8b750faa" /> | <img width="270" height="549" alt="Screenshot List Screen" src="https://github.com/user-attachments/assets/d0b739ad-1a9d-41ac-9a24-a1d64410597f" /> | <img width="270" height="549" alt="Screenshot Offline List" src="https://github.com/user-attachments/assets/7369f8cc-2f31-47c0-b8e1-d41a13ba1a06" /> | <img width="270" height="549" alt="Screenshot Detail Screen" src="https://github.com/user-attachments/assets/2e03268c-1868-453b-b28b-124c9d3865a8" /> | <img width="270" height="549" alt="Screenshot Browser" src="https://github.com/user-attachments/assets/78fcb4a3-b08c-47b2-9c02-27d1628e8d51" /> |
 
## Features
- All screens are built with Compose Navigation
- Live data from https://jsonplaceholder.typicode.com/posts in ListScreen
- Offline support: the list shows last-synced data without a connection 
- Pull-to-refresh in ListScreen to sync from the API
- Visible loading spinner and error message with Retry when internet is not available while opening first time
- BrowserScreen has implicit intent to open a URL
- Email/password and Google sign-in with Firebase Authentication; session persists across restarts
- Push notifications via FCM, triggered by new Firestore documents
- Also sends notification after Login event

## Tech Stack
- Kotlin, Jetpack Compose, Navigation Compose
- Retrofit + Gson (networking)
- Room (local database)
- Coroutines and Flow
- ViewModel + StateFlow, `collectAsStateWithLifecycle` (MVVM)
- Manual `ViewModelProvider.Factory` for dependency injection (no Hilt)
- Firebase Cloud Messaging (push) and Firestore (event source for pushes)
- Node.js + Firebase Admin SDK (`server/`, sends the push when a Firestore document is created)
- Firebase Authentication (email/password and Google Sign-In)

## Authentication
- Two sign-in methods, both through Firebase Authentication: email/password and Google Sign-In.
- Register / login: email users create an account with email and password and can log in with it later. The first Google sign-in creates the user's Firebase account automatically; later sign-ins log in to it.
- Session is persisted across app restarts: Firebase keeps the user signed in; on launch the app checks FirebaseAuth.currentUser and skips the login screen if a user exists.
- Logged-out users are sent to the login screen; logout clears the session.
- Auth state is handled by AuthViewModel (via AuthRepository) with a Loading / Success / Error UI state, including errors like a wrong password or an existing email.

## Authentication flow
1. AuthViewModel.user starts from FirebaseAuth.currentUser and follows an auth-state listener.
2. If the user is null, the app shows LoginScreen. Otherwise it shows the app content.
3. Because Firebase persists the session, a logged-in user skips the login screen on the next launch.
4. Logout calls FirebaseAuth.signOut(), the listener fires, and the app returns to the login screen.

## Notification
### Event-triggered notification (login)
A notification triggered by a real in-app event: login success ("Welcome" for a new user, "Welcome back" for a returning user) and login failure ("Login failed" with the error). AuthViewModel emits a LoginEvent when a sign-in attempt finishes (email sign-up, email login or Google). MainActivity collects it and calls NotiHelper.show(...). It fires only on an actual sign-in, not when the app reopens with a restored session.

Screenshot:
| Login Successful Notification |
|-------------------------------|
| <img width="300" height="619" alt="Notification Login" src="https://github.com/user-attachments/assets/4cacccfa-9887-4b4f-a189-072704128fcd" /> |

### Push notifications (FCM)
- The app registers with FCM on launch and logs the device token (Logcat tag `FCM`).
- `MyFirebaseService` overrides `onNewToken` and `onMessageReceived`, and shows a notification via `NotificationCompat` on the `general_notifications` channel (Android 8+).
- Android 13+: the `POST_NOTIFICATIONS` permission is requested at startup.
- Tapping a notification deep-links to `detail/{postId}`, using the `postId` custom data key. If the user is logged out, they see login first.

### Real event trigger (Firestore → FCM)
Pushes are triggered by a real event: **a new document created in the Firestore `posts` collection**. A small Node service in [`server/`](server/index.js) (Firebase Admin SDK) listens to that collection and, whenever a document is added, sends an FCM message to the device with the `postId` as custom data. Tapping the notification opens `detail/{postId}`.

Flow: `new Firestore document → server/index.js listener → FCM → device notification → tap → DetailScreen`

Document fields: `title` (string), `body` (string), `postId` (number, 1–100).

**How to run the trigger**
1. Firebase console → Project settings → Service accounts → Generate new private key. Save it as `server/serviceAccountKey.json` (git-ignored, never committed).
2. Run the app and copy the FCM token from Logcat (tag `FCM`).
3. In `server/`:
    ```
    npm install
    $env:GOOGLE_APPLICATION_CREDENTIALS="./serviceAccountKey.json"   # PowerShell 
    $env:DEVICE_TOKEN="<token from Logcat>" 
    npm start
    ```
4. Add a document to the `posts` collection in the Firestore console. The script logs `Push sent for doc ...` and the notification appears on the device.

### Testing (real event)
Each test = adding a new `posts` document in Firestore while the server script is running:
- Foreground: notification shown ✅
- Background: notification in the system tray, tap opens the detail screen ✅
- Killed: notification shown after a short delay (normal Doze behaviour), tap opens the detail screen ✅

Screenshots:
| 1. Firestore document (the event) | 2. Server sends the push | 3. Notification received | 4. Detail screen opened |
|---|---|---|---|
| <img width="710" height="491" alt="Firebase Document" src="https://github.com/user-attachments/assets/b6e05527-1731-4b98-a131-db65da31f6a0" /> | <img width="897" height="153" alt="Terminal" src="https://github.com/user-attachments/assets/31854f69-6799-4fab-80a1-a5152ef78eff" /> | <img width="201" height="421" alt="Notification Test" src="https://github.com/user-attachments/assets/3cf71edc-f508-40f2-9add-40bade28b075" /> | <img width="191" height="433" alt="Screenshot Post 6" src="https://github.com/user-attachments/assets/6ce8415c-6d8e-47eb-a066-8e16491a284e" /> |

### Earlier manual test (Firebase console only)
Sent from Firebase console → Messaging → Compose notification → Send test message (with custom data `postId = 2`):
- Foreground: notification shown ✅
- Background: notification shown in the system tray, tap opens the detail screen ✅
- Killed: notification shown, delivered after a short delay (normal Doze behaviour) ✅

Screenshots: 
| Notification Panel | App(DetailScreen) |
|--------------------|-------------------|
| <img width="270" height="549" alt="notification" src="https://github.com/user-attachments/assets/5ad78012-8bb1-4c5d-b639-c9fc002288e4" /> | <img width="270" height="549" alt="Screenshot Post 2" src="https://github.com/user-attachments/assets/f6190773-b4ff-4ef0-b2a9-b9b3f2414be6" /> |

## Architecture (MVVM)
```
UI (Compose screens)
   ↓ events        ↑ StateFlow<UiState>
ViewModel (PostViewModel, DetailViewModel, AuthViewModel)
   ↓
Repository (PostRepository)
   ↓                    ↓
Retrofit (network)    Room (local cache)
```

- Authentication follows the same pattern: LoginScreen → AuthViewModel (UiState) → AuthRepository → Firebase Authentication.
- Each screen has a ViewModel exposing a StateFlow of Loading / Success / Error.
- Composables only render state and forward events like onRefresh() and onItemClick(id). They never touch Retrofit or Room.
- ViewModels get the PostRepository through a manual ViewModelProvider.Factory. The repository is created once in InternshipApp.
- Room is the single source of truth. A refresh writes API data into Room, and the UI observes Room through a Flow.
- State survives rotation because it lives in the ViewModel, so there is no re-fetch.

## Setup
1. Clone the repo: [`git clone <repo-url>`](https://github.com/varunsinghparihar/Android-Internship-Project.git)
2. Open it in Android Studio.
3. Let Gradle sync, then run on an emulator or device.
4. Firebase: is included `app/google-services.json` (Firebase console → Project settings → your Android app) and your debug SHA-1 (needed for Google Sign-In). Under Authentication, enable both Email/Password and Google as sign-in providers.

## Project Structure
```
com.example.internship_project/
├── MainActivity.kt
├── MainScreen.kt
├── InternshipApp.kt
├── MyFirebaseService.kt   (FCM: onNewToken / onMessageReceived)
├── NotiHelper.kt          (notification channel + builder)
├── authentication/
│   ├── AuthRepository.kt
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
└── ui/theme/
```
```
Push trigger (repo root):
server/
├── index.js        (Firestore listener → sends FCM)
└── package.json
```
