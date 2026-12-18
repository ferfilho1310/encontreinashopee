package br.com.encontreinashopee.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.encontreinashopee.core.designsystem.component.FloatingBarMargin
import br.com.encontreinashopee.core.designsystem.component.FloatingTabBar
import br.com.encontreinashopee.core.designsystem.component.FloatingTabItem
import br.com.encontreinashopee.core.designsystem.component.LocalFloatingBarPadding
import br.com.encontreinashopee.feature.coupons.CouponsRoute
import br.com.encontreinashopee.feature.offers.OffersRoute
import br.com.encontreinashopee.feature.onboarding.OnboardingScreen

/**
 * Estrutura do app: navegação e barra de abas flutuante.
 * O conteúdo ocupa a tela inteira e passa por baixo da barra; os anúncios ficam intercalados nas listas.
 */
@Composable
fun AchadinhosApp(
    showOnboarding: Boolean,
    onOnboardingFinished: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevel = TopLevelDestination.entries.any { currentDestination.isOn(it) }
    val density = LocalDensity.current
    var bottomOverlayHeight by remember { mutableStateOf(0.dp) }

    if (isTopLevel) RequestNotificationPermission()

    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalFloatingBarPadding provides if (isTopLevel) bottomOverlayHeight else 0.dp
        ) {
            NavHost(
                navController = navController,
                startDestination = if (showOnboarding) Routes.Onboarding else Routes.Offers,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                modifier = Modifier.fillMaxSize()
            ) {
                composable<Routes.Onboarding> {
                    OnboardingScreen(
                        onContinue = {
                            onOnboardingFinished()
                            navController.navigate(Routes.Offers) {
                                popUpTo<Routes.Onboarding> { inclusive = true }
                            }
                        }
                    )
                }
                composable<Routes.Offers> { OffersRoute() }
                composable<Routes.Coupons> { CouponsRoute() }
            }
        }

        AnimatedVisibility(
            visible = isTopLevel,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { bottomOverlayHeight = with(density) { it.height.toDp() } }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                FloatingTabBar(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = FloatingBarMargin)
                ) {
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = currentDestination.isOn(destination)
                        FloatingTabItem(
                            selected = selected,
                            onClick = { navController.navigateToTopLevel(destination) },
                            icon = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            label = stringResource(destination.label)
                        )
                    }
                }
            }
        }
    }
}

private fun NavDestination?.isOn(destination: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(destination.route::class) } == true

private fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        // A aba de ofertas é a base da pilha: voltar sempre leva para ela.
        popUpTo<Routes.Offers> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Pede permissão de notificação (Android 13+) quando o usuário chega às telas principais. */
@Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
