package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.UserProfileEntity
import com.example.data.WalletTransactionEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.RevenueLineChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatUsd
import com.example.ui.components.statusColors
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WalletScreen(
    profile: UserProfileEntity?,
    transactions: List<WalletTransactionEntity>,
    onRequestWithdrawal: (amount: String, gateway: String) -> Unit,
    onOpenRefer: () -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    val visibleTx = remember(transactions, filter) {
        when (filter) {
            "All" -> transactions
            "Earnings" -> transactions.filter { it.amount > 0 }
            "Referrals" -> transactions.filter { it.category == "Referral" }
            "Withdrawals" -> transactions.filter { it.category == "Withdrawal" }
            else -> transactions
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Wallet & Payments", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text("International payouts, ledger & 50% referral share", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            item {
                GlassCard(accentGlow = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Available Balance", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(formatUsd(profile?.walletBalance ?: 0.0), style = MaterialTheme.typography.displayLarge, color = TextPrimary)
                            Text(
                                text = "Pending Withdrawal: ${formatUsd(profile?.pendingWithdrawals ?: 0.0)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberGold
                            )
                        }
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldSignal, modifier = Modifier.size(30.dp))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeonGradientButton(
                            text = "Withdraw Funds",
                            icon = Icons.Rounded.AccountBalance,
                            onClick = { showWithdrawDialog = true },
                            modifier = Modifier.weight(1f),
                            testTag = "wallet_withdraw_button"
                        )
                        NeonGradientButton(
                            text = "Refer & Earn",
                            icon = Icons.Rounded.GroupAdd,
                            onClick = onOpenRefer,
                            modifier = Modifier.weight(1f),
                            testTag = "wallet_refer_button"
                        )
                    }
                }
            }

            // Earnings Growth Chart
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(
                        title = "Earnings Velocity",
                        subtitle = "Last 6 months cumulative revenue trend"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RevenueLineChart(
                        dataPoints = listOf(1240f, 1880f, 2650f, 3420f, 4980f, (profile?.totalEarned ?: 6920.0).toFloat()),
                        labels = listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                    )
                }
            }

            // Filter chips
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Earnings", "Referrals", "Withdrawals").forEach { item ->
                        FilterChip(
                            selected = filter == item,
                            onClick = { filter = item },
                            label = { Text(item) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.28f),
                                selectedLabelColor = TextPrimary,
                                containerColor = SurfaceDark,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Transaction Ledger",
                    subtitle = "Tracked locally • real payment rails require backend setup"
                )
            }

            items(visibleTx, key = { it.id }) { tx ->
                val isCredit = tx.amount >= 0
                val (sColor, sBg) = statusColors(tx.status)
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isCredit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                            contentDescription = null,
                            tint = if (isCredit) EmeraldSignal else PlasmaMagenta,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = "${tx.gateway} • ${tx.referenceCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = (if (isCredit) "+" else "") + formatUsd(tx.amount),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCredit) EmeraldSignal else CrimsonAlert
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusPill(label = tx.status, color = sColor, bgColor = sBg)
                        }
                    }
                }
            }
        }
    }

    if (showWithdrawDialog) {
        var amount by remember { mutableStateOf("250") }
        var gateway by remember { mutableStateOf("Wise") }
        val gateways = listOf("Wise", "PayPal", "Global Bank Wire", "UPI International")
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("Request Withdrawal", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Available: ${formatUsd(profile?.walletBalance ?: 0.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSignal
                    )
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount (USD)") },
                        singleLine = true
                    )
                    Text("Payment Gateway (Simulated Ledger):", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        gateways.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { gw ->
                                    FilterChip(
                                        selected = gateway == gw,
                                        onClick = { gateway = gw },
                                        label = { Text(gw) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonPurple.copy(alpha = 0.28f),
                                            selectedLabelColor = TextPrimary,
                                            containerColor = SurfaceDark,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onRequestWithdrawal(amount, gateway)
                    showWithdrawDialog = false
                }) { Text("Submit Request", color = ElectricViolet) }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}
