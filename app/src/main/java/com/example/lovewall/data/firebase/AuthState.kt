package com.example.lovewall.data.firebase

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

fun FirebaseAuth.authStateFlow() = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser?.uid)
    }
    addAuthStateListener(listener)
    trySend(currentUser?.uid)
    awaitClose { removeAuthStateListener(listener) }
}