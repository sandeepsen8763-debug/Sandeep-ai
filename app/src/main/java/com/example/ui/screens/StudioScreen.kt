package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CreatorContentEntity
import com.example.ui.components.AiBadgeChip
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatUsd
import com.example.ui.components.shareText
import com.example.ui.components.statusColors
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlasmaMagenta
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AiStudioUiState

@Composable
fun StudioScreen(
    contents: List<CreatorContentEntity>,
    aiState: AiStudioUiState,
    onUploadContent: (title: String, type: String, description: String, mediaUri: String?) -> Unit,
    onLikeContent: (CreatorContentEntity) -> Unit,
    onGenerateBrief: (topic: String, type: String) -> Unit
) {
    val context = LocalContext.current
    var pendingType by remember { mutableStateOf("VIDEO") }
    var pendingUri by remember { mutableStateOf<String?>(null) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var briefTopic by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {}
            pendingUri = uri.toString()
        }
        pendingType = "IMAGE"
        showUploadDialog = true
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {}
            pendingUri = uri.toString()
        }
        pendingType = "VIDEO"
        showUploadDialog = true
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {}
            pendingUri = uri.toString()
        }
        pendingType = "AUDIO"
        showUploadDialog = true
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Studio Banner
            item {
                val shape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .clip(shape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_card_1798047572495),
                        contentDescription = stringResource(R.string.cd_studio_banner),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(ObsidianBlack.copy(alpha = 0.25f), ObsidianBlack.copy(alpha = 0.90f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StatusPill(label = "CREATOR UPLOAD STUDIO", color = PlasmaMagenta)
                        Text("Publish Globally", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                        Text("Upload videos, music, and visual packs with transparent earnings.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            // Direct Upload Actions (Zero-permission Photo Picker & SAF)
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    UploadTypeTile(
                        label = "Video",
                        icon = Icons.Rounded.Videocam,
                        accent = PlasmaMagenta,
                        modifier = Modifier.weight(1f).testTag("studio_upload_video"),
                        onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) }
                    )
                    UploadTypeTile(
                        label = "Audio",
                        icon = Icons.Rounded.AudioFile,
                        accent = CyberCyan,
                        modifier = Modifier.weight(1f).testTag("studio_upload_audio"),
                        onClick = { audioPicker.launch(arrayOf("audio/*")) }
                    )
                    UploadTypeTile(
                        label = "Image",
                        icon = Icons.Rounded.Image,
                        accent = EmeraldSignal,
                        modifier = Modifier.weight(1f).testTag("studio_upload_image"),
                        onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                    )
                }
            }

            // AI Creator Concept Assistant
            item {
                GlassCard(accentGlow = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AI Script & Idea Studio", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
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
                            value = briefTopic,
                            onValueChange = { briefTopic = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Topic: launch reel, beat pack...", color = TextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        NeonGradientButton(
                            text = "Generate",
                            icon = Icons.Rounded.AutoAwesome,
                            enabled = !aiState.isLoading,
                            onClick = { onGenerateBrief(briefTopic, pendingType) },
                            testTag = "studio_ai_generate_button"
                        )
                    }
                    if (aiState.isLoading) {
                        Spacer(modifier = Modifier.height(10.dp))
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PlasmaMagenta, strokeWidth = 2.dp)
                    }
                    if (!aiState.brief.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(aiState.brief, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            // Content Management List
            item {
                SectionHeader(
                    title = "Content Library",
                    subtitle = "${contents.count { it.status == "Published" }} published • ${contents.count { it.status == "Pending Review" }} in review"
                )
            }

            items(contents, key = { it.id }) { item ->
                val (sColor, sBg) = statusColors(item.status)
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!item.mediaUri.isNullOrBlank() && item.contentType == "IMAGE") {
                                AsyncImage(
                                    model = item.mediaUri,
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(
                                        id = if (item.contentType == "AUDIO") R.drawable.img_album_cosmic_1798047570677 else R.drawable.img_studio_card_1798047572495
                                    ),
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusPill(label = item.contentType, color = when (item.contentType) {
                                    "VIDEO" -> PlasmaMagenta
                                    "AUDIO" -> CyberCyan
                                    else -> EmeraldSignal
                                })
                                StatusPill(label = item.status, color = sColor, bgColor = sBg)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "By ${item.creatorName} • ${item.views} views • ${formatUsd(item.revenueGenerated)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onLikeContent(item) }) {
                            Icon(Icons.Rounded.Favorite, contentDescription = stringResource(R.string.cd_favorite), tint = PlasmaMagenta)
                        }
                        Text("${item.likes}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Spacer(modifier = Modifier.size(12.dp))
                        IconButton(onClick = {
                            shareText(
                                context,
                                item.title,
                                "Check out '${item.title}' by ${item.creatorName} on YOUR BRAND — International AI Super App!"
                            )
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share), tint = ElectricViolet)
                        }
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("Publish $pendingType", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (pendingUri != null) "Media file attached via Android Picker." else "No file selected (metadata draft will be saved).",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (pendingUri != null) EmeraldSignal else AmberGold
                    )
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUploadContent(title, pendingType, desc, pendingUri)
                    pendingUri = null
                    showUploadDialog = false
                }) { Text("Upload", color = ElectricViolet) }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingUri = null
                    showUploadDialog = false
                }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun UploadTypeTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier,
        contentPadding = 14.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(28.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        }
    }
}
