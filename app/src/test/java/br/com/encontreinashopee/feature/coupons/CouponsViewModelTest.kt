package br.com.encontreinashopee.feature.coupons

import br.com.encontreinashopee.core.common.UiError
import br.com.encontreinashopee.domain.usecase.GetCouponsUseCase
import br.com.encontreinashopee.testutil.FakeAnalyticsTracker
import br.com.encontreinashopee.testutil.FakeCouponRepository
import br.com.encontreinashopee.testutil.MainDispatcherRule
import br.com.encontreinashopee.testutil.coupon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class CouponsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tracker = FakeAnalyticsTracker()

    @Test
    fun `carrega cupons do mais novo para o mais antigo`() {
        val viewModel = CouponsViewModel(
            GetCouponsUseCase(FakeCouponRepository(Result.success(listOf(coupon(1), coupon(5), coupon(2))))),
            tracker
        )

        assertEquals(listOf(5, 2, 1), viewModel.uiState.value.coupons.map { it.id })
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `lista vazia nao e erro`() {
        val viewModel = CouponsViewModel(GetCouponsUseCase(FakeCouponRepository(Result.success(emptyList()))), tracker)

        assertTrue(viewModel.uiState.value.coupons.isEmpty())
        assertEquals(null, viewModel.uiState.value.error)
    }

    @Test
    fun `falha de rede mostra erro de conexao`() {
        val viewModel = CouponsViewModel(
            GetCouponsUseCase(FakeCouponRepository(Result.failure(IOException()))),
            tracker
        )

        assertEquals(UiError.Network, viewModel.uiState.value.error)
    }

    @Test
    fun `usar cupom registra no analytics`() {
        val viewModel = CouponsViewModel(GetCouponsUseCase(FakeCouponRepository(Result.success(emptyList()))), tracker)

        viewModel.onCouponClick(coupon(3))

        assertEquals(listOf(3), tracker.couponClicks.map { it.id })
    }
}
