package br.com.encontreinashopee.data.remote.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

/** Formato do cupons.json. */
@Keep
data class CouponDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("cupom") val code: String? = null,
    @SerializedName("imageCupom") val imageUrl: String? = null,
    @SerializedName("linkCupom") val url: String? = null
)
