package br.com.encontreinashopee.feature.offers

import br.com.encontreinashopee.core.common.UiError
import br.com.encontreinashopee.domain.usecase.GetOffersUseCase
import br.com.encontreinashopee.testutil.FakeAnalyticsTracker
import br.com.encontreinashopee.testutil.FakeOfferRepository
import br.com.encontreinashopee.testutil.MainDispatcherRule
import br.com.encontreinashopee.testutil.offer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class OffersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tracker = FakeAnalyticsTracker()

    private fun viewModel(repository: FakeOfferRepository) =
        OffersViewModel(GetOffersUseCase(repository), tracker)

    @Test
    fun `carrega ofertas da mais nova para a mais antiga e sem ids repetidos`() {
        val repository = FakeOfferRepository(Result.success(listOf(offer(1), offer(3), offer(2), offer(3))))

        val state = viewModel(repository).uiState.value

        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(listOf(3, 2, 1), state.offers.map { it.id })
    }

    @Test
    fun `falha de rede sem ofertas mostra erro de conexao`() {
        val repository = FakeOfferRepository(Result.failure(IOException("offline")))

        val state = viewModel(repository).uiState.value

        assertFalse(state.isLoading)
        assertEquals(UiError.Network, state.error)
    }

    @Test
    fun `falha ao atualizar mantem as ofertas ja carregadas`() {
        val repository = FakeOfferRepository(Result.success(listOf(offer(1))))
        val viewModel = viewModel(repository)

        repository.result = Result.failure(IllegalStateException("boom"))
        viewModel.refresh()

        val state = viewModel.uiState.value
        assertEquals(1, state.offers.size)
        assertEquals(UiError.Generic, state.error)
        assertFalse(state.isRefreshing)
    }

    @Test
    fun `tentar de novo depois de um erro carrega as ofertas`() {
        val repository = FakeOfferRepository(Result.failure(IOException()))
        val viewModel = viewModel(repository)

        repository.result = Result.success(listOf(offer(7)))
        viewModel.retry()

        assertNull(viewModel.uiState.value.error)
        assertEquals(listOf(7), viewModel.uiState.value.offers.map { it.id })
    }

    @Test
    fun `busca ignora maiusculas e acentos`() {
        val repository = FakeOfferRepository(
            Result.success(listOf(offer(1, "Jogo de Cozinha Silicone"), offer(2, "Câmera de Segurança Wi-Fi")))
        )
        val viewModel = viewModel(repository)

        viewModel.onQueryChange("  camera SEGURANCA ")

        assertEquals(listOf(2), viewModel.uiState.value.visibleOffers.map { it.id })
    }

    @Test
    fun `clique na oferta e registrado no analytics`() {
        val repository = FakeOfferRepository(Result.success(listOf(offer(1))))
        val viewModel = viewModel(repository)

        viewModel.onOfferClick(offer(1))

        assertEquals(listOf(1), tracker.offerClicks.map { it.id })
    }
}
