package com.example.my_uth_todo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.example.my_uth_todo.data.UserData

class AuthViewModel : ViewModel() {
    var currentUser by mutableStateOf(UserData())
        private set

    var currentScreen by mutableStateOf(1)
        private set

    init {
        val authUser = FirebaseAuth.getInstance().currentUser
        if (authUser != null) {
            setFirebaseUser(authUser, isGoogleLinked = true)
        } else {
            currentScreen = 1 // Splash / Onboarding
        }
    }

    fun setFirebaseUser(firebaseUser: FirebaseUser, isGoogleLinked: Boolean) {
        val displayName = firebaseUser.displayName
            ?.takeIf { it.isNotBlank() }
            ?: firebaseUser.email?.substringBefore("@")
            ?: "Người dùng"
        val avatarText = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "U" }

        currentUser = UserData(
            name = displayName,
            email = firebaseUser.email.orEmpty(),
            avatarText = avatarText,
            isGoogleLinked = isGoogleLinked
        )
        currentScreen = 6 // HomeScreen
    }

    fun loginAsGuest() {
        currentUser = UserData(
            name = "Khách",
            email = "guest@example.com",
            avatarText = "G",
            isGoogleLinked = false
        )
        currentScreen = 6 // HomeScreen
    }

    fun logout() {
        FirebaseAuth.getInstance().signOut()
        currentUser = UserData()
        currentScreen = 5 // LoginScreen
    }

    fun navigateTo(screen: Int) {
        currentScreen = screen
    }

    fun updateUserData(updated: UserData) {
        currentUser = updated
    }
}
