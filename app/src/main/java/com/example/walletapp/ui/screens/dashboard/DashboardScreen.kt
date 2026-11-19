package com.example.walletapp.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.walletapp.data.repo.WalletRepository
import com.example.walletapp.ui.components.AnimatedAmount
import com.example.walletapp.ui.components.AnimatedBarChart
import com.example.walletapp.ui.components.AnimatedLineChart
import com.example.walletapp.ui.components.ChartPoint
import com.example.walletapp.ui.components.NetworkImage
import com.example.walletapp.ui.components.SectionHeader
import com.example.walletapp.ui.components.TransactionRow
import com.example.walletapp.ui.theme.CardGradientViolet
import com.example.walletapp.ui.theme.IncomeGreen
import com.example.walletapp.ui.theme.MintGreen
import com.example.walletapp.ui.theme.Violet
import com.example.walletapp.ui.viewmodels.DashboardViewModel
import com.example.walletapp.ui.viewmodels.WalletVmFactory
import com.example.walletapp.util.Format
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    repo: WalletRepository,
    onSeeAll: () -> Unit,
    onSend: () -> Unit
) {
    val vm: DashboardViewModel = viewModel(factory = WalletVmFactory(repo))
    val balance by vm.balance.collectAsState()
    val income by vm.monthIncome.collectAsState()
    val spend by vm.monthSpend.collectAsState()
    val netFlow by vm.netFlow.collectAsState()
    val weekly by vm.weeklySpending.collectAsState()
    val categories by vm.categoryBreakdown.collectAsState()
    val transactions by vm.transactions.collectAsState()
    val profile by vm.profile.collectAsState()

    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80)
        contentVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // ---- Header ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NetworkImage(
                url = profile?.avatarUrl,
                contentDescription = "Profile",
                modifier = Modifier.size(46.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Good ${partOfDay()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    profile?.name ?: "Welcome",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            IconButton(onClick = {}) {
                Icon(Icons.Rounded.Search, contentDescription = "Search")
            }
            IconButton(onClick = {}) {
                Icon(Icons.Rounded.NotificationsNone, contentDescription = "Notifications")
            }
        }

        // ---- Balance card ----
        AnimatedVisibility(
            visible = contentVisible,
            enter = slideInVertically(tween(500, easing = EaseOutCubic)) { it / 3 } + fadeIn(tween(400))
        ) {
            BalanceCard(
                balanceCents = balance,
                incomeCents = income,
                spendCents = spend
            )
        }

        Spacer(Modifier.height(20.dp))

        // ---- Net flow chart ----
        AnimatedVisibility(
            visible = netFlow.isNotEmpty(),
            enter = fadeIn(tween(600))
        ) {
            Column {
                SectionHeader(title = "Cash flow this week")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(Modifier.padding(16.dp)) {
                        if (netFlow.isNotEmpty()) {
                            AnimatedLineChart(
                                points = netFlow,
                                lineColor = MintGreen,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                netFlow.forEach {
                                    Text(
                                        it.label.take(1),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ---- Weekly bars + stats ----
        AnimatedVisibility(
            visible = weekly.isNotEmpty(),
            enter = fadeIn(tween(700, delayMillis = 120))
        ) {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1.15f)
                        .clip(RoundedCornerShape(22.dp)),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Daily spend", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Last 7 days",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        AnimatedBarChart(
                            bars = weekly,
                            barColor = Violet.copy(alpha = 0.45f),
                            highlightColor = Violet,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(0.85f)
                        .clip(RoundedCornerShape(22.dp)),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Avg / day", style = MaterialTheme.typography.titleSmall)
                        val avg = if (weekly.isEmpty()) 0f
                        else weekly.sumOf { it.value.toDouble() }.toFloat() / weekly.size
                        Text(
                            "$${"%.0f".format(avg)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MintGreen
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Busiest day", style = MaterialTheme.typography.titleSmall)
                        Text(
                            weekly.maxByOrNull { it.value }?.label ?: "-",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Violet
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ---- Category breakdown ----
        AnimatedVisibility(
            visible = categories.isNotEmpty(),
            enter = fadeIn(tween(700, delayMillis = 200))
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Top categories", style = MaterialTheme.typography.titleMedium)
                    Text(
                        Format.monthYear(System.currentTimeMillis()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    val total = categories.sumOf { it.second }.coerceAtLeast(1)
                    categories.forEach { (cat, amount) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            Text(
                                cat,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.width(110.dp),
                                maxLines = 1
                            )
                            val bar by androidx.compose.animation.core.animateFloatAsState(
                                targetValue = amount.toFloat() / total,
                                animationSpec = tween(900, easing = EaseOutCubic),
                                label = "catBar"
                            )
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(bar)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(
                                            Brush.horizontalGradient(listOf(Violet, MintGreen))
                                        )
                                )
                            }
                            Text(
                                Format.shortMoney(amount),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.width(52.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ---- Recent transactions ----
        SectionHeader(
            title = "Recent activity",
            trailing = {
                Text(
                    "See all",
                    style = MaterialTheme.typography.labelLarge,
                    color = MintGreen,
                    modifier = Modifier.clickable { onSeeAll() }
                )
            }
        )
        transactions.take(8).forEach { tx ->
            TransactionRow(
                tx = tx,
                onClick = onSeeAll
            )
        }

        Spacer(Modifier.height(84.dp))
    }
}

@Composable
private fun BalanceCard(
    balanceCents: Long,
    incomeCents: Long,
    spendCents: Long
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(CardGradientViolet)
            .padding(20.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Total Balance",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.75f)
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            AnimatedAmount(amountCents = balanceCents)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth()) {
                StatChip(
                    icon = Icons.Rounded.SouthWest,
                    tint = MintGreen,
                    label = "Income",
                    value = Format.money(incomeCents),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                StatChip(
                    icon = Icons.Rounded.NorthEast,
                    tint = Color(0xFFFF8FA3),
                    label = "Spending",
                    value = Format.money(spendCents),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun partOfDay(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "morning"
        in 12..17 -> "afternoon"
        in 18..22 -> "evening"
        else -> "night"
    }
}
