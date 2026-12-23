package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.JobApplicationEntity
import com.example.data.JobEntity
import com.example.ui.components.AiBadgeChip
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.StatusPill
import com.example.ui.components.formatUsd
import com.example.ui.components.statusColors
import com.example.ui.theme.BorderGlass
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
import com.example.viewmodel.AiJobUiState

@Composable
fun JobsScreen(
    jobs: List<JobEntity>,
    applications: List<JobApplicationEntity>,
    aiState: AiJobUiState,
    onPostJob: (title: String, company: String, region: String, budget: String, category: String, workType: String, desc: String) -> Unit,
    onApplyJob: (JobEntity, String) -> Unit,
    onSubmitWork: (JobApplicationEntity, String) -> Unit,
    onApproveAndPay: (JobApplicationEntity) -> Unit,
    onAiMatchJobs: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf("Marketplace") }
    var selectedCategory by remember { mutableStateOf("All") }
    var skillsInput by remember { mutableStateOf("") }
    var showPostDialog by remember { mutableStateOf(false) }
    var applyingJob by remember { mutableStateOf<JobEntity?>(null) }
    var submittingApp by remember { mutableStateOf<JobApplicationEntity?>(null) }

    val categories = listOf("All", "Design", "AI & Data", "Audio & Music", "Development", "Marketing")
    val filteredJobs = remember(jobs, selectedCategory) {
        if (selectedCategory == "All") jobs else jobs.filter { it.category == selectedCategory }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Jobs & Online Work", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                        Text("International freelance & task marketplace", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    NeonGradientButton(
                        text = "Post Job",
                        icon = Icons.Rounded.Add,
                        onClick = { showPostDialog = true },
                        testTag = "jobs_post_button"
                    )
                }
            }

            // Tab Switcher
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Marketplace", "My Tasks (${applications.size})").forEachIndexed { idx, label ->
                        val key = if (idx == 0) "Marketplace" else "My Tasks"
                        FilterChip(
                            selected = activeTab == key,
                            onClick = { activeTab = key },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f),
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

            if (activeTab == "Marketplace") {
                // AI Job Matcher
                item {
                    GlassCard(accentGlow = true, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("AI Job Matcher", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            AiBadgeChip("Sample AI")
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        AiNoticeBanner()
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = skillsInput,
                                onValueChange = { skillsInput = it },
                                modifier = Modifier.weight(1f).testTag("ai_jobs_skills_input"),
                                placeholder = { Text("Skills: Kotlin, Audio, UI...", color = TextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            NeonGradientButton(
                                text = "Match",
                                icon = Icons.Rounded.AutoAwesome,
                                enabled = !aiState.isLoading,
                                onClick = { onAiMatchJobs(skillsInput) },
                                testTag = "ai_jobs_match_button"
                            )
                        }
                        if (aiState.isLoading) {
                            Spacer(modifier = Modifier.height(10.dp))
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PlasmaMagenta, strokeWidth = 2.dp)
                        }
                        if (aiState.matches.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                aiState.matches.forEach { m ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.05f),
                                        border = BorderStroke(0.75.dp, BorderGlass)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(m.jobTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                                Text(m.rationale, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                            }
                                            StatusPill(label = "${m.fitScore}% Fit", color = EmeraldSignal)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Category Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                    selectedLabelColor = TextPrimary,
                                    containerColor = SurfaceDark,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                items(filteredJobs, key = { it.id }) { job ->
                    val (sColor, sBg) = statusColors(job.status)
                    GlassCard(modifier = Modifier.fillMaxWidth().testTag("job_card_${job.id}")) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(job.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("${job.company} • ${job.workType}", style = MaterialTheme.typography.bodySmall, color = ElectricViolet)
                            }
                            Text(
                                text = formatUsd(job.budget),
                                style = MaterialTheme.typography.titleLarge,
                                color = EmeraldSignal
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = job.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                StatusPill(label = job.status, color = sColor, bgColor = sBg)
                                StatusPill(label = job.category, color = CyberCyan)
                            }
                            NeonGradientButton(
                                text = if (job.status == "Open") "Apply" else "Closed",
                                icon = Icons.Rounded.Send,
                                enabled = job.status == "Open",
                                onClick = { applyingJob = job }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            androidx.compose.material3.Icon(
                                Icons.Rounded.Public,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${job.region} • ${job.applicantsCount} applicants",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            } else {
                if (applications.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No active tasks yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Apply to an international job in the Marketplace to start earning.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                } else {
                    items(applications, key = { it.id }) { app ->
                        val (sColor, sBg) = statusColors(app.status)
                        GlassCard(modifier = Modifier.fillMaxWidth().testTag("task_card_${app.id}")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.jobTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(app.company, style = MaterialTheme.typography.bodySmall, color = ElectricViolet)
                                }
                                StatusPill(label = app.status, color = sColor, bgColor = sBg)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Proposal: ${app.proposal}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (app.submissionNote.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Deliverable: ${app.submissionNote}", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Payout: ${formatUsd(app.payoutAmount)}", style = MaterialTheme.typography.titleSmall, color = EmeraldSignal)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (app.status == "Applied") {
                                        NeonGradientButton(
                                            text = "Submit Work",
                                            icon = Icons.Rounded.Upload,
                                            onClick = { submittingApp = app }
                                        )
                                    } else if (app.status == "Submitted") {
                                        NeonGradientButton(
                                            text = "Approve & Pay",
                                            icon = Icons.Rounded.CheckCircle,
                                            onClick = { onApproveAndPay(app) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPostDialog) {
        var title by remember { mutableStateOf("") }
        var company by remember { mutableStateOf("") }
        var region by remember { mutableStateOf("Remote • Worldwide") }
        var budget by remember { mutableStateOf("500") }
        var category by remember { mutableStateOf("Design") }
        var workType by remember { mutableStateOf("Freelance") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPostDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("Post International Job", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Job Title") }, singleLine = true)
                    OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company / Employer") }, singleLine = true)
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Region") }, singleLine = true)
                    OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget (USD)") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = workType, onValueChange = { workType = it }, label = { Text("Type (Freelance/Online Task)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onPostJob(title, company, region, budget, category, workType, desc)
                    showPostDialog = false
                }) { Text("Publish Job", color = ElectricViolet) }
            },
            dismissButton = {
                TextButton(onClick = { showPostDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    applyingJob?.let { job ->
        var proposal by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { applyingJob = null },
            containerColor = SurfaceElevated,
            title = { Text("Apply: ${job.title}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Budget: ${formatUsd(job.budget)} • ${job.company}", style = MaterialTheme.typography.bodySmall, color = EmeraldSignal)
                    OutlinedTextField(
                        value = proposal,
                        onValueChange = { proposal = it },
                        label = { Text("Your Proposal & Experience") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onApplyJob(job, proposal)
                    applyingJob = null
                }) { Text("Send Application", color = ElectricViolet) }
            },
            dismissButton = {
                TextButton(onClick = { applyingJob = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    submittingApp?.let { app ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { submittingApp = null },
            containerColor = SurfaceElevated,
            title = { Text("Submit Deliverable", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Work summary or deliverable link") },
                    minLines = 3
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSubmitWork(app, note)
                    submittingApp = null
                }) { Text("Submit", color = ElectricViolet) }
            },
            dismissButton = {
                TextButton(onClick = { submittingApp = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}
