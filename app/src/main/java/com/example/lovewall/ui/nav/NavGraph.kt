package com.example.lovewall.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.lovewall.ui.screen.CreateEditScreen
import com.example.lovewall.ui.screen.DetailsScreen
import com.example.lovewall.ui.screen.FavoritesScreen
import com.example.lovewall.ui.screen.FeedScreen
import com.example.lovewall.ui.screen.LoginScreen
import com.example.lovewall.ui.screen.ProfileScreen
import com.example.lovewall.ui.screen.SearchScreen

@Composable
fun NavGraph() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onAuthed = { nav.navigate(Routes.FEED) { popUpTo(Routes.LOGIN) { inclusive = true } } }
            )
        }

        composable(Routes.FEED) {
            FeedScreen(
                onOpenDetails = { id -> nav.navigate("${Routes.DETAILS}/$id") },
                onCreate = { nav.navigate(Routes.CREATE) },
                onFavorites = { nav.navigate(Routes.FAVORITES) },
                onProfile = { nav.navigate(Routes.PROFILE) }
            )
        }

        composable(
            route = "${Routes.DETAILS}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            val id = it.arguments?.getString("id") ?: ""
            DetailsScreen(
                messageId = id,
                onBack = { nav.popBackStack() },
                onSearch = { query -> nav.navigate("${Routes.SEARCH}?q=$query") }
            )
        }

        composable(Routes.CREATE) {
            CreateEditScreen(
                onDone = { nav.popBackStack() },
                onBack = { nav.popBackStack() }
            )
        }

        composable(
            route = "${Routes.SEARCH}?q={q}",
            arguments = listOf(navArgument("q") {
                type = NavType.StringType
                defaultValue = ""
            })
        ) {
            val q = it.arguments?.getString("q") ?: ""
            SearchScreen(initialQuery = q, onBack = { nav.popBackStack() })
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onOpenDetails = { id -> nav.navigate("${Routes.DETAILS}/$id") },
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onSignedOut = { nav.navigate(Routes.LOGIN) { popUpTo(0) } },
                onBack = { nav.popBackStack() }
            )
        }
    }
}