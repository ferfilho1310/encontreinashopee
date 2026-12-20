package br.com.encontreinashopee

import android.content.Intent
import android.os.Bundle
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import br.com.encontreinashopee.core.designsystem.theme.AchadinhosTheme
import br.com.encontreinashopee.core.preferences.AppPreferences
import br.com.encontreinashopee.core.util.openUrl
import br.com.encontreinashopee.navigation.AchadinhosApp
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val preferences: AppPreferences by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setOnExitAnimationListener { splash ->
            // Saída da abertura: o detetive cresce um pouco enquanto a tela some.
            splash.iconView.animate()
                .scaleX(1.18f).scaleY(1.18f)
                .setDuration(SPLASH_EXIT_MS)
                .setInterpolator(DecelerateInterpolator())
                .start()
            splash.view.animate()
                .alpha(0f)
                .setDuration(SPLASH_EXIT_MS)
                .withEndAction { splash.remove() }
                .start()
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val showOnboarding = !preferences.hasSeenOnboarding
        setContent {
            AchadinhosTheme {
                AchadinhosApp(
                    showOnboarding = showOnboarding,
                    onOnboardingFinished = { preferences.hasSeenOnboarding = true }
                )
            }
        }

        if (savedInstanceState == null) handleNotificationLink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationLink(intent)
    }

    /** Se a notificação trouxe um link de oferta, abre direto na Shopee. */
    private fun handleNotificationLink(intent: Intent?) {
        val url = intent?.getStringExtra(EXTRA_OFFER_URL) ?: return
        intent.removeExtra(EXTRA_OFFER_URL)
        openUrl(url)
    }

    companion object {
        const val EXTRA_OFFER_URL = "extra_offer_url"
        private const val SPLASH_EXIT_MS = 320L
    }
}
