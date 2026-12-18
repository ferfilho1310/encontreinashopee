package br.com.encontreinashopee.core.analytics

import br.com.encontreinashopee.domain.model.Coupon
import br.com.encontreinashopee.domain.model.Offer

interface AnalyticsTracker {
    fun trackOfferClick(offer: Offer)
    fun trackCouponClick(coupon: Coupon)
}
