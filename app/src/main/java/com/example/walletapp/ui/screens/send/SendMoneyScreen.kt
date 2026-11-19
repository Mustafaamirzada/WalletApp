package com.example.walletapp.ui.screens.send

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.walletapp.data.repo.WalletRepository
import com.example.walletapp.ui.components.NetworkImage
import com.example.walletapp.ui.theme.MintGreen
import com.example.walletapp.ui.viewmodels.SendViewModel
import com.example.walletapp.ui.viewmodels.WalletVmFactory
import com.example.walletapp.util.Format
import kotlinx.coroutines.delay

@Composable
fun SendMoneyScreen(repo: WalletRepository, onDone: () -> Unit, onBack: () -> Unit) {
    val vm: SendViewModel = viewModel(factory = WalletVmFactory(repo))
    val balance by vm.balance.collectAsState()

    var recipient by remember { mutableStateOf(vm.contacts.first()) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    val amountCents = ((amountText.toDoubleOrNull() ?: 0.0) * 100).toLong()
    val valid = recipient.isNotBlank() && amountCents > 0 && amountCents <= balance

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Send Money", style = MaterialTheme.typography.titleLarge)
            }

            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "Available balance",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    Format.money(balance),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MintGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            // Contact picker
            Text(
                "Send to",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                vm.contacts.forEach { name ->
                    val selected = name == recipient
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.5f),
                        label = "contactScale"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .scale(scale)
                            .clickable { recipient = name }
                            .padding(4.dp)
                    ) {
                        Box {
                            NetworkImage(
                                url = "https://i.pravatar.cc/150?img=${(name.hashCode().let { if (it < 0) -it else it } % 70) + 1}",
                                contentDescription = name,
                                modifier = Modifier.size(58.dp)
                            )
                            if (selected) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(20.dp)
                                        .background(MintGreen, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF04291D),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            name.split(" ").first(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MintGreen
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Amount input with live formatting
            Text(
                "Amount",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }.take(9) },
                placeholder = { Text("0.00") },
                prefix = { Text("$", style = MaterialTheme.typography.headlineSmall) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                supportingText = {
                    when {
                        amountCents > balance ->
                            Text("Insufficient balance", color = MaterialTheme.colorScheme.error)
                        amountCents > 0 ->
                            Text(
                                "You're sending ${Format.money(amountCents)} to ${recipient.split(" ").first()}",
                                color = MintGreen
                            )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintGreen,
                    cursorColor = MintGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(60) },
                placeholder = { Text("What's it for?") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintGreen,
                    cursorColor = MintGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(26.dp))

            Button(
                onClick = {
                    vm.send(recipient, note, amountCents) {
                        showSuccess = true
                    }
                },
                enabled = valid,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintGreen,
                    contentColor = Color(0xFF04291D)
                )
            ) {
                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    if (amountCents > 0) "Send ${Format.money(amountCents)}"
                    else "Send Money",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(40.dp))
        }

        // Success overlay with springy check animation
        AnimatedVisibility(
            visible = showSuccess,
            enter = fadeIn(tween(250)) + scaleIn(
                initialScale = 0.6f,
                animationSpec = tween(400, easing = EaseOutBack)
            ),
            exit = fadeOut(tween(300))
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val pop by animateFloatAsState(
                        targetValue = if (showSuccess) 1f else 0f,
                        animationSpec = spring(dampingRatio = 0.45f),
                        label = "successPop"
                    )
                    Box(
                        Modifier
                            .size(110.dp)
                            .scale(pop)
                            .background(MintGreen.copy(alpha = 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(78.dp)
                                .background(MintGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color(0xFF04291D),
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "Money sent!",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        "${Format.money(amountCents)} to ${recipient.split(" ").first()}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(30.dp))
                    Button(
                        onClick = onDone,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                    ) {
                        Text("Done", color = Color(0xFF04291D))
                    }
                }
            }
        }
    }
}
