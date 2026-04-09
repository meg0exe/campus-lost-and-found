package com.campuslostandfound.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.campuslostandfound.ui.screens.additem.AddItemScreen
import com.campuslostandfound.ui.screens.admin.AdminScreen
import com.campuslostandfound.ui.screens.auth.LoginScreen
import com.campuslostandfound.ui.screens.auth.RegisterScreen
import com.campuslostandfound.ui.screens.chat.ChatScreen
import com.campuslostandfound.ui.screens.home.HomeScreen
import com.campuslostandfound.ui.screens.itemdetail.ItemDetailScreen
import com.campuslostandfound.ui.screens.messages.MessagesScreen
import com.campuslostandfound.ui.screens.myposts.MyPostsScreen
import com.campuslostandfound.ui.screens.profile.ProfileScreen
import com.campuslostandfound.ui.screens.search.SearchScreen
import com.campuslostandfound.viewmodel.AuthViewModel

object Routes {
    const val LOGIN      = "login"
    const val REGISTER   = "register"
    const val HOME       = "home"
    const val SEARCH     = "search"
    const val ADD_ITEM   = "add_item"
    const val MY_POSTS   = "my_posts"
    const val MESSAGES   = "messages"
    const val PROFILE    = "profile"
    const val ADMIN      = "admin"
    const val ITEM_DETAIL = "item/{itemId}"
    const val CHAT       = "chat/{itemId}/{itemTitle}/{ownerEmail}"

    fun itemDetail(id: String) = "item/$id"
    fun chat(itemId: String, itemTitle: String, ownerEmail: String) =
        "chat/$itemId/${itemTitle.replace("/", "-")}/$ownerEmail"
}

@Composable
fun AppNavigation() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Routes.HOME else Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onGoRegister   = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onGoLogin = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onItemClick    = { navController.navigate(Routes.itemDetail(it)) },
                onNavigate     = { navController.navigate(it) },
                onLogout       = { authViewModel.logout(context) { navController.navigate(Routes.LOGIN) { popUpTo(0) } } }
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onItemClick = { navController.navigate(Routes.itemDetail(it)) },
                onBack      = { navController.popBackStack() }
            )
        }
        composable(Routes.ADD_ITEM) {
            AddItemScreen(
                onBack    = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }
        composable(Routes.MY_POSTS) {
            MyPostsScreen(
                onItemClick = { navController.navigate(Routes.itemDetail(it)) },
                onBack      = { navController.popBackStack() }
            )
        }
        composable(Routes.MESSAGES) {
            MessagesScreen(
                onChatOpen = { itemId, title, email -> navController.navigate(Routes.chat(itemId, title, email)) },
                onBack     = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.ITEM_DETAIL,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStack ->
            val itemId = backStack.arguments?.getString("itemId") ?: ""
            ItemDetailScreen(
                itemId     = itemId,
                onBack     = { navController.popBackStack() },
                onContact  = { iId, title, email -> navController.navigate(Routes.chat(iId, title, email)) }
            )
        }
        composable(
            route = Routes.CHAT,
            arguments = listOf(
                navArgument("itemId")    { type = NavType.StringType },
                navArgument("itemTitle") { type = NavType.StringType },
                navArgument("ownerEmail"){ type = NavType.StringType }
            )
        ) { backStack ->
            ChatScreen(
                itemId     = backStack.arguments?.getString("itemId") ?: "",
                itemTitle  = backStack.arguments?.getString("itemTitle") ?: "",
                ownerEmail = backStack.arguments?.getString("ownerEmail") ?: "",
                onBack     = { navController.popBackStack() }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack   = { navController.popBackStack() },
                onNavigateToAdmin = { navController.navigate(Routes.ADMIN) },
                onLogout = { authViewModel.logout(context) { navController.navigate(Routes.LOGIN) { popUpTo(0) } } }
            )
        }
        composable(Routes.ADMIN) {
            AdminScreen(onBack = { navController.popBackStack() })
        }
    }
}
