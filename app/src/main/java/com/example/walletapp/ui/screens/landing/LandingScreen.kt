package com.example.walletapp.ui.screens.landing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.walletapp.ui.theme.MintGreen
import com.example.walletapp.ui.theme.Violet
import kotlinx.coroutines.delay

@Composable
fun LandingScreen(onGetStarted: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(120)
        visible = true
    }

    val pulse = rememberInfiniteTransition(label = "pulse")
    val glow by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B0E1D), Color(0xFF181D3F), Color(0xFF0B0E1D))
                )
            )
            .systemBarsPadding()
    ) {
        // Decorative glowing blobs
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp)
                .size(220.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Violet.copy(alpha = 0.35f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 120.dp)
                .size(260.dp)
                .background(
                    Brush.radialGradient(
                        listOf(MintGreen.copy(alpha = 0.22f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App logo with breathing animation
            Box(
                Modifier
                    .size(110.dp)
                    .scale(glow)
                    .background(
                        Brush.linearGradient(listOf(MintGreen, Color(0xFF1FA97F))),
                        RoundedCornerShape(32.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = Color(0xFF04291D),
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(Modifier.height(36.dp))

            Staggered(visible = visible, order = 0) {
                Text(
                    "Nova Wallet",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color(0xFFE7EAF6)
                )
            }
            Spacer(Modifier.height(12.dp))
            Staggered(visible = visible, order = 1) {
                Text(
                    "Your money, beautifully organized.\nTrack spending, send instantly and grow smarter.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFA3ABC9),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(Modifier.height(44.dp))

            val features = listOf(
                Triple(Icons.Rounded.Bolt, "Instant transfers", "Send money in a tap"),
                Triple(Icons.Rounded.QueryStats, "Smart insights", "Charts that explain your habits"),
                Triple(Icons.Rounded.CreditCard, "All your cards", "Every card in one place")
            )
            features.forEachIndexed { i, (icon, title, sub) ->
                Staggered(visible = visible, order = 2 + i) {
                    FeatureRow(icon, title, sub)
                    Spacer(Modifier.height(14.dp))
                }
            }
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .systemBarsPadding()
                .padding(bottom = 34.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = 220f)
                ) + fadeIn(tween(500, delayMillis = 700))
            ) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MintGreen,
                        contentColor = Color(0xFF04291D)
                    )
                ) {
                    Text(
                        "Get Started",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "No sign-up needed for the demo",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF6B7392)
                )
            }
        }
    }
}

@Composable
private fun Staggered(
    visible: Boolean,
    order: Int,
    content: @Composable () -> Unit
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(600, delayMillis = order * 140),
        label = "staggerAlpha$order"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 1f,
        animationSpec = tween(650, delayMillis = order * 140, easing = EaseOutBack),
        label = "staggerY$order"
    )
    Column(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offsetY * 60f
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, subtitle: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MintGreen,
            modifier = Modifier.size(26.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color(0xFFE7EAF6))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF8A93B5))
        }
    }
}
