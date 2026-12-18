package br.com.encontreinashopee.feature.offers

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.encontreinashopee.R
import br.com.encontreinashopee.core.common.UiError
import br.com.encontreinashopee.core.designsystem.component.AD_INTERVAL_OFFERS
import br.com.encontreinashopee.core.designsystem.component.ErrorMessage
import br.com.encontreinashopee.core.designsystem.component.InlineAdCard
import br.com.encontreinashopee.core.designsystem.component.LocalFloatingBarPadding
import br.com.encontreinashopee.core.designsystem.component.StateMessage
import br.com.encontreinashopee.core.designsystem.theme.AchadinhosTheme
import br.com.encontreinashopee.core.util.ExternalLinks
import br.com.encontreinashopee.core.util.openUrl
import br.com.encontreinashopee.domain.model.Offer
import br.com.encontreinashopee.feature.offers.component.OfferCard
import br.com.encontreinashopee.feature.offers.component.OfferCardPlaceholder
import org.koin.androidx.compose.koinViewModel

@Composable
fun OffersRoute(viewModel: OffersViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    OffersScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onErrorShown = viewModel::onErrorShown,
        onOfferClick = { offer ->
            viewModel.onOfferClick(offer)
            context.openUrl(offer.url)
        },
        onTikTokClick = { context.openUrl(ExternalLinks.TIKTOK) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OffersScreen(
    uiState: OffersUiState,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onErrorShown: () -> Unit,
    onOfferClick: (Offer) -> Unit,
    onTikTokClick: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Erro ao atualizar com ofertas já na tela: avisa sem esconder a lista.
    val refreshError = uiState.error?.takeIf { uiState.offers.isNotEmpty() }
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
            Column {
                OffersTopBar(onTikTokClick = onTikTokClick)
                SearchField(
                    query = uiState.query,
                    onQueryChange = onQueryChange,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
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
                uiState.isLoading -> LoadingGrid()
                uiState.error != null && uiState.offers.isEmpty() ->
                    ScrollableState { ErrorMessage(error = uiState.error, onRetry = onRetry) }
                uiState.offers.isEmpty() -> ScrollableState {
                    StateMessage(
                        title = stringResource(R.string.offers_empty_title),
                        message = stringResource(R.string.offers_empty_message)
                    )
                }
                uiState.visibleOffers.isEmpty() -> ScrollableState {
                    StateMessage(
                        title = stringResource(R.string.offers_search_empty_title),
                        message = stringResource(R.string.offers_search_empty_message, uiState.query.trim()),
                        animation = R.raw.search
                    )
                }
                else -> OffersGrid(offers = uiState.visibleOffers, onOfferClick = onOfferClick)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OffersTopBar(onTikTokClick: () -> Unit) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.icon),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.offers_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onTikTokClick) {
                Icon(
                    painter = painterResource(R.drawable.tiktok),
                    contentDescription = stringResource(R.string.offers_follow_tiktok),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.offers_search_hint)) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.offers_clear_search))
                }
            }
        },
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
    )
}

private val GridMinCellSize = 160.dp

/** Padding da grade; embaixo soma o espaço da barra flutuante para o último card ficar visível. */
@Composable
private fun gridPadding() = PaddingValues(
    start = 16.dp,
    top = 12.dp,
    end = 16.dp,
    bottom = 24.dp + LocalFloatingBarPadding.current
)

@Composable
private fun OffersGrid(offers: List<Offer>, onOfferClick: (Offer) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(GridMinCellSize),
        contentPadding = gridPadding(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        val chunks = offers.chunked(AD_INTERVAL_OFFERS)
        chunks.forEachIndexed { index, chunk ->
            items(chunk, key = { it.id }, contentType = { "offer" }) { offer ->
                OfferCard(offer = offer, onClick = { onOfferClick(offer) })
            }
            // Anúncio entre blocos de ofertas (nunca depois do último).
            if (chunk.size == AD_INTERVAL_OFFERS && index < chunks.lastIndex) {
                item(key = "ad_$index", span = { GridItemSpan(maxLineSpan) }, contentType = "ad") {
                    InlineAdCard()
                }
            }
        }
    }
}

@Composable
private fun LoadingGrid() {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(GridMinCellSize),
        contentPadding = gridPadding(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
        modifier = Modifier.fillMaxSize()
    ) {
        items(6) { OfferCardPlaceholder() }
    }
}

/** Mantém o "puxar para atualizar" funcionando também nos estados vazio e de erro. */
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
private fun OffersScreenPreview() {
    AchadinhosTheme {
        OffersScreen(
            uiState = OffersUiState(
                isLoading = false,
                offers = List(4) { index ->
                    Offer(
                        id = index,
                        title = "Mini liquidificador portátil recarregável USB",
                        imageUrl = "",
                        price = "R$ 39,90",
                        url = "https://shopee.com.br"
                    )
                }
            ),
            onQueryChange = {},
            onRefresh = {},
            onRetry = {},
            onErrorShown = {},
            onOfferClick = {},
            onTikTokClick = {}
        )
    }
}
