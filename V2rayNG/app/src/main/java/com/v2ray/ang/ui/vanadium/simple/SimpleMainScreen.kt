package com.v2ray.ang.ui.vanadium.simple

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.ThemeManager
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.ui.mobile.main.ServerStatusFilter
import com.v2ray.ang.ui.mobile.main.component.MainDestination
import com.v2ray.ang.ui.mobile.main.component.ServerRowUiModel
import com.v2ray.ang.ui.vanadium.CountryBadge
import com.v2ray.ang.ui.vanadium.LocalVanadiumColors
import com.v2ray.ang.ui.vanadium.LocalVanadiumTokens
import com.v2ray.ang.ui.vanadium.VanadiumAmbientBackdrop
import com.v2ray.ang.ui.vanadium.VanadiumBrandMark
import com.v2ray.ang.ui.vanadium.VanadiumCard
import com.v2ray.ang.ui.vanadium.VanadiumHairlineDivider
import com.v2ray.ang.ui.vanadium.VanadiumTypography
import com.v2ray.ang.ui.vanadium.VanadiumUiMode
import com.v2ray.ang.ui.vanadium.vanadiumPressScale
import com.v2ray.ang.vm.MainViewModel

@Composable
fun SimpleMainScreen(
    mainViewModel: MainViewModel,
    onAction: (MainAction) -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val gradientWashEnabled by ThemeManager.gradientWashEnabled.collectAsState()
    val simpleAllowQr by ThemeManager.simpleAllowQr.collectAsState()
    val simpleAllowSubRefresh by ThemeManager.simpleAllowSubRefresh.collectAsState()

    LaunchedEffect(uiState.statusFilter) {
        if (uiState.statusFilter != ServerStatusFilter.ALL) {
            onAction(MainAction.SetStatusFilter(ServerStatusFilter.ALL))
        }
    }

    val currentGroupFlow = remember(uiState.selectedGroupId) {
        mainViewModel.serverGroupState(uiState.selectedGroupId)
    }
    val allGroupFlow = remember { mainViewModel.serverGroupState("") }
    val currentGroupState by currentGroupFlow.collectAsStateWithLifecycle()
    val allGroupState by allGroupFlow.collectAsStateWithLifecycle()

    val availableRows = remember(currentGroupState.rows, allGroupState.rows) {
        if (currentGroupState.rows.isNotEmpty()) currentGroupState.rows else allGroupState.rows
    }
    val selectedRow = remember(availableRows, uiState.selectedGuid) {
        availableRows.firstOrNull { it.guid == uiState.selectedGuid } ?: availableRows.firstOrNull()
    }

    val connectionState = resolveSimpleConnectionState(
        isRunning = uiState.isRunning,
        autoPickState = uiState.autoPickState,
        status = uiState.status,
    )

    var showLocationPicker by remember { mutableStateOf(false) }
    var showSwitchConfirm by remember { mutableStateOf(false) }

    VanadiumAmbientBackdrop(
        modifier = Modifier.fillMaxSize(),
        gradientWashEnabled = gradientWashEnabled,
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        VanadiumBrandMark(size = 32.dp)
                        Text(
                            text = stringResource(R.string.app_name),
                            style = VanadiumTypography.titleLarge,
                            color = colors.fg,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = RoundedCornerShape(tokens.radiusMd),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                        ) {
                            IconButton(
                                onClick = { onNavigate(MainDestination.Settings) },
                                modifier = Modifier.defaultMinSize(
                                    minWidth = tokens.simpleMinTouch,
                                    minHeight = tokens.simpleMinTouch,
                                ),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_settings_24dp),
                                    contentDescription = stringResource(R.string.title_settings),
                                    tint = colors.fg,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                    VanadiumHairlineDivider()
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SimpleStatusCard(state = connectionState)

                val connectInteraction = remember { MutableInteractionSource() }
                val isConnected = uiState.isRunning
                val heroBg = if (isConnected) colors.danger else colors.accent
                val heroFg = if (isConnected) Color.White else colors.accentFg

                Button(
                    onClick = {
                        when {
                            isConnected -> onAction(MainAction.ToggleService)
                            uiState.selectedGuid.isNullOrEmpty() && availableRows.isNotEmpty() -> {
                                onAction(MainAction.AutoSelectFastestAndConnect)
                            }
                            else -> onAction(MainAction.ToggleService)
                        }
                    },
                    enabled = connectionState != SimpleConnectionState.PICKING,
                    shape = RoundedCornerShape(tokens.simpleRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = heroBg,
                        contentColor = heroFg,
                    ),
                    interactionSource = connectInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = tokens.simpleHeroHeight)
                        .vanadiumPressScale(connectInteraction),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lucide_power),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(
                            if (isConnected) {
                                R.string.vanadium_simple_tap_disconnect
                            } else {
                                R.string.vanadium_simple_tap_connect
                            },
                        ),
                        style = VanadiumTypography.titleLarge.copy(fontSize = 20.sp),
                    )
                }

                SimpleCurrentLocationCard(
                    row = selectedRow,
                    hasServers = availableRows.isNotEmpty(),
                    onChangeLocation = { showLocationPicker = true },
                )

                val fixInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(tokens.simpleRadius),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .vanadiumPressScale(fixInteraction)
                        .clip(RoundedCornerShape(tokens.simpleRadius))
                        .clickable(
                            interactionSource = fixInteraction,
                            indication = null,
                            enabled = connectionState != SimpleConnectionState.PICKING,
                            role = Role.Button,
                            onClick = { onAction(MainAction.AutoSelectFastestAndConnect) },
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(tokens.radiusMd),
                            color = colors.accentSubtle,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_lucide_zap),
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(24.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.vanadium_simple_fix_connection),
                                style = VanadiumTypography.titleMedium,
                                color = colors.fg,
                            )
                            Text(
                                text = stringResource(R.string.vanadium_simple_fix_connection_desc),
                                style = VanadiumTypography.bodySmall,
                                color = colors.textSec,
                            )
                        }
                    }
                }

                if (availableRows.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onAction(MainAction.ImportQRcode) },
                            shape = RoundedCornerShape(tokens.radiusLg),
                            border = BorderStroke(1.dp, colors.borderStrong),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = tokens.simpleMinTouch),
                        ) {
                            Text(
                                text = stringResource(R.string.vanadium_simple_scan_qr),
                                style = VanadiumTypography.titleSmall,
                                color = colors.fg,
                            )
                        }
                        OutlinedButton(
                            onClick = { onAction(MainAction.ImportClipboard) },
                            shape = RoundedCornerShape(tokens.radiusLg),
                            border = BorderStroke(1.dp, colors.borderStrong),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = tokens.simpleMinTouch),
                        ) {
                            Text(
                                text = stringResource(R.string.vanadium_simple_paste_link),
                                style = VanadiumTypography.titleSmall,
                                color = colors.fg,
                            )
                        }
                    }
                } else {
                    if (simpleAllowSubRefresh) {
                        OutlinedButton(
                            onClick = { onAction(MainAction.UpdateSubscriptions) },
                            shape = RoundedCornerShape(tokens.radiusLg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = tokens.simpleMinTouch),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_refresh_24dp),
                                contentDescription = null,
                                tint = colors.fg,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.vanadium_simple_refresh_servers),
                                style = VanadiumTypography.titleSmall,
                                color = colors.fg,
                            )
                        }
                    }
                    if (simpleAllowQr) {
                        OutlinedButton(
                            onClick = { onAction(MainAction.ImportQRcode) },
                            shape = RoundedCornerShape(tokens.radiusLg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = tokens.simpleMinTouch),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_scan_24dp),
                                contentDescription = null,
                                tint = colors.fg,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.vanadium_simple_scan_qr),
                                style = VanadiumTypography.titleSmall,
                                color = colors.fg,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                TextButton(
                    onClick = { showSwitchConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.vanadium_simple_switch_standard),
                        style = VanadiumTypography.labelLarge,
                        color = colors.textSec,
                    )
                }
            }
        }
    }

    if (showLocationPicker) {
        SimpleLocationPickerDialog(
            rows = availableRows,
            selectedGuid = uiState.selectedGuid,
            onSelect = { guid ->
                showLocationPicker = false
                onAction(MainAction.SelectServer(guid))
            },
            onDismiss = { showLocationPicker = false },
        )
    }

    if (showSwitchConfirm) {
        AlertDialog(
            onDismissRequest = { showSwitchConfirm = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = stringResource(R.string.vanadium_simple_switch_confirm_title),
                    style = VanadiumTypography.titleLarge,
                    color = colors.fg,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.vanadium_simple_switch_confirm_body),
                    style = VanadiumTypography.bodyLarge,
                    color = colors.textSec,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSwitchConfirm = false
                        ThemeManager.setUiMode(VanadiumUiMode.STANDARD)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.accentFg,
                    ),
                ) {
                    Text(stringResource(R.string.vanadium_welcome_continue))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwitchConfirm = false }) {
                    Text(stringResource(android.R.string.cancel), color = colors.textSec)
                }
            },
        )
    }
}

@Composable
private fun SimpleStatusCard(state: SimpleConnectionState) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val (titleRes, detailRes, tint, iconRes) = when (state) {
        SimpleConnectionState.CONNECTED -> Quad(
            R.string.vanadium_simple_status_on,
            R.string.vanadium_simple_status_on_detail,
            colors.success,
            R.drawable.ic_lucide_shield_check,
        )
        SimpleConnectionState.PICKING -> Quad(
            R.string.vanadium_simple_status_picking,
            R.string.vanadium_simple_status_picking_detail,
            colors.accent,
            R.drawable.ic_lucide_zap,
        )
        SimpleConnectionState.ISSUE -> Quad(
            R.string.vanadium_simple_status_issue,
            R.string.vanadium_simple_status_issue_detail,
            colors.warning,
            R.drawable.ic_lucide_power,
        )
        SimpleConnectionState.DISCONNECTED -> Quad(
            R.string.vanadium_simple_status_off,
            R.string.vanadium_simple_status_off_detail,
            colors.textMuted,
            R.drawable.ic_lucide_power,
        )
    }

    VanadiumCard(
        shape = RoundedCornerShape(tokens.simpleRadius),
        selected = state == SimpleConnectionState.CONNECTED,
        accentGlow = state == SimpleConnectionState.CONNECTED,
        borderColor = if (state == SimpleConnectionState.CONNECTED) colors.success else colors.border,
        contentPadding = PaddingValues(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(tokens.radiusMd),
                color = tint.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(26.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(titleRes),
                    style = VanadiumTypography.headlineSmall,
                    color = colors.fg,
                )
                Text(
                    text = stringResource(detailRes),
                    style = VanadiumTypography.bodyMedium,
                    color = colors.textSec,
                )
            }
        }
        if (state == SimpleConnectionState.PICKING) {
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = colors.accent,
            )
        }
    }
}

@Composable
private fun SimpleCurrentLocationCard(
    row: ServerRowUiModel?,
    hasServers: Boolean,
    onChangeLocation: () -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current

    VanadiumCard(
        shape = RoundedCornerShape(tokens.simpleRadius),
        contentPadding = PaddingValues(18.dp),
    ) {
        Text(
            text = stringResource(R.string.vanadium_simple_location_label),
            style = VanadiumTypography.labelLarge,
            color = colors.textSec,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CountryBadge(
                code = row?.countryCode,
                colorArgb = row?.countryColorArgb ?: 0L,
                large = true,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row?.remarks ?: stringResource(R.string.vanadium_simple_no_location),
                    style = VanadiumTypography.titleMedium.copy(fontSize = 18.sp),
                    color = colors.fg,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (row != null) {
                SimpleQualityPill(delayMillis = row.testDelayMillis)
            }
        }
        if (hasServers) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
                onClick = onChangeLocation,
                shape = RoundedCornerShape(tokens.radiusLg),
                border = BorderStroke(1.dp, colors.borderStrong),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = tokens.simpleMinTouch),
            ) {
                Text(
                    text = stringResource(R.string.vanadium_simple_change_location),
                    style = VanadiumTypography.titleSmall,
                    color = colors.fg,
                )
            }
        }
    }
}

@Composable
private fun SimpleLocationPickerDialog(
    rows: List<ServerRowUiModel>,
    selectedGuid: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = stringResource(R.string.vanadium_simple_pick_location_title),
                style = VanadiumTypography.titleLarge,
                color = colors.fg,
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = rows, key = { it.guid }) { row ->
                    val selected = row.guid == selectedGuid
                    val shape = RoundedCornerShape(tokens.radiusMd)
                    Surface(
                        shape = shape,
                        color = if (selected) colors.accentSubtle else colors.surfaceRaised,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.accent else colors.border,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clip(shape)
                            .clickable { onSelect(row.guid) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CountryBadge(
                                code = row.countryCode,
                                colorArgb = row.countryColorArgb,
                                large = true,
                            )
                            Text(
                                text = row.remarks,
                                style = VanadiumTypography.titleSmall,
                                color = colors.fg,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            SimpleQualityPill(delayMillis = row.testDelayMillis)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel), color = colors.textSec)
            }
        },
    )
}

@Composable
internal fun SimpleQualityPill(delayMillis: Long) {
    val colors = LocalVanadiumColors.current
    val (labelRes, tint) = when (classifySimpleQuality(delayMillis)) {
        SimpleQuality.FAST -> R.string.vanadium_simple_quality_fast to colors.success
        SimpleQuality.GOOD -> R.string.vanadium_simple_quality_good to colors.warning
        SimpleQuality.SLOW -> R.string.vanadium_simple_quality_slow to colors.danger
        SimpleQuality.UNTESTED -> R.string.vanadium_simple_quality_untested to colors.textMuted
    }
    val shape = RoundedCornerShape(999.dp)
    Surface(
        shape = shape,
        color = tint.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.28f)),
    ) {
        Text(
            text = stringResource(labelRes),
            style = VanadiumTypography.labelMedium,
            color = tint,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)
