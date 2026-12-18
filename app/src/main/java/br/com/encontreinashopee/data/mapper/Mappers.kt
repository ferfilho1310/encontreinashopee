package br.com.encontreinashopee.data.mapper

import br.com.encontreinashopee.data.remote.dto.CouponDto
import br.com.encontreinashopee.data.remote.dto.OfferDto
import br.com.encontreinashopee.domain.model.Coupon
import br.com.encontreinashopee.domain.model.Offer

/** Converte o DTO em modelo de domínio; descarta itens sem id, título ou link. */
fun OfferDto.toDomainOrNull(): Offer? {
    val id = id ?: return null
    val title = offerTitle?.trim().takeUnless { it.isNullOrEmpty() } ?: return null
    val url = urlOffer?.trim().takeUnless { it.isNullOrEmpty() } ?: return null
    return Offer(
        id = id,
        title = title,
        imageUrl = offerImage?.trim().orEmpty(),
        price = offerPrice?.trim().orEmpty(),
        url = url
    )
}

/**
 * Converte o DTO em modelo de domínio. Código "-" (ou vazio) indica cupom que é só link.
 * Descarta cupons sem id ou sem código e sem link ao mesmo tempo.
 */
fun CouponDto.toDomainOrNull(): Coupon? {
    val id = id ?: return null
    val code = code?.trim().takeUnless { it.isNullOrEmpty() || it == LINK_ONLY_CODE }
    val url = url?.trim().takeUnless { it.isNullOrEmpty() }
    if (code == null && url == null) return null
    return Coupon(
        id = id,
        title = title?.trim().orEmpty(),
        code = code,
        imageUrl = imageUrl?.trim().orEmpty(),
        url = url
    )
}

private const val LINK_ONLY_CODE = "-"
