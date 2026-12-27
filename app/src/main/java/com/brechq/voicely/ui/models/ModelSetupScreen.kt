package com.brechq.voicely.ui.models

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brechq.voicely.core.design.components.VoicelyCard
import com.brechq.voicely.core.design.icons.VoicelyIcons
import com.brechq.voicely.core.design.theme.VoicelyTheme
import com.brechq.voicely.core.models.WhisperLanguages
import com.brechq.voicely.ui.record.QuickLanguageSheet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelSetupScreen(
    viewModel: ModelsViewModel,
    onBackToModels: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAllLanguagesSheet by rememberSaveable { mutableStateOf(false) }

    val inlineResults = remember(state.languageSearchQuery) {
        if (state.languageSearchQuery.isBlank()) emptyList()
        else WhisperLanguages.search(state.languageSearchQuery).take(8)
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

        // Header matching Screen 03
        Column(verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp4)) {
            Text(
                text = "Model Setup",
                style = VoicelyTheme.type.screenTitle,
                color = VoicelyTheme.colors.primaryInkLight,
            )
            Text(
                text = "Matched to your phone and language",
                style = VoicelyTheme.type.label,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
        }

        // Device Benchmark Card
        VoicelyCard(
            cornerRadius = VoicelyTheme.radius.r20,
            contentPadding = PaddingValues(VoicelyTheme.spacing.dp16),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "DEVICE BENCHMARK",
                    style = VoicelyTheme.type.monoCaption,
                    color = VoicelyTheme.colors.mutedStoneLight,
                )
                if (state.isScanning) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 1.6.dp,
                            color = VoicelyTheme.colors.primaryInkLight,
                        )
                        Text(
                            text = "Scanning…",
                            style = VoicelyTheme.type.labelSemiBold,
                            color = VoicelyTheme.colors.mutedStoneLight,
                        )
                    }
                } else {
                    Text(
                        text = "Re-scan",
                        style = VoicelyTheme.type.labelSemiBold,
                        color = VoicelyTheme.colors.primaryInkLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(VoicelyTheme.radius.r8))
                            .clickable(onClick = viewModel::runDeviceScan)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
            ) {
                MetricTile(
                    label = "RAM",
                    value = state.ramGb?.let { "$it GB" } ?: "—",
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "CPU",
                    value = state.cpuCores?.let { "$it Cores" } ?: "—",
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = "SPEED",
                    value = state.speedTier.label,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))
            Text(
                text = if (state.benchmarkMs != null) {
                    "Measured on-device (${state.benchmarkMs} ms compute pass) to suggest models that run smoothly."
                } else {
                    "Measured once to suggest models that run smoothly on your phone."
                },
                style = VoicelyTheme.type.caption,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
        }

        // Spoken Language Picker Card
        VoicelyCard(
            cornerRadius = VoicelyTheme.radius.r20,
            contentPadding = PaddingValues(VoicelyTheme.spacing.dp16),
        ) {
            Text(
                text = "Spoken Language",
                style = VoicelyTheme.type.cardHeader,
                color = VoicelyTheme.colors.primaryInkLight,
            )
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            OutlinedTextField(
                value = state.languageSearchQuery,
                onValueChange = viewModel::onLanguageQueryChange,
                placeholder = {
                    Text(
                        text = "Search ${WhisperLanguages.ALL.size} languages",
                        style = VoicelyTheme.type.label,
                        color = VoicelyTheme.colors.mutedStoneLight,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = VoicelyIcons.Search,
                        contentDescription = null,
                        tint = VoicelyTheme.colors.mutedStoneLight,
                        modifier = Modifier.size(18.dp),
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VoicelyTheme.colors.primaryInkLight,
                    unfocusedBorderColor = VoicelyTheme.colors.hairlineLight,
                    focusedContainerColor = VoicelyTheme.colors.stoneCanvas,
                    unfocusedContainerColor = VoicelyTheme.colors.stoneCanvas,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            if (state.languageSearchQuery.isNotBlank()) {
                Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))
                if (inlineResults.isEmpty()) {
                    Text(
                        text = "No languages match “${state.languageSearchQuery}”.",
                        style = VoicelyTheme.type.label,
                        color = VoicelyTheme.colors.mutedStoneLight,
                        modifier = Modifier.padding(vertical = VoicelyTheme.spacing.dp8),
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                        color = VoicelyTheme.colors.stoneCanvas,
                        border = BorderStroke(1.dp, VoicelyTheme.colors.hairlineLight),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            inlineResults.forEachIndexed { idx, lang ->
                                val isSelected = state.selectedLanguageCode == lang.code
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectLanguage(lang.code) }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = lang.displayName,
                                        style = if (isSelected) VoicelyTheme.type.labelSemiBold else VoicelyTheme.type.label,
                                        color = VoicelyTheme.colors.primaryInkLight,
                                    )
                                    Text(
                                        text = lang.shortLabel,
                                        style = VoicelyTheme.type.monoCaption,
                                        color = VoicelyTheme.colors.mutedStoneLight,
                                    )
                                }
                                if (idx < inlineResults.lastIndex) {
                                    HorizontalDivider(color = VoicelyTheme.colors.hairlineLight)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            // Multilingual Auto Selected Obsidian Card
            val isAutoSelected = state.selectedLanguageCode == WhisperLanguages.AUTO.code
            Surface(
                onClick = { viewModel.selectLanguage(WhisperLanguages.AUTO.code) },
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                color = if (isAutoSelected) VoicelyTheme.colors.obsidian else VoicelyTheme.colors.tonalSurface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VoicelyTheme.spacing.dp16, vertical = VoicelyTheme.spacing.dp12),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Multilingual (Auto)",
                            style = VoicelyTheme.type.labelSemiBold,
                            color = if (isAutoSelected) {
                                VoicelyTheme.colors.primaryInkDark
                            } else {
                                VoicelyTheme.colors.primaryInkLight
                            },
                        )
                        Text(
                            text = "${WhisperLanguages.ALL.size} languages · Switch naturally",
                            style = VoicelyTheme.type.caption,
                            color = if (isAutoSelected) {
                                VoicelyTheme.colors.mutedStoneDark
                            } else {
                                VoicelyTheme.colors.mutedStoneLight
                            },
                        )
                    }
                    if (isAutoSelected) {
                        Icon(
                            imageVector = VoicelyIcons.Check,
                            contentDescription = "Selected",
                            tint = VoicelyTheme.colors.primaryInkDark,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            // Quick Language Selection Chips + "+91 more"
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
                verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
            ) {
                WhisperLanguages.QUICK_CHIPS.forEach { lang ->
                    val isSelected = state.selectedLanguageCode == lang.code
                    Surface(
                        onClick = { viewModel.selectLanguage(lang.code) },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) {
                            VoicelyTheme.colors.obsidian
                        } else {
                            VoicelyTheme.colors.cardSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) VoicelyTheme.colors.obsidian else VoicelyTheme.colors.hairlineLight,
                        ),
                    ) {
                        Text(
                            text = lang.displayName,
                            style = VoicelyTheme.type.caption,
                            color = if (isSelected) {
                                VoicelyTheme.colors.primaryInkDark
                            } else {
                                VoicelyTheme.colors.primaryInkLight
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                Surface(
                    onClick = { showAllLanguagesSheet = true },
                    shape = RoundedCornerShape(50),
                    color = VoicelyTheme.colors.tonalSurface,
                ) {
                    Text(
                        text = "+${WhisperLanguages.REMAINING_COUNT} more",
                        style = VoicelyTheme.type.caption,
                        color = VoicelyTheme.colors.mutedStoneLight,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))

            Surface(
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                color = VoicelyTheme.colors.tonalSurface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(VoicelyTheme.spacing.dp12),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Not sure which to choose?",
                        style = VoicelyTheme.type.labelSemiBold,
                        color = VoicelyTheme.colors.primaryInkLight,
                    )
                    Text(
                        text = "Keep Multilingual if you switch between languages. Each model downloads once and works offline afterward.",
                        style = VoicelyTheme.type.caption,
                        color = VoicelyTheme.colors.mutedStoneLight,
                    )
                }
            }
        }

        // Primary CTA button returning to Local Models
        Button(
            onClick = onBackToModels,
            shape = RoundedCornerShape(VoicelyTheme.radius.r12),
            colors = ButtonDefaults.buttonColors(
                containerColor = VoicelyTheme.colors.obsidian,
                contentColor = VoicelyTheme.colors.primaryInkDark,
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text(
                text = "View ${state.matchedTierCount} Matched Model${if (state.matchedTierCount == 1) "" else "s"}",
                style = VoicelyTheme.type.labelSemiBold,
            )
        }

        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))
    }

    if (showAllLanguagesSheet) {
        QuickLanguageSheet(
            selectedCode = state.selectedLanguageCode,
            onSelect = { code ->
                viewModel.selectLanguage(code)
                showAllLanguagesSheet = false
            },
            onDismiss = { showAllLanguagesSheet = false },
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(VoicelyTheme.radius.r12),
        color = VoicelyTheme.colors.tonalSurface,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = VoicelyTheme.spacing.dp12, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = VoicelyTheme.type.monoCaption,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
            Text(
                text = value,
                style = VoicelyTheme.type.labelSemiBold,
                color = VoicelyTheme.colors.primaryInkLight,
                maxLines = 1,
            )
        }
    }
}
