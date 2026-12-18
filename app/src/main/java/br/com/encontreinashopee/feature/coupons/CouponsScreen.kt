package br.com.encontreinashopee.feature.coupons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.encontreinashopee.R
import br.com.encontreinashopee.core.common.UiError
import br.com.encontreinashopee.core.designsystem.component.AD_INTERVAL_COUPONS
import br.com.encontreinashopee.core.designsystem.component.ErrorMessage
import br.com.encontreinashopee.core.designsystem.component.InlineAdCard
import br.com.encontreinashopee.core.designsystem.component.LocalFloatingBarPadding
import br.com.encontreinashopee.core.designsystem.component.StateMessage
import br.com.encontreinashopee.core.designsystem.theme.AchadinhosTheme
import br.com.encontreinashopee.core.util.openUrl
import br.com.encontreinashopee.domain.model.Coupon
import br.com.encontreinashopee.feature.coupons.component.CouponCard
import br.com.encontreinashopee.feature.coupons.component.CouponCardPlaceholder
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun CouponsRoute(viewModel: CouponsViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    CouponsScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onErrorShown = viewModel::onErrorShown,
        onUseCoupon = { coupon ->
            viewModel.onCouponClick(coupon)
            coupon.code?.let { code ->
                clipboard.setText(AnnotatedString(code))
                scope.launch {
                    snackbarHostState.showSnackbar(context.getString(R.string.coupons_copied, code))
                }
            }
            context.openUrl(coupon.url)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CouponsScreen(
    uiState: CouponsUiState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onErrorShown: () -> Unit,
    onUseCoupon: (Coupon) -> Unit
) {
    val refreshError = uiState.error?.takeIf { uiState.coupons.isNotEmpty() }
    val refreshErrorText = refreshError?.let {
        stringResource(if (it == UiError.Network) R.string.error_network_message else R.string.error_generic_message)
    }
    LaunchedEffect(refreshError) {
        if (refreshErrorText != null) {
            snackbarHostState.showSnackbar(refreshErrorText)
            onErrorShown()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = {
            SnackbarHost(snackbarHostState, Modifier.padding(bottom = LocalFloatingBarPadding.current))
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.coupons_title), style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = stringResource(R.string.coupons_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> CouponList(count = 4) { CouponCardPlaceholder() }
                uiState.error != null && uiState.coupons.isEmpty() ->
                    ScrollableState { ErrorMessage(error = uiState.error, onRetry = onRetry) }
                uiState.coupons.isEmpty() -> ScrollableState {
                    StateMessage(
                        title = stringResource(R.string.coupons_empty_title),
                        message = stringResource(R.string.coupons_empty_message)
                    )
                }
                else -> LazyColumn(
                    contentPadding = listPadding(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxSize()
                ) {
                    val chunks = uiState.coupons.chunked(AD_INTERVAL_COUPONS)
                    chunks.forEachIndexed { index, chunk ->
                        items(chunk, key = { it.id }, contentType = { "coupon" }) { coupon ->
                            CouponCard(
                                coupon = coupon,
                                onUseClick = { onUseCoupon(coupon) },
                                modifier = Modifier.widthIn(max = MaxCardWidth)
                            )
                        }
                        if (chunk.size == AD_INTERVAL_COUPONS && index < chunks.lastIndex) {
                            item(key = "ad_$index", contentType = "ad") {
                                InlineAdCard(Modifier.widthIn(max = MaxCardWidth))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Padding da lista; embaixo soma o espaço da barra flutuante para o último cupom ficar visível. */
@Composable
private fun listPadding() = PaddingValues(
    start = 16.dp,
    top = 8.dp,
    end = 16.dp,
    bottom = 24.dp + LocalFloatingBarPadding.current
)
private val MaxCardWidth = 600.dp

@Composable
private fun CouponList(count: Int, item: @Composable () -> Unit) {
    LazyColumn(
        contentPadding = listPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        userScrollEnabled = false,
        modifier = Modifier.fillMaxSize()
    ) {
        items(count) { Box(Modifier.widthIn(max = MaxCardWidth)) { item() } }
    }
}

@Composable
private fun ScrollableState(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(Modifier.padding(top = 48.dp, bottom = LocalFloatingBarPadding.current)) { content() }
    }
}

@Preview(showBackground = true)
@Composable
private fun CouponsScreenPreview() {
    AchadinhosTheme {
        CouponsScreen(
            uiState = CouponsUiState(
                isLoading = false,
                coupons = listOf(
                    Coupon(1, "R$ 20 OFF acima de R$ 100", "ACHADO20", "", null),
                    Coupon(2, "Frete grátis em todo o site", "FRETEGRATIS", "", null)
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onRetry = {},
            onErrorShown = {},
            onUseCoupon = {}
        )
    }
}
