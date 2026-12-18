package br.com.encontreinashopee.data.repository

import br.com.encontreinashopee.core.common.suspendRunCatching
import br.com.encontreinashopee.data.mapper.toDomainOrNull
import br.com.encontreinashopee.data.remote.AchadinhosApi
import br.com.encontreinashopee.domain.model.Coupon
import br.com.encontreinashopee.domain.repository.CouponRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class CouponRepositoryImpl(
    private val api: AchadinhosApi,
    private val ioDispatcher: CoroutineDispatcher
) : CouponRepository {

    override suspend fun getCoupons(): Result<List<Coupon>> = withContext(ioDispatcher) {
        suspendRunCatching { api.getCoupons().mapNotNull { it.toDomainOrNull() } }
    }
}
