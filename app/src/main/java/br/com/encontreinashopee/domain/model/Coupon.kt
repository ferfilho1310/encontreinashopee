package br.com.encontreinashopee.domain.model

data class Coupon(
    val id: Int,
    val title: String,
    /** Nulo quando o cupom é só um link (no JSON vem como "-"). */
    val code: String?,
    val imageUrl: String,
    val url: String?
)
