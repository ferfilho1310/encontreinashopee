package br.com.encontreinashopee.data.mapper

import br.com.encontreinashopee.data.remote.dto.CouponDto
import br.com.encontreinashopee.data.remote.dto.OfferDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {

    @Test
    fun `oferta completa vira modelo de dominio sem espacos sobrando`() {
        val offer = OfferDto(
            id = 1,
            offerImage = " https://img/1.webp ",
            offerTitle = " Kit Cozinha ",
            urlOffer = "https://s.shopee.com.br/abc",
            offerPrice = "R$ 30,55"
        ).toDomainOrNull()

        assertEquals("Kit Cozinha", offer?.title)
        assertEquals("https://img/1.webp", offer?.imageUrl)
    }

    @Test
    fun `oferta sem link ou sem titulo e descartada`() {
        assertNull(OfferDto(id = 1, offerTitle = "x", urlOffer = " ").toDomainOrNull())
        assertNull(OfferDto(id = 1, offerTitle = null, urlOffer = "https://a").toDomainOrNull())
        assertNull(OfferDto(id = null, offerTitle = "x", urlOffer = "https://a").toDomainOrNull())
    }

    @Test
    fun `cupom sem codigo e sem link e descartado e link vazio vira nulo`() {
        assertNull(CouponDto(id = 1, code = "").toDomainOrNull())
        assertNull(CouponDto(id = 1, code = " - ", url = " ").toDomainOrNull())
        assertNull(CouponDto(id = 1, code = "ABC", url = "").toDomainOrNull()?.url)
    }

    @Test
    fun `cupom so de link tem codigo nulo`() {
        val coupon = CouponDto(id = 5, code = " - ", url = "https://s.shopee.com.br/2Vi0YvRBR4").toDomainOrNull()

        assertNull(coupon?.code)
        assertEquals("https://s.shopee.com.br/2Vi0YvRBR4", coupon?.url)
    }

    @Test
    fun `json real do cupom com id em texto e lido corretamente`() {
        // No cupons.json o id vem entre aspas ("1"); o Gson converte para Int.
        val json = """
            [{"id":"1","title":"5% OFF","cupom":"CUP0N0MIAUGUSTPB",
              "imageCupom":"https://img/shopee.png","linkCupom":"https://s.shopee.com.br/2Vi0WCPbZ9"}]
        """.trimIndent()

        val dtos = Gson().fromJson(json, Array<CouponDto>::class.java)
        val coupon = dtos.single().toDomainOrNull()

        assertEquals(1, coupon?.id)
        assertEquals("CUP0N0MIAUGUSTPB", coupon?.code)
    }
}
