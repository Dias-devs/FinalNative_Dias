package com.example.lovewall.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.lovewall.domain.repo.UserRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileView @Inject constructor(
    private val userRepo: UserRepo
) : ViewModel() {
    fun email(): String? = userRepo.currentEmail()
    fun signOut() = userRepo.signOut()
}