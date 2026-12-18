package br.com.encontreinashopee.data.repository

import br.com.encontreinashopee.core.common.suspendRunCatching
import br.com.encontreinashopee.data.mapper.toDomainOrNull
import br.com.encontreinashopee.data.remote.AchadinhosApi
import br.com.encontreinashopee.domain.model.Offer
import br.com.encontreinashopee.domain.repository.OfferRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class OfferRepositoryImpl(
    private val api: AchadinhosApi,
    private val ioDispatcher: CoroutineDispatcher
) : OfferRepository {

    override suspend fun getOffers(): Result<List<Offer>> = withContext(ioDispatcher) {
        suspendRunCatching { api.getOffers().mapNotNull { it.toDomainOrNull() } }
    }
}
