package com.example.walletapp.ui.nav

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.walletapp.data.repo.WalletRepository
import com.example.walletapp.ui.screens.cards.CardsScreen
import com.example.walletapp.ui.screens.dashboard.DashboardScreen
import com.example.walletapp.ui.screens.landing.LandingScreen
import com.example.walletapp.ui.screens.payments.PaymentsScreen
import com.example.walletapp.ui.screens.profile.ProfileScreen
import com.example.walletapp.ui.screens.received.ReceivedScreen
import com.example.walletapp.ui.screens.send.SendMoneyScreen

object Routes {
    const val LANDING = "landing"
    const val DASHBOARD = "dashboard"
    const val PAYMENTS = "payments"
    const val RECEIVED = "received"
    const val PROFILE = "profile"
    const val CARDS = "cards"
    const val SEND = "send"
}

private data class BottomDest(val route: String, val label: String, val icon: ImageVector)

private val bottomDests = listOf(
    BottomDest(Routes.DASHBOARD, "Home", Icons.Rounded.Home),
    BottomDest(Routes.PAYMENTS, "Payments", Icons.Rounded.ReceiptLong),
    BottomDest(Routes.RECEIVED, "Received", Icons.Rounded.NorthWest),
    BottomDest(Routes.CARDS, "Cards", Icons.Rounded.CreditCard),
    BottomDest(Routes.PROFILE, "Profile", Icons.Rounded.Person)
)

@Composable
fun WalletNavGraph(
    repo: WalletRepository,
    darkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = bottomDests.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    bottomDests.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(Routes.DASHBOARD) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(dest.icon, contentDescription = dest.label)
                            },
                            label = { Text(dest.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (showBottomBar) {
                androidx.compose.material3.ExtendedFloatingActionButton(
                    onClick = { navController.navigate(Routes.SEND) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    androidx.compose.material3.Icon(
                        Icons.Rounded.NorthWest,
                        contentDescription = null
                    )
                    androidx.compose.material3.Text("  Send")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LANDING,
            modifier = Modifier.padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp),
            enterTransition = {
                slideInHorizontally(tween(340)) { it / 4 } + fadeIn(tween(340))
            },
            exitTransition = {
                slideOutHorizontally(tween(300)) { -it / 6 } + fadeOut(tween(280))
            },
            popEnterTransition = {
                slideInHorizontally(tween(340)) { -it / 6 } + fadeIn(tween(340))
            },
            popExitTransition = {
                slideOutHorizontally(tween(300)) { it / 4 } + fadeOut(tween(280))
            }
        ) {
            composable(Routes.LANDING, enterTransition = { fadeIn(tween(400)) }) {
                LandingScreen(
                    onGetStarted = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LANDING) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                Routes.DASHBOARD,
                enterTransition = { fadeIn(tween(400)) }
            ) {
                DashboardScreen(
                    repo = repo,
                    onSeeAll = { navController.navigate(Routes.PAYMENTS) },
                    onSend = { navController.navigate(Routes.SEND) }
                )
            }
            composable(Routes.PAYMENTS) {
                PaymentsScreen(repo)
            }
            composable(Routes.RECEIVED) {
                ReceivedScreen(repo)
            }
            composable(Routes.CARDS) {
                CardsScreen(repo)
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    repo = repo,
                    darkTheme = darkTheme,
                    onToggleTheme = onToggleTheme
                )
            }
            composable(
                Routes.SEND,
                enterTransition = {
                    slideInVertically(tween(380)) { it } + fadeIn(tween(320))
                },
                exitTransition = { fadeOut(tween(220)) },
                popEnterTransition = { fadeIn(tween(320)) },
                popExitTransition = {
                    slideOutVertically(tween(340)) { it } + fadeOut(tween(300))
                }
            ) {
                SendMoneyScreen(
                    repo = repo,
                    onDone = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
