package br.com.encontreinashopee.data.remote

import br.com.encontreinashopee.data.remote.dto.CouponDto
import br.com.encontreinashopee.data.remote.dto.OfferDto
import retrofit2.http.GET

/** Endpoints dos JSONs publicados no GitHub. */
interface AchadinhosApi {

    @GET("ferfilho1310/encontreinashopeeoffers/main/offers.json")
    suspend fun getOffers(): List<OfferDto>

    @GET("ferfilho1310/encontreinashopeeoffers/main/cupons.json")
    suspend fun getCoupons(): List<CouponDto>

    companion object {
        const val BASE_URL = "https://raw.githubusercontent.com/"
    }
}
