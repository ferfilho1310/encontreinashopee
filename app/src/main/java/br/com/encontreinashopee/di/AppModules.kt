package br.com.encontreinashopee.di

import br.com.encontreinashopee.BuildConfig
import br.com.encontreinashopee.core.analytics.AnalyticsTracker
import br.com.encontreinashopee.core.analytics.FirebaseAnalyticsTracker
import br.com.encontreinashopee.core.preferences.AppPreferences
import br.com.encontreinashopee.core.preferences.SharedAppPreferences
import br.com.encontreinashopee.data.remote.AchadinhosApi
import br.com.encontreinashopee.data.repository.CouponRepositoryImpl
import br.com.encontreinashopee.data.repository.OfferRepositoryImpl
import br.com.encontreinashopee.domain.repository.CouponRepository
import br.com.encontreinashopee.domain.repository.OfferRepository
import br.com.encontreinashopee.domain.usecase.GetCouponsUseCase
import br.com.encontreinashopee.domain.usecase.GetOffersUseCase
import br.com.encontreinashopee.feature.coupons.CouponsViewModel
import br.com.encontreinashopee.feature.offers.OffersViewModel
import com.google.firebase.analytics.FirebaseAnalytics
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.core.module.dsl.factoryOf
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private val IO_DISPATCHER = named("io")

val networkModule = module {
    single {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
                }
            }
            .build()
    }
    single<AchadinhosApi> {
        Retrofit.Builder()
            .baseUrl(AchadinhosApi.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AchadinhosApi::class.java)
    }
}

val dataModule = module {
    single(IO_DISPATCHER) { Dispatchers.IO }
    single<OfferRepository> { OfferRepositoryImpl(get(), get(IO_DISPATCHER)) }
    single<CouponRepository> { CouponRepositoryImpl(get(), get(IO_DISPATCHER)) }
    single<AppPreferences> { SharedAppPreferences(androidContext()) }
    single { FirebaseAnalytics.getInstance(androidContext()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
}

val domainModule = module {
    factoryOf(::GetOffersUseCase)
    factoryOf(::GetCouponsUseCase)
}

val featureModule = module {
    viewModelOf(::OffersViewModel)
    viewModelOf(::CouponsViewModel)
}

val appModules = listOf(networkModule, dataModule, domainModule, featureModule)
