package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CreatorContentEntity
import com.example.data.JobEntity
import com.example.data.ManagedUserEntity
import com.example.data.ReferralEntity
import com.example.data.TrackEntity
import com.example.data.WalletTransactionEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.RevenueLineChart
import com.example.ui.components.SecondaryTopBar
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminScreen(
    users: List<ManagedUserEntity>,
    contents: List<CreatorContentEntity>,
    tracks: List<TrackEntity>,
    jobs: List<JobEntity>,
    referrals: List<ReferralEntity>,
    transactions: List<WalletTransactionEntity>,
    onToggleUserStatus: (ManagedUserEntity) -> Unit,
    onCycleUserRole: (ManagedUserEntity) -> Unit,
    onSetContentStatus: (CreatorContentEntity, String) -> Unit,
    onDeleteContent: (Int) -> Unit,
    onSetTrackStatus: (TrackEntity, String) -> Unit,
    onDeleteTrack: (Int) -> Unit,
    onUpdateJobStatus: (JobEntity, String) -> Unit,
    onDeleteJob: (Int) -> Unit,
    onResolveWithdrawal: (WalletTransactionEntity, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var activeTab by remember { mutableStateOf("Overview") }
    val tabs = listOf("Overview", "Users", "Content", "Music", "Jobs", "Payouts", "Referrals")

    val pendingWithdrawals = remember(transactions) {
        transactions.filter { it.category == "Withdrawal" }
    }
    val platformRevenue = remember(transactions) {
        transactions.filter { it.amount > 0 }.sumOf { it.amount }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTopBar(
            title = "Admin Dashboard",
            subtitle = "Executive controls, moderation & analytics",
            onBack = onBack
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tabs) { tab ->
                            FilterChip(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                label = { Text(tab) },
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

                when (activeTab) {
                    "Overview" -> {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AdminKpiCard("Platform Revenue", formatUsd(platformRevenue), EmeraldSignal, Modifier.weight(1f))
                                AdminKpiCard("Active Users", "${users.count { it.status == "Active" }}/${users.size}", CyberCyan, Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AdminKpiCard("Pending Payouts", "${pendingWithdrawals.count { it.status == "Pending" }}", AmberGold, Modifier.weight(1f))
                                AdminKpiCard("Review Queue", "${contents.count { it.status == "Pending Review" } + tracks.count { it.status == "Pending Review" }}", PlasmaMagenta, Modifier.weight(1f))
                            }
                        }
                        item {
                            GlassCard(accentGlow = true, modifier = Modifier.fillMaxWidth()) {
                                SectionHeader(title = "International Revenue Report", subtitle = "Monthly platform gross volume (local ledger)")
                                Spacer(modifier = Modifier.height(8.dp))
                                RevenueLineChart(
                                    dataPoints = listOf(4200f, 5900f, 8100f, 11400f, 14900f, 18450f),
                                    labels = listOf("Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                                )
                            }
                        }
                    }

                    "Users" -> {
                        items(users, key = { it.id }) { user ->
                            val (sColor, sBg) = statusColors(user.status)
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${user.email} • ${user.country}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusPill(label = user.role, color = ElectricViolet)
                                            StatusPill(label = user.status, color = sColor, bgColor = sBg)
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { onCycleUserRole(user) }) {
                                            Icon(Icons.Rounded.SwapHoriz, contentDescription = "Switch role", tint = CyberCyan)
                                        }
                                        IconButton(onClick = { onToggleUserStatus(user) }) {
                                            Icon(
                                                imageVector = if (user.status == "Active") Icons.Rounded.Block else Icons.Rounded.CheckCircle,
                                                contentDescription = "Toggle user status",
                                                tint = if (user.status == "Active") AmberGold else EmeraldSignal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Content" -> {
                        items(contents, key = { it.id }) { c ->
                            val (sColor, sBg) = statusColors(c.status)
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(c.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${c.contentType} • By ${c.creatorName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        StatusPill(label = c.status, color = sColor, bgColor = sBg)
                                    }
                                    Row {
                                        IconButton(onClick = { onSetContentStatus(c, "Published") }) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Approve", tint = EmeraldSignal)
                                        }
                                        IconButton(onClick = { onSetContentStatus(c, "Rejected") }) {
                                            Icon(Icons.Rounded.Block, contentDescription = "Reject", tint = AmberGold)
                                        }
                                        IconButton(onClick = { onDeleteContent(c.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete), tint = CrimsonAlert)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Music" -> {
                        items(tracks, key = { it.id }) { track ->
                            val (sColor, sBg) = statusColors(track.status)
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(track.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${track.artist} • ${track.licenseType}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        StatusPill(label = track.status, color = sColor, bgColor = sBg)
                                    }
                                    Row {
                                        IconButton(onClick = { onSetTrackStatus(track, "Licensed") }) {
                                            Icon(Icons.Rounded.Verified, contentDescription = "License track", tint = EmeraldSignal)
                                        }
                                        IconButton(onClick = { onSetTrackStatus(track, "Suspended") }) {
                                            Icon(Icons.Rounded.Block, contentDescription = "Suspend track", tint = AmberGold)
                                        }
                                        IconButton(onClick = { onDeleteTrack(track.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete), tint = CrimsonAlert)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Jobs" -> {
                        items(jobs, key = { it.id }) { job ->
                            val (sColor, sBg) = statusColors(job.status)
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(job.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${job.company} • ${formatUsd(job.budget)}", style = MaterialTheme.typography.bodySmall, color = EmeraldSignal)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        StatusPill(label = job.status, color = sColor, bgColor = sBg)
                                    }
                                    Row {
                                        IconButton(onClick = { onUpdateJobStatus(job, if (job.status == "Open") "Closed" else "Open") }) {
                                            Icon(Icons.Rounded.SwapHoriz, contentDescription = "Toggle job status", tint = CyberCyan)
                                        }
                                        IconButton(onClick = { onDeleteJob(job.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.cd_delete), tint = CrimsonAlert)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Payouts" -> {
                        items(pendingWithdrawals, key = { it.id }) { tx ->
                            val (sColor, sBg) = statusColors(tx.status)
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tx.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${tx.referenceCode} • ${formatUsd(kotlin.math.abs(tx.amount))}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        StatusPill(label = tx.status, color = sColor, bgColor = sBg)
                                    }
                                    if (tx.status == "Pending") {
                                        Row {
                                            IconButton(onClick = { onResolveWithdrawal(tx, true) }) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Approve payout", tint = EmeraldSignal)
                                            }
                                            IconButton(onClick = { onResolveWithdrawal(tx, false) }) {
                                                Icon(Icons.Rounded.Block, contentDescription = "Reject and refund", tint = CrimsonAlert)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Referrals" -> {
                        items(referrals, key = { it.id }) { ref ->
                            val (sColor, sBg) = statusColors(ref.status)
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ref.referredName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${ref.region} • ${ref.commissionRate}% share", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(formatUsd(ref.earnedAmount), style = MaterialTheme.typography.titleSmall, color = EmeraldSignal)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        StatusPill(label = ref.status, color = sColor, bgColor = sBg)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, contentPadding = 14.dp) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
    }
}
