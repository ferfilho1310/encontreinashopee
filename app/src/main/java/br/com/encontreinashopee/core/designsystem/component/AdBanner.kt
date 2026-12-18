package br.com.encontreinashopee.core.designsystem.component

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import br.com.encontreinashopee.R
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

object AdUnits {
    const val BANNER = "ca-app-pub-2528240545678093/5993578881"
}

/** A cada quantos itens da lista entra um anúncio. */
const val AD_INTERVAL_OFFERS = 6
const val AD_INTERVAL_COUPONS = 5

/**
 * Anúncio intercalado na lista: banner adaptativo "inline" do AdMob dentro de um card,
 * com a etiqueta "Publicidade" para não ser confundido com uma oferta.
 * A largura do anúncio é medida no próprio card, então funciona em celular e tablet.
 */
@Composable
fun InlineAdCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.ad_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(start = 12.dp, bottom = 6.dp)
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                AdBanner(widthDp = maxWidth.value.toInt())
            }
        }
    }
}

/**
 * Banner adaptativo inline do AdMob. Pausa junto com a tela e é destruído
 * quando sai da composição (por exemplo, ao rolar para longe na lista).
 */
@Composable
fun AdBanner(
    modifier: Modifier = Modifier,
    adUnitId: String = AdUnits.BANNER,
    widthDp: Int = LocalConfiguration.current.screenWidthDp
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val adView = remember(adUnitId, widthDp) {
        AdView(context).apply {
            setAdSize(AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, widthDp))
            this.adUnitId = adUnitId
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(adView, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            adView.destroy()
        }
    }

    AndroidView(factory = { adView }, modifier = modifier.fillMaxWidth())
}
