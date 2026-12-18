package br.com.encontreinashopee

import android.content.Intent
import android.os.Bundle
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
        installSplashScreen()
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
    }
}
