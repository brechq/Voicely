package com.brechq.voicely.ui.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.brechq.voicely.R
import com.brechq.voicely.core.design.components.VoicelyCard
import com.brechq.voicely.core.design.icons.VoicelyIcons
import com.brechq.voicely.core.design.theme.VoicelyTheme
import kotlinx.coroutines.launch

private const val SOCIABUZZ_URL = "https://sociabuzz.com/brechq/tribe"
private const val GITHUB_URL = "https://github.com/brechq/Voicely"

@Composable
fun AboutScreen(
    snackbarHostState: SnackbarHostState,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoicelyTheme.colors.stoneCanvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VoicelyTheme.spacing.dp16),
        verticalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp12),
    ) {
        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))
        Text(
            text = "Developer",
            style = VoicelyTheme.type.screenTitle,
            color = VoicelyTheme.colors.primaryInkLight,
        )

        // Developer Profile Card (exact Screen 05)
        VoicelyCard(
            cornerRadius = VoicelyTheme.radius.r20,
            contentPadding = PaddingValues(VoicelyTheme.spacing.dp24),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.dev_pfp),
                    contentDescription = "Developer avatar for brechq",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape),
                )
                Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp12))
                Text(
                    text = "brechq",
                    style = VoicelyTheme.type.cardHeader,
                    color = VoicelyTheme.colors.primaryInkLight,
                )
                Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp4))
                Text(
                    text = "@brechq · Android Developer",
                    style = VoicelyTheme.type.label,
                    color = VoicelyTheme.colors.mutedStoneLight,
                )
            }
        }

        // Support the Developer Card
        VoicelyCard(
            cornerRadius = VoicelyTheme.radius.r20,
            contentPadding = PaddingValues(VoicelyTheme.spacing.dp20),
        ) {
            Text(
                text = "SUPPORT THE DEVELOPER",
                style = VoicelyTheme.type.monoCaption,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))
            Text(
                text = "Voicely is free to use. Help fund new Android features and offline model support.",
                style = VoicelyTheme.type.label,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SOCIABUZZ_URL))
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        scope.launch {
                            snackbarHostState.showSnackbar("No browser found to open SociaBuzz.")
                        }
                    }
                },
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoicelyTheme.colors.obsidian,
                    contentColor = VoicelyTheme.colors.primaryInkDark,
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = VoicelyIcons.Heart,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(VoicelyTheme.spacing.dp8))
                Text(
                    text = "Support on SociaBuzz",
                    style = VoicelyTheme.type.labelSemiBold,
                )
            }
        }

        // Open Source Card
        VoicelyCard(
            cornerRadius = VoicelyTheme.radius.r20,
            contentPadding = PaddingValues(VoicelyTheme.spacing.dp20),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "OPEN SOURCE",
                    style = VoicelyTheme.type.monoCaption,
                    color = VoicelyTheme.colors.mutedStoneLight,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VoicelyTheme.colors.tonalSurface,
                ) {
                    Text(
                        text = "Apache-2.0",
                        style = VoicelyTheme.type.caption,
                        color = VoicelyTheme.colors.mutedStoneLight,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp8))
            Text(
                text = "Voicely is open source. Inspect the code, report issues, or build from source on GitHub.",
                style = VoicelyTheme.type.label,
                color = VoicelyTheme.colors.mutedStoneLight,
            )
            Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))
            Surface(
                enabled = true,
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL))
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        scope.launch {
                            snackbarHostState.showSnackbar("No browser found to open GitHub.")
                        }
                    }
                },
                shape = RoundedCornerShape(VoicelyTheme.radius.r12),
                color = VoicelyTheme.colors.tonalSurface,
                border = BorderStroke(1.dp, VoicelyTheme.colors.hairlineLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VoicelyTheme.spacing.dp8),
                    ) {
                        Icon(
                            imageVector = VoicelyIcons.GitHub,
                            contentDescription = null,
                            tint = VoicelyTheme.colors.primaryInkLight,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "View on GitHub",
                            style = VoicelyTheme.type.labelSemiBold,
                            color = VoicelyTheme.colors.primaryInkLight,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(VoicelyTheme.spacing.dp16))
    }
}
