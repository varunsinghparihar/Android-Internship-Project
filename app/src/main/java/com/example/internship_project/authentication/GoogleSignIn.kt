package com.example.internship_project.authentication

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

suspend fun getGoogleIdToken(context: Context): String {
    val option = GetSignInWithGoogleOption.Builder("1016892408265-6utjnf3eu861imk29o2lcok5po0b8r7f.apps.googleusercontent.com").build()
    val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
    val cred = CredentialManager.create(context).getCredential(context, request).credential
    require(cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
    return GoogleIdTokenCredential.createFrom(cred.data).idToken
}