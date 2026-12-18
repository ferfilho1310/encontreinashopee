package br.com.encontreinashopee.domain.repository

import br.com.encontreinashopee.domain.model.Coupon

interface CouponRepository {
    suspend fun getCoupons(): Result<List<Coupon>>
}
