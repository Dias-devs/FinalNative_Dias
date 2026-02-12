package com.example.lovewall.domain.repo

import kotlinx.coroutines.flow.Flow

interface UserRepo {
    val authState: Flow<Boolean>
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String)
    fun signOut()
    fun currentEmail(): String?
}