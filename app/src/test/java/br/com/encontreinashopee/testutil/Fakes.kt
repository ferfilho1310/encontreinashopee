package br.com.encontreinashopee.testutil

import br.com.encontreinashopee.core.analytics.AnalyticsTracker
import br.com.encontreinashopee.domain.model.Coupon
import br.com.encontreinashopee.domain.model.Offer
import br.com.encontreinashopee.domain.repository.CouponRepository
import br.com.encontreinashopee.domain.repository.OfferRepository

class FakeOfferRepository(var result: Result<List<Offer>>) : OfferRepository {
    override suspend fun getOffers(): Result<List<Offer>> = result
}

class FakeCouponRepository(var result: Result<List<Coupon>>) : CouponRepository {
    override suspend fun getCoupons(): Result<List<Coupon>> = result
}

class FakeAnalyticsTracker : AnalyticsTracker {
    val offerClicks = mutableListOf<Offer>()
    val couponClicks = mutableListOf<Coupon>()
    override fun trackOfferClick(offer: Offer) { offerClicks += offer }
    override fun trackCouponClick(coupon: Coupon) { couponClicks += coupon }
}

fun offer(id: Int, title: String = "Oferta $id") =
    Offer(id = id, title = title, imageUrl = "", price = "R$ 10,00", url = "https://s.shopee.com.br/$id")

fun coupon(id: Int, code: String = "CODE$id") =
    Coupon(id = id, title = "Cupom $id", code = code, imageUrl = "", url = null)
