package br.com.encontreinashopee.domain.usecase

import br.com.encontreinashopee.domain.model.Coupon
import br.com.encontreinashopee.domain.repository.CouponRepository

/** Devolve os cupons sem ids repetidos, do mais novo para o mais antigo. */
class GetCouponsUseCase(private val repository: CouponRepository) {
    suspend operator fun invoke(): Result<List<Coupon>> =
        repository.getCoupons().map { coupons -> coupons.distinctBy { it.id }.sortedByDescending { it.id } }
}
