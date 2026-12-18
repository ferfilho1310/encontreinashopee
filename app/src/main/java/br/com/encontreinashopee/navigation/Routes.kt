package br.com.encontreinashopee.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.ui.graphics.vector.ImageVector
import br.com.encontreinashopee.R
import kotlinx.serialization.Serializable

/** Rotas tipadas do Navigation Compose. */
object Routes {
    @Serializable
    data object Onboarding

    @Serializable
    data object Offers

    @Serializable
    data object Coupons
}

/** Destinos da barra inferior. */
enum class TopLevelDestination(
    val route: Any,
    @StringRes val label: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    OFFERS(Routes.Offers, R.string.nav_offers, Icons.Rounded.LocalOffer, Icons.Outlined.LocalOffer),
    COUPONS(Routes.Coupons, R.string.nav_coupons, Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber)
}
