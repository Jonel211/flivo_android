package com.flivo.android

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.flivo.core.data.RefreshPolicy
import com.flivo.core.model.Credit
import com.flivo.core.model.Payment
import com.flivo.feature.auth.SplashScreen
import com.flivo.feature.auth.WelcomeScreen
import com.flivo.feature.credits.CreditDetailScreen
import com.flivo.feature.credits.CreditsScreen
import com.flivo.feature.home.HomeScreen
import com.flivo.feature.home.MainTab
import com.flivo.feature.home.MainTabBar
import com.flivo.feature.notifications.NotificationsScreen
import com.flivo.feature.payments.PaymentDetailScreen
import com.flivo.feature.payments.PaymentsScreen
import com.flivo.feature.profile.ChangePasswordScreen
import com.flivo.feature.profile.EditProfileScreen
import com.flivo.feature.profile.MenuScreen
import com.flivo.feature.profile.ProfileScreen
import com.flivo.feature.support.AboutScreen
import com.flivo.feature.support.HelpScreen
import com.flivo.feature.support.PrivacyScreen
import com.flivo.feature.support.TermsScreen
import kotlinx.coroutines.delay

enum class AppPhase {
    SPLASH,
    AUTH,
    MAIN
}

sealed interface MainRoute {
    data object Menu : MainRoute
    data object Notifications : MainRoute
    data class CreditDetail(val credit: Credit) : MainRoute
    data class PaymentDetail(val payment: Payment?) : MainRoute
    data object ChangePassword : MainRoute
    data object EditProfile : MainRoute
    data object Help : MainRoute
    data object About : MainRoute
    data object Terms : MainRoute
    data object Privacy : MainRoute
}

@Composable
fun FlivoAppRoot(container: AppContainer) {
    var phase by remember { mutableStateOf(AppPhase.SPLASH) }

    Crossfade(targetState = phase, label = "AppPhaseCrossfade") { currentPhase ->
        when (currentPhase) {
            AppPhase.SPLASH -> {
                SplashScreen(
                    authService = container.authService,
                    onNavigateToMain = {
                        container.profileStore.reload()
                        phase = AppPhase.MAIN
                    },
                    onNavigateToAuth = {
                        phase = AppPhase.AUTH
                    }
                )
            }

            AppPhase.AUTH -> {
                WelcomeScreen(
                    authService = container.authService,
                    profileStore = container.profileStore,
                    onEnterApp = {
                        phase = AppPhase.MAIN
                    }
                )
            }

            AppPhase.MAIN -> {
                MainAppShell(
                    container = container,
                    onLogout = { phase = AppPhase.AUTH }
                )
            }
        }
    }
}

@Composable
private fun MainAppShell(
    container: AppContainer,
    onLogout: () -> Unit
) {
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    val backStack = remember { mutableStateListOf<MainRoute>() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Sincronización periódica en primer plano
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            container.debtsStore.refresh(container.profileStore)
            container.paymentsStore.refresh()
            while (true) {
                delay(RefreshPolicy.POLLING_INTERVAL_MS)
                container.debtsStore.refresh(container.profileStore)
                container.paymentsStore.refresh()
            }
        }
    }

    // Refrescar al cambiar de pestaña
    LaunchedEffect(activeTab) {
        when (activeTab) {
            MainTab.HOME, MainTab.CREDITS -> container.debtsStore.refresh(container.profileStore)
            MainTab.PAYMENTS -> container.paymentsStore.refresh()
            MainTab.PROFILE -> Unit
        }
    }

    BackHandler(enabled = backStack.isNotEmpty() || activeTab != MainTab.HOME) {
        if (backStack.isNotEmpty()) {
            backStack.removeAt(backStack.lastIndex)
        } else if (activeTab != MainTab.HOME) {
            activeTab = MainTab.HOME
        }
    }

    val currentOverlay = backStack.lastOrNull()
    if (currentOverlay != null) {
        when (currentOverlay) {
            is MainRoute.Menu -> {
                MenuScreen(
                    authService = container.authService,
                    profileStore = container.profileStore,
                    debtsStore = container.debtsStore,
                    paymentsStore = container.paymentsStore,
                    appVersion = "1.0.0",
                    onBack = { backStack.removeAt(backStack.lastIndex) },
                    onGoToProfileTab = {
                        backStack.clear()
                        activeTab = MainTab.PROFILE
                    },
                    onChangePassword = { backStack.add(MainRoute.ChangePassword) },
                    onHelp = { backStack.add(MainRoute.Help) },
                    onAbout = { backStack.add(MainRoute.About) },
                    onTerms = { backStack.add(MainRoute.Terms) },
                    onPrivacy = { backStack.add(MainRoute.Privacy) },
                    onLoggedOut = {
                        backStack.clear()
                        onLogout()
                    }
                )
            }

            is MainRoute.Notifications -> {
                NotificationsScreen(
                    debtsService = container.debtsService,
                    badgeStore = container.badgeStore,
                    onBack = { backStack.removeAt(backStack.lastIndex) }
                )
            }

            is MainRoute.CreditDetail -> {
                CreditDetailScreen(
                    credit = currentOverlay.credit,
                    onBack = { backStack.removeAt(backStack.lastIndex) }
                )
            }

            is MainRoute.PaymentDetail -> {
                PaymentDetailScreen(
                    payment = currentOverlay.payment,
                    profileStore = container.profileStore,
                    onBack = { backStack.removeAt(backStack.lastIndex) }
                )
            }

            is MainRoute.ChangePassword -> {
                ChangePasswordScreen(
                    profileService = container.profileService,
                    onBack = { backStack.removeAt(backStack.lastIndex) }
                )
            }

            is MainRoute.EditProfile -> {
                EditProfileScreen(
                    profileStore = container.profileStore,
                    profileService = container.profileService,
                    onBack = { backStack.removeAt(backStack.lastIndex) }
                )
            }

            is MainRoute.Help -> {
                HelpScreen(onBack = { backStack.removeAt(backStack.lastIndex) })
            }

            is MainRoute.About -> {
                AboutScreen(
                    appVersionDisplay = "Versión 1.0.0",
                    onBack = { backStack.removeAt(backStack.lastIndex) }
                )
            }

            is MainRoute.Terms -> {
                TermsScreen(onBack = { backStack.removeAt(backStack.lastIndex) })
            }

            is MainRoute.Privacy -> {
                PrivacyScreen(onBack = { backStack.removeAt(backStack.lastIndex) })
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                when (activeTab) {
                    MainTab.HOME -> HomeScreen(
                        profileStore = container.profileStore,
                        debtsStore = container.debtsStore,
                        badgeStore = container.badgeStore,
                        storeLinkService = container.storeLinkService,
                        onOpenMenu = { backStack.add(MainRoute.Menu) },
                        onOpenNotifications = { backStack.add(MainRoute.Notifications) }
                    )

                    MainTab.CREDITS -> CreditsScreen(
                        profileStore = container.profileStore,
                        debtsStore = container.debtsStore,
                        badgeStore = container.badgeStore,
                        onOpenMenu = { backStack.add(MainRoute.Menu) },
                        onOpenNotifications = { backStack.add(MainRoute.Notifications) },
                        onSelectCredit = { credit -> backStack.add(MainRoute.CreditDetail(credit)) }
                    )

                    MainTab.PAYMENTS -> PaymentsScreen(
                        paymentsStore = container.paymentsStore,
                        badgeStore = container.badgeStore,
                        onOpenMenu = { backStack.add(MainRoute.Menu) },
                        onOpenNotifications = { backStack.add(MainRoute.Notifications) },
                        onSelectPayment = { payment -> backStack.add(MainRoute.PaymentDetail(payment)) }
                    )

                    MainTab.PROFILE -> ProfileScreen(
                        profileStore = container.profileStore,
                        summaryService = container.summaryService,
                        onOpenMenu = { backStack.add(MainRoute.Menu) },
                        onEditProfile = { backStack.add(MainRoute.EditProfile) }
                    )
                }
            }

            MainTabBar(
                selected = activeTab,
                onSelect = { activeTab = it }
            )
        }
    }
}
