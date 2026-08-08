package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Discover : Screen("decouvrir", "Découvrir", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
    object Explore : Screen("explorer", "Explorer", Icons.Filled.Explore, Icons.Outlined.Explore)
    object Favorites : Screen("favoris", "Favoris", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
    object Profile : Screen("profil", "Profil", Icons.Filled.Person, Icons.Outlined.Person)

    companion object {
        val items = listOf(Discover, Explore, Favorites, Profile)
    }
}
