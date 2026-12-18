package br.com.encontreinashopee.data.remote.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

/** Formato do offers.json. Todos os campos são opcionais porque o JSON é editado à mão. */
@Keep
data class OfferDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("offerImage") val offerImage: String? = null,
    @SerializedName("offerTitle") val offerTitle: String? = null,
    @SerializedName("urlOffer") val urlOffer: String? = null,
    @SerializedName("offerPrice") val offerPrice: String? = null
)
