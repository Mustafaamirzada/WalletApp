package com.example.walletapp.ui.components

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.walletapp.data.local.TransactionEntity
import com.example.walletapp.ui.theme.ExpenseRed
import com.example.walletapp.ui.theme.IncomeGreen
import com.example.walletapp.util.Format

/**
 * Money counter that rolls up from 0 to the target with an easing animation.
 */
@Composable
fun AnimatedAmount(
    amountCents: Long,
    modifier: Modifier = Modifier,
    durationMillis: Int = 1200
) {
    var target by remember { mutableIntStateOf(0) }
    val animated by animateIntAsState(
        targetValue = target,
        animationSpec = tween(durationMillis),
        label = "amountCounter"
    )
    LaunchedEffect(amountCents) {
        target = amountCents.toInt()
    }
    Text(
        text = Format.money(animated.toLong()),
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun TransactionRow(
    tx: TransactionEntity,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val received = tx.type == TransactionEntity.TYPE_RECEIVED
    val color = if (received) IncomeGreen else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (received && tx.avatarUrl != null) {
            NetworkImage(
                url = tx.avatarUrl,
                contentDescription = tx.title,
                modifier = Modifier.size(46.dp)
            )
        } else {
            CategoryBadge(category = tx.category, size = 46.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = tx.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Text(
                text = "${tx.subtitle} · ${Format.timeOf(tx.timestamp)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = (if (received) "+" else "-") + Format.money(tx.amountCents).removePrefix("-"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            if (tx.status != "Completed") {
                Text(
                    text = tx.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
fun CategoryBadge(
    category: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val style = Categories.styleOf(category)
    Box(
        modifier = modifier
            .size(size)
            .background(style.color.copy(alpha = 0.16f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = category,
            tint = style.color,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

@Composable
fun DirectionBadge(isSent: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(46.dp)
            .background(
                (if (isSent) ExpenseRed else IncomeGreen).copy(alpha = 0.16f),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isSent) Icons.Rounded.NorthEast else Icons.Rounded.SouthWest,
            contentDescription = if (isSent) "Sent" else "Received",
            tint = if (isSent) ExpenseRed else IncomeGreen,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        if (trailing != null) trailing()
    }
}

@Composable
fun SpacerH(height: Int) {
    Spacer(Modifier.height(height.dp))
}
