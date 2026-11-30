package com.camroam.roamcam.features.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camroam.roamcam.core.i18n.AppLanguage
import com.camroam.roamcam.core.i18n.AppStrings
import com.camroam.roamcam.core.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    language: AppLanguage,
    useMiles: Boolean,
    strings: AppStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    onUseMilesChange: (Boolean) -> Unit,
    onOpenPrivacy: () -> Unit,
    onBack: () -> Unit
) {
    var langExpanded by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = { Text(strings.settingsTitle, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = AppColors.TextPrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SectionHeader(strings.preferences)
            SettingsTile(
                icon = Icons.Rounded.Language,
                color = AppColors.Cyan,
                title = strings.language,
                onClick = { langExpanded = true },
                trailing = {
                    Box {
                        Text(language.displayName, color = AppColors.Cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        DropdownMenu(
                            expanded = langExpanded,
                            onDismissRequest = { langExpanded = false },
                            modifier = Modifier.background(AppColors.SurfaceCard)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang.displayName, color = AppColors.TextPrimary) },
                                    onClick = {
                                        onLanguageChange(lang)
                                        langExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            )

            SettingsTile(
                icon = Icons.Rounded.Straighten,
                color = AppColors.Emerald,
                title = strings.distanceUnit,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (useMiles) strings.miles else strings.kilometers, color = AppColors.TextSecondary, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = useMiles,
                            onCheckedChange = onUseMilesChange,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = AppColors.Cyan)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(strings.about)

            SettingsTile(
                icon = Icons.Rounded.PrivacyTip,
                color = AppColors.PurpleGlow,
                title = strings.privacyPolicy,
                onClick = onOpenPrivacy
            )

            SettingsTile(
                icon = Icons.Rounded.Info,
                color = AppColors.HotOrange,
                title = strings.version,
                trailing = {
                    Text("1.0.0", color = AppColors.TextMuted, fontSize = 13.sp)
                }
            )

            SettingsTile(
                icon = Icons.Rounded.CreditCard,
                color = AppColors.TextSecondary,
                title = strings.imageCredits,
                onClick = { showCreditsDialog = true }
            )
        }
    }

    if (showCreditsDialog) {
        AlertDialog(
            onDismissRequest = { showCreditsDialog = false },
            containerColor = AppColors.SurfaceCard,
            title = { Text(strings.imageCredits, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(strings.creditsBody, color = AppColors.TextSecondary, fontSize = 13.sp, lineHeight = 20.sp) },
            confirmButton = {
                TextButton(onClick = { showCreditsDialog = false }) {
                    Text(strings.close, color = AppColors.Cyan, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        color = AppColors.Cyan,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsTile(
    icon: ImageVector,
    color: Color,
    title: String,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        color = AppColors.SurfaceCard,
        border = BorderStroke(1.dp, AppColors.BorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(title, color = AppColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
            when {
                trailing != null -> trailing()
                onClick != null -> Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, tint = AppColors.TextMuted, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(
    strings: AppStrings,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = AppColors.Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Background),
                title = { Text(strings.privacyPolicy, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, contentDescription = null, tint = AppColors.TextPrimary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column {
                Text("RoamCam ${strings.privacyPolicy}", color = AppColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Last updated: November 2026", color = AppColors.TextMuted, fontSize = 13.sp)
            }

            strings.privacySections.forEach { (heading, body) ->
                Column {
                    Text(heading, color = AppColors.Cyan, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(body, color = AppColors.TextSecondary, fontSize = 13.5.sp, lineHeight = 20.sp)
                }
            }
        }
    }
}
