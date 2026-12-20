package br.com.encontreinashopee.feature.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import br.com.encontreinashopee.R
import br.com.encontreinashopee.core.designsystem.component.LightSystemBarIcons
import br.com.encontreinashopee.core.designsystem.theme.AchadinhosTheme
import kotlin.math.PI
import kotlin.math.sin

private val Orange300 = Color(0xFFFF9A4D)
private val Orange500 = Color(0xFFF26B00)
private val Orange800 = Color(0xFFB53D00)
private val Orange900 = Color(0xFF7F2E00)
private val Cream = Color(0xFFFFF1E6)
private val InkBrown = Color(0xFF3A1E10)

/**
 * Boas-vindas montada em camadas (sem imagem de fundo fixa), para se adaptar
 * a qualquer proporção de tela: celulares compridos, compactos, dobráveis e tablets.
 */
@Composable
fun OnboardingScreen(onContinue: () -> Unit) {
    LightSystemBarIcons()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Orange300, Orange500, Orange800, Orange900)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Herói: ocupa todo o espaço que sobra acima do texto.
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // O herói (detetive + etiquetas) ocupa 1,25x a altura do detetive.
                val mascotHeight = min(maxHeight * 0.78f, maxWidth * 0.70f)
                Hero(mascotHeight = mascotHeight)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.onboarding_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                Button(
                    onClick = onContinue,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Orange800),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    Text(stringResource(R.string.onboarding_cta), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.size(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

/** Detetive com radar pulsando atrás e etiquetas flutuando ao redor. */
@Composable
private fun Hero(mascotHeight: Dp) {
    val loop = rememberInfiniteTransition(label = "hero")
    val time by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "time"
    )
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
    }
    val e = entrance.value
    val bob = sin(time * 2 * PI.toFloat() * 2) // dois balanços por ciclo
    val box = mascotHeight * 1.25f

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(box)) {
        // brilho e anéis de radar
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2, size.height / 2)
            val r = size.minDimension / 2
            drawCircle(
                brush = Brush.radialGradient(listOf(Cream.copy(alpha = 0.45f), Color.Transparent), c, r * 0.85f),
                radius = r * 0.85f,
                center = c
            )
            repeat(3) { i ->
                val p = (time * 2 + i / 3f) % 1f
                drawCircle(
                    color = Color.White.copy(alpha = (1f - p) * 0.35f * e.coerceIn(0f, 1f)),
                    radius = r * (0.35f + p * 0.65f),
                    center = c,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        Image(
            painter = painterResource(R.drawable.mascote_detetive),
            contentDescription = null,
            modifier = Modifier
                .size(mascotHeight * 0.77f, mascotHeight)
                .graphicsLayer {
                    val s = 0.6f + 0.4f * e
                    scaleX = s
                    scaleY = s
                    alpha = e.coerceIn(0f, 1f)
                    translationY = bob * 6.dp.toPx()
                    rotationZ = bob * 1.5f
                }
        )

        // etiquetas: posição relativa ao herói, cada uma com fase e atraso próprios
        val tags = listOf(
            TagSpec(Icons.Rounded.Percent, stringResource(R.string.onboarding_tag_off), -0.34f, -0.30f, 0.00f),
            TagSpec(Icons.Rounded.ConfirmationNumber, stringResource(R.string.onboarding_tag_coupon), 0.32f, -0.18f, 0.25f),
            TagSpec(Icons.Rounded.LocalOffer, stringResource(R.string.onboarding_tag_offer), -0.32f, 0.22f, 0.50f),
            TagSpec(Icons.Rounded.Search, stringResource(R.string.onboarding_tag_found), 0.32f, 0.30f, 0.75f)
        )
        tags.forEach { tag ->
            val appear = ((e - tag.phase * 0.6f) / 0.4f).coerceIn(0f, 1f)
            val wave = sin((time + tag.phase) * 2 * PI.toFloat())
            FloatingTag(
                icon = tag.icon,
                label = tag.label,
                modifier = Modifier.graphicsLayer {
                    translationX = (box * tag.x).toPx()
                    translationY = (box * tag.y).toPx() + wave * 8.dp.toPx()
                    rotationZ = wave * 4f + if (tag.x < 0) -6f else 6f
                    scaleX = appear
                    scaleY = appear
                    alpha = appear
                }
            )
        }
    }
}

private data class TagSpec(val icon: ImageVector, val label: String, val x: Float, val y: Float, val phase: Float)

@Composable
private fun FloatingTag(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = Color.White,
        contentColor = InkBrown,
        modifier = modifier.shadow(10.dp, CircleShape, clip = false)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .background(Orange500, CircleShape)
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Preview(name = "Celular", device = Devices.PIXEL_7)
@Composable
private fun OnboardingPhonePreview() {
    AchadinhosTheme { OnboardingScreen(onContinue = {}) }
}

@Preview(name = "Compacto", widthDp = 320, heightDp = 568)
@Composable
private fun OnboardingSmallPreview() {
    AchadinhosTheme { OnboardingScreen(onContinue = {}) }
}

@Preview(name = "Tablet", device = Devices.PIXEL_TABLET)
@Composable
private fun OnboardingTabletPreview() {
    AchadinhosTheme { OnboardingScreen(onContinue = {}) }
}
