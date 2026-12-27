package com.brechq.voicely.ui.models

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brechq.voicely.core.design.components.VoicelyCard
import com.brechq.voicely.core.design.components.VoicelyTierBadge
import com.brechq.voicely.core.design.theme.VoicelyTheme
import com.brechq.voicely.core.models.ModelCatalog
import com.brechq.voicely.core.models.ModelDownloadState
import com.brechq.voicely.core.models.ModelSpec

@Composable
fun LocalModelsScreen(
    viewModel: ModelsViewModel,
    snackbarHostState: SnackbarHostState,
    onOpenSetup: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ModelsEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoicelyTheme.colors.stoneCanvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VoicelyTheme.spacing.dp16),
        verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp12),
    ) {
        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))

        // Header Row (matches Screen 04)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Local Models",
                style = VoicelyTheme.type.screenTitle,
                color = VoicelyTheme.colors.primaryInkLight,
            )
            Surface(
                onClick = onOpenSetup,
                shape = RoundedCornerShape(50),
                color = VoicelyTheme.colors.cardSurface,
                border = BorderStroke(1.dp, VoicelyTheme.colors.hairlineLight),
                modifier = Modifier.semantics {
                    contentDescription = "Language filter ${state.languageFilterLabel}, tap to open Model Setup"
                },
            ) {
                Text(
                    text = state.languageFilterLabel,
                    style = VoicelyTheme.type.caption,
                    color = VoicelyTheme.colors.primaryInkLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
        }

        // Measured Phone Spec Strip + Edit
        Surface(
            shape = RoundedCornerShape(VoicelyTheme.radius.r12),
            color = VoicelyTheme.colors.tonalSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VoicelyTheme.spacing.dp12, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (state.isScanning) "Scanning device specs…" else state.specSummary,
                    style = VoicelyTheme.type.monoCaption,
                    color = VoicelyTheme.colors.mutedStoneLight,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Edit",
                    style = VoicelyTheme.type.labelSemiBold,
                    color = VoicelyTheme.colors.primaryInkLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(VoicelyTheme.radius.r8))
                        .clickable(onClick = onOpenSetup)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }

        // Plain-English Beginner Guide Card
        Surface(
            shape = RoundedCornerShape(VoicelyTheme.radius.r16),
            color = VoicelyTheme.colors.tonalSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(VoicelyTheme.spacing.dp16),
                verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp4),
            ) {
                Text(
                    text = "New here? How models work",
                    style = VoicelyTheme.type.labelSemiBold,
                    color = VoicelyTheme.colors.primaryInkLight,
                )
                Text(
                    text = "Models turn your voice into text on your phone. Pick Balanced to start, Light to save space, or Heavy for the highest accuracy. Download once and switch anytime.",
                    style = VoicelyTheme.type.caption,
                    color = VoicelyTheme.colors.mutedStoneLight,
                )
            }
        }

        // Recommended Tiers Section
        Text(
            text = "RECOMMENDED FOR YOUR PHONE",
            style = VoicelyTheme.type.monoCaption,
            color = VoicelyTheme.colors.mutedStoneLight,
            modifier = Modifier.padding(top = VoicelyTheme.spacing.dp4),
        )

        ModelCatalog.RECOMMENDED_TIERS.forEach { spec ->
            val downloadState = state.downloadStates[spec.id] ?: ModelDownloadState.NotInstalled
            val isSelected = state.selectedModelId == spec.id && downloadState is ModelDownloadState.Installed
            RecommendedTierCard(
                spec = spec,
                downloadState = downloadState,
                isSelected = isSelected,
                onDownload = { viewModel.downloadModel(spec) },
                onCancel = { viewModel.cancelDownload(spec.id) },
                onSelect = { viewModel.selectModel(spec) },
                onRemove = { viewModel.requestRemove(spec) },
            )
        }

        // More Variations Catalog
        Text(
            text = "MORE VARIATIONS",
            style = VoicelyTheme.type.monoCaption,
            color = VoicelyTheme.colors.mutedStoneLight,
            modifier = Modifier.padding(top = VoicelyTheme.spacing.dp4),
        )

        VoicelyCard(
            cornerRadius = VoicelyTheme.radius.r16,
            contentPadding = PaddingValues(vertical = VoicelyTheme.spacing.dp4),
        ) {
            ModelCatalog.VARIATIONS.forEachIndexed { index, spec ->
                val downloadState = state.downloadStates[spec.id] ?: ModelDownloadState.NotInstalled
                val isSelected = state.selectedModelId == spec.id && downloadState is ModelDownloadState.Installed
                VariationRow(
                    spec = spec,
                    downloadState = downloadState,
                    isSelected = isSelected,
                    onDownloadOrInfo = {
                        if (spec.isAvailable) viewModel.downloadModel(spec)
                        else viewModel.showUnavailableInfo(spec)
                    },
                    onCancel = { viewModel.cancelDownload(spec.id) },
                    onSelect = { viewModel.selectModel(spec) },
                    onRemove = { viewModel.requestRemove(spec) },
                )
                if (index < ModelCatalog.VARIATIONS.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = VoicelyTheme.spacing.dp16),
                        color = VoicelyTheme.colors.hairlineLight,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))
    }

    state.pendingRemoveModel?.let { spec ->
        AlertDialog(
            onDismissRequest = viewModel::dismissRemove,
            containerColor = VoicelyTheme.colors.cardSurface,
            title = {
                Text(
                    text = "Remove ${spec.name}?",
                    style = VoicelyTheme.type.cardHeader,
                    color = VoicelyTheme.colors.primaryInkLight,
                )
            },
            text = {
                Text(
                    text = "This frees ${spec.sizeLabel} of device storage. You can download it again anytime.",
                    style = VoicelyTheme.type.body,
                    color = VoicelyTheme.colors.mutedStoneLight,
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmRemove,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoicelyTheme.colors.signalRed,
                        contentColor = VoicelyTheme.colors.cardSurface,
                    ),
                    shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                ) {
                    Text("Remove", style = VoicelyTheme.type.labelSemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissRemove) {
                    Text("Cancel", color = VoicelyTheme.colors.mutedStoneLight)
                }
            },
        )
    }

    state.infoUnavailableModel?.let { spec ->
        AlertDialog(
            onDismissRequest = viewModel::dismissUnavailableInfo,
            containerColor = VoicelyTheme.colors.cardSurface,
            title = {
                Text(
                    text = "${spec.name} unavailable",
                    style = VoicelyTheme.type.cardHeader,
                    color = VoicelyTheme.colors.primaryInkLight,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8)) {
                    Text(
                        text = spec.unavailableReason ?: "This model runtime is not bundled in this build.",
                        style = VoicelyTheme.type.body,
                        color = VoicelyTheme.colors.mutedStoneLight,
                    )
                    Text(
                        text = "Format: ${spec.formatLabel}\nLanguages: ${spec.languageCoverage}",
                        style = VoicelyTheme.type.monoCaption,
                        color = VoicelyTheme.colors.primaryInkLight,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::dismissUnavailableInfo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoicelyTheme.colors.obsidian,
                        contentColor = VoicelyTheme.colors.primaryInkDark,
                    ),
                    shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                ) {
                    Text("Close", style = VoicelyTheme.type.labelSemiBold)
                }
            },
        )
    }
}

@Composable
private fun RecommendedTierCard(
    spec: ModelSpec,
    downloadState: ModelDownloadState,
    isSelected: Boolean,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onSelect: () -> Unit,
    onRemove: () -> Unit,
) {
    val isInstalled = downloadState is ModelDownloadState.Installed

    VoicelyCard(
        selected = isSelected,
        cornerRadius = VoicelyTheme.radius.r16,
        contentPadding = PaddingValues(VoicelyTheme.spacing.dp16),
        onClick = if (isInstalled) onSelect else null,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
                modifier = Modifier.weight(1f),
            ) {
                VoicelyTierBadge(
                    text = spec.tier.badgeLabel,
                    selected = isSelected,
                )
                Text(
                    text = spec.name,
                    style = VoicelyTheme.type.bodySemiBold,
                    color = VoicelyTheme.colors.primaryInkLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            when (downloadState) {
                is ModelDownloadState.NotInstalled, is ModelDownloadState.Error -> {
                    val isHeavy = spec.id == ModelCatalog.HEAVY_ID
                    Surface(
                        onClick = onDownload,
                        shape = RoundedCornerShape(50),
                        color = if (isHeavy) VoicelyTheme.colors.obsidian else VoicelyTheme.colors.tonalSurface,
                    ) {
                        Text(
                            text = if (downloadState is ModelDownloadState.Error) "Retry" else "Download",
                            style = VoicelyTheme.type.caption,
                            color = if (isHeavy) VoicelyTheme.colors.primaryInkDark else VoicelyTheme.colors.primaryInkLight,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                is ModelDownloadState.Downloading -> {
                    Surface(
                        onClick = onCancel,
                        shape = RoundedCornerShape(50),
                        color = VoicelyTheme.colors.tonalSurface,
                    ) {
                        Text(
                            text = "Cancel",
                            style = VoicelyTheme.type.caption,
                            color = VoicelyTheme.colors.primaryInkLight,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                is ModelDownloadState.Installed -> {
                    Surface(
                        onClick = onRemove,
                        shape = RoundedCornerShape(50),
                        color = VoicelyTheme.colors.tonalSurface,
                    ) {
                        Text(
                            text = if (isSelected) "Active" else "Installed",
                            style = VoicelyTheme.type.caption,
                            color = VoicelyTheme.colors.primaryInkLight,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))
        Text(
            text = spec.summary,
            style = VoicelyTheme.type.monoCaption,
            color = VoicelyTheme.colors.mutedStoneLight,
        )

        if (downloadState is ModelDownloadState.Downloading) {
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))
            LinearProgressIndicator(
                progress = { downloadState.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = VoicelyTheme.colors.obsidian,
                trackColor = VoicelyTheme.colors.tonalSurface,
            )
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))
            val pct = (downloadState.progress * 100).toInt()
            val doneMb = downloadState.bytesDownloaded / (1024 * 1024)
            val totalMb = (downloadState.totalBytes / (1024 * 1024)).coerceAtLeast(1)
            Text(
                text = "Downloading · $doneMb / $totalMb MB ($pct%)",
                style = VoicelyTheme.type.monoCaption,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
        } else if (downloadState is ModelDownloadState.Error) {
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))
            Text(
                text = downloadState.message,
                style = VoicelyTheme.type.caption,
                color = VoicelyTheme.colors.signalRed,
            )
        } else if (isInstalled) {
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))
            Text(
                text = if (isSelected) "Selected for dictation · Tap badge to remove" else "Tap card to use · Tap badge to remove",
                style = VoicelyTheme.type.caption,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
        }
    }
}

@Composable
private fun VariationRow(
    spec: ModelSpec,
    downloadState: ModelDownloadState,
    isSelected: Boolean,
    onDownloadOrInfo: () -> Unit,
    onCancel: () -> Unit,
    onSelect: () -> Unit,
    onRemove: () -> Unit,
) {
    val isInstalled = downloadState is ModelDownloadState.Installed
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isInstalled) Modifier.clickable(onClick = onSelect) else Modifier,
            )
            .padding(horizontal = VoicelyTheme.spacing.dp16, vertical = VoicelyTheme.spacing.dp12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spec.name,
                    style = VoicelyTheme.type.labelSemiBold,
                    color = if (spec.isAvailable) {
                        VoicelyTheme.colors.primaryInkLight
                    } else {
                        VoicelyTheme.colors.mutedStoneLight
                    },
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = spec.summary,
                    style = VoicelyTheme.type.monoCaption,
                    color = VoicelyTheme.colors.mutedStoneLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            when {
                !spec.isAvailable -> {
                    Text(
                        text = "Unavailable",
                        style = VoicelyTheme.type.caption,
                        color = VoicelyTheme.colors.mutedStoneLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(VoicelyTheme.radius.r8))
                            .clickable(onClick = onDownloadOrInfo)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
                downloadState is ModelDownloadState.Downloading -> {
                    Text(
                        text = "Cancel",
                        style = VoicelyTheme.type.labelSemiBold,
                        color = VoicelyTheme.colors.primaryInkLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(VoicelyTheme.radius.r8))
                            .clickable(onClick = onCancel)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
                isInstalled -> {
                    Text(
                        text = if (isSelected) "Active" else "Remove",
                        style = VoicelyTheme.type.labelSemiBold,
                        color = VoicelyTheme.colors.primaryInkLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(VoicelyTheme.radius.r8))
                            .clickable(onClick = onRemove)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
                else -> {
                    Text(
                        text = if (downloadState is ModelDownloadState.Error) "Retry" else "Get",
                        style = VoicelyTheme.type.labelSemiBold,
                        color = VoicelyTheme.colors.primaryInkLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(VoicelyTheme.radius.r8))
                            .clickable(onClick = onDownloadOrInfo)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }

        if (downloadState is ModelDownloadState.Downloading) {
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))
            LinearProgressIndicator(
                progress = { downloadState.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = VoicelyTheme.colors.obsidian,
                trackColor = VoicelyTheme.colors.tonalSurface,
            )
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))
            val pct = (downloadState.progress * 100).toInt()
            Text(
                text = "Downloading ($pct%)",
                style = VoicelyTheme.type.monoCaption,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
        } else if (downloadState is ModelDownloadState.Error) {
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))
            Text(
                text = downloadState.message,
                style = VoicelyTheme.type.caption,
                color = VoicelyTheme.colors.signalRed,
            )
        }
    }
}
