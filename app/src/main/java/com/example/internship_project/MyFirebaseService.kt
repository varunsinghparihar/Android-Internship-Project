package com.example.internship_project

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        Log.d("FCM", "New token: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        NotiHelper.show(
            this,
            message.notification?.title ?: message.data["title"],
            message.notification?.body ?: message.data["body"],
            message.data["postId"]
        )
    }
}
