package com.example.kavyakanaja4.model

data class UserSession(
    val isLoading: Boolean = true,
    val isLoggedIn: Boolean = false,
    val name: String = "",
    val email: String = "",
    val favoritePoemIds: Set<String> = emptySet(),
    val darkMode: Boolean = false
)

data class AuthFormState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val errorMessage: String? = null
)

data class AudioState(
    val poemId: String? = null,
    val isPlaying: Boolean = false,
    val progressMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)
