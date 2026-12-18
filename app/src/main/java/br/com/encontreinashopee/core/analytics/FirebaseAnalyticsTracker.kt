package br.com.encontreinashopee.core.analytics

import android.os.Bundle
import br.com.encontreinashopee.domain.model.Coupon
import br.com.encontreinashopee.domain.model.Offer
import com.google.firebase.analytics.FirebaseAnalytics

class FirebaseAnalyticsTracker(
    private val analytics: FirebaseAnalytics
) : AnalyticsTracker {

    override fun trackOfferClick(offer: Offer) {
        logSelectItem(id = offer.id, name = offer.title, contentType = "Oferta")
    }

    override fun trackCouponClick(coupon: Coupon) {
        logSelectItem(id = coupon.id, name = "${coupon.title} - ${coupon.code ?: "link"}", contentType = "Cupom")
    }

    private fun logSelectItem(id: Int, name: String, contentType: String) {
        val params = Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, id.toString())
            putString(FirebaseAnalytics.Param.ITEM_NAME, name.take(MAX_PARAM_LENGTH))
            putString(FirebaseAnalytics.Param.CONTENT_TYPE, contentType)
        }
        analytics.logEvent(FirebaseAnalytics.Event.SELECT_ITEM, params)
    }

    private companion object {
        // O Firebase corta parâmetros maiores que 100 caracteres.
        const val MAX_PARAM_LENGTH = 100
    }
}
