package com.example.internship_project.authentication

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {
    val user: Flow<FirebaseUser?> = callbackFlow {
        val l = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(l)
        awaitClose { auth.removeAuthStateListener(l) }
    }

    suspend fun signUp(e: String, p: String): Boolean =
        auth.createUserWithEmailAndPassword(e, p).await().additionalUserInfo?.isNewUser ?: true

    suspend fun signIn(e: String, p: String): Boolean =
        auth.signInWithEmailAndPassword(e, p).await().additionalUserInfo?.isNewUser ?: false

    suspend fun signInWithGoogle(idToken: String): Boolean =
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
            .await().additionalUserInfo?.isNewUser ?: false

    fun currentName(): String? = auth.currentUser?.let { it.displayName ?: it.email }

    fun signOut() = auth.signOut()
}