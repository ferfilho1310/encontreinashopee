package br.com.encontreinashopee

import android.app.Application
import br.com.encontreinashopee.di.appModules
import br.com.encontreinashopee.messaging.NotificationChannels
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class AchadinhosApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.ERROR else Level.NONE)
            androidContext(this@AchadinhosApplication)
            modules(appModules)
        }

        NotificationChannels.create(this)

        // O SDK de anúncios recomenda iniciar fora da thread principal.
        appScope.launch { MobileAds.initialize(this@AchadinhosApplication) }
    }
}
