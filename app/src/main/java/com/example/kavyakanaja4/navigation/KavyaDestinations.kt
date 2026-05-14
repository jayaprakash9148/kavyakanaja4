package com.example.kavyakanaja4.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class KavyaDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : KavyaDestination("home", "Home", Icons.Default.Home)
    data object Poets : KavyaDestination("poets", "Poets", Icons.Default.People)
    data object Favorites : KavyaDestination("favorites", "Favorites", Icons.Default.Favorite)
    data object Settings : KavyaDestination("settings", "Settings", Icons.Default.Settings)

    companion object {
        val bottomItems = listOf(Home, Poets, Favorites, Settings)
    }
}

object KavyaRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val CREATE_ACCOUNT = "create_account"
    const val POEM_ID = "poemId"
    const val POET_ID = "poetId"
    const val POEM_DETAIL = "poem_detail/{$POEM_ID}"
    const val POET_DETAIL = "poet/{$POET_ID}"

    fun poemDetail(poemId: String) = "poem_detail/${Uri.encode(poemId)}"
    fun poetDetail(poetId: String) = "poet/${Uri.encode(poetId)}"
}
