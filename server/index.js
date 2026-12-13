// Real-event push trigger:
// when a new document is added to the Firestore "posts" collection,
// send an FCM push to the device. Tapping it opens detail/{postId}.

const admin = require("firebase-admin");

// Uses the service account key pointed to by GOOGLE_APPLICATION_CREDENTIALS
admin.initializeApp({ credential: admin.credential.applicationDefault() });

const db = admin.firestore();
const messaging = admin.messaging();

const DEVICE_TOKEN = process.env.DEVICE_TOKEN; // copy from Logcat (your app logs it)
const CHANNEL_ID = process.env.CHANNEL_ID;     // optional: your notification channel id

if (!DEVICE_TOKEN) {
  console.error("Set DEVICE_TOKEN (the FCM token your app logs on launch).");
  process.exit(1);
}

let firstSnapshot = true;

db.collection("posts").onSnapshot(
  (snapshot) => {
    // The first snapshot contains all existing docs; ignore them.
    if (firstSnapshot) {
      firstSnapshot = false;
      console.log(`Listening for new posts (${snapshot.size} existing ignored)...`);
      return;
    }

    snapshot.docChanges().forEach(async (change) => {
      if (change.type !== "added") return;

      const post = change.doc.data();
      const postId = String(post.postId ?? 1); // JSONPlaceholder id the app can open

      const message = {
        token: DEVICE_TOKEN,
        notification: {
          title: post.title ?? "New post",
          body: post.body ?? "Tap to read it",
        },
        data: { postId }, // same key the console custom data used
        android: {
          priority: "high",
          ...(CHANNEL_ID && { notification: { channelId: CHANNEL_ID } }),
        },
      };

      try {
        const id = await messaging.send(message);
        console.log(`Push sent for doc ${change.doc.id} (postId ${postId}):`, id);
      } catch (err) {
        console.error("FCM send failed:", err.message);
      }
    });
  },
  (err) => console.error("Firestore listener error:", err)
);
