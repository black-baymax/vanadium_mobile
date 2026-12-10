package com.v2ray.ang.ui.tv.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.v2ray.ang.ui.tv.compose.TvDialogButton
import com.v2ray.ang.ui.tv.compose.TvIconButton
import com.v2ray.ang.ui.tv.compose.dpadClickable
import com.v2ray.ang.ui.tv.compose.dpadFocusOutline
import com.v2ray.ang.ui.vanadium.CountryBadge
import com.v2ray.ang.ui.vanadium.LocalVanadiumColors
import com.v2ray.ang.ui.vanadium.LocalVanadiumTokens
import com.v2ray.ang.ui.vanadium.VanadiumAmbientBackdrop
import com.v2ray.ang.ui.vanadium.VanadiumBrandMark
import com.v2ray.ang.ui.vanadium.VanadiumCard
import com.v2ray.ang.ui.vanadium.VanadiumHairlineDivider
import com.v2ray.ang.ui.vanadium.VanadiumTypography
import com.v2ray.ang.ui.vanadium.VanadiumUiMode
import com.v2ray.ang.ui.vanadium.simple.SimpleConnectionState
import com.v2ray.ang.ui.vanadium.simple.SimpleQualityPill
import com.v2ray.ang.ui.vanadium.simple.resolveSimpleConnectionState
import com.v2ray.ang.vm.MainViewModel

@Composable
internal fun TvSimpleMainScreen(
    mainViewModel: MainViewModel,
    onAction: (MainAction) -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val gradientWashEnabled by ThemeManager.gradientWashEnabled.collectAsState()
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

    val heroFocus = remember { FocusRequester() }
    val fixFocus = remember { FocusRequester() }
    val locationFocus = remember { FocusRequester() }
    val refreshFocus = remember { FocusRequester() }
    val settingsFocus = remember { FocusRequester() }
    val standardFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try {
            heroFocus.requestFocus()
        } catch (_: IllegalStateException) {
        }
    }

    VanadiumAmbientBackdrop(
        modifier = Modifier.fillMaxSize(),
        gradientWashEnabled = gradientWashEnabled,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 48.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                VanadiumBrandMark(size = 38.dp)
                AppBrandTitle(
                    style = VanadiumTypography.headlineSmall.copy(color = colors.fg),
                    modifier = Modifier.weight(1f),
                )
                TvIconButton(
                    icon = painterResource(R.drawable.ic_settings_24dp),
                    label = stringResource(R.string.title_settings),
                    onClick = { onNavigate(MainDestination.Settings) },
                    focusRequester = settingsFocus,
                )
                OutlinedButton(
                    onClick = { showSwitchConfirm = true },
                    shape = RoundedCornerShape(tokens.radiusMd),
                    border = BorderStroke(1.dp, colors.borderStrong),
                    modifier = Modifier.dpadFocusOutline(
                        focusRequester = standardFocus,
                        cornerRadius = tokens.radiusMd,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.vanadium_simple_switch_standard),
                        style = VanadiumTypography.labelLarge,
                        color = colors.fg,
                    )
                }
            }

            VanadiumHairlineDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    TvSimpleStatusCard(state = connectionState)

                    VanadiumCard(
                        shape = RoundedCornerShape(tokens.simpleRadius),
                        contentPadding = PaddingValues(22.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            CountryBadge(
                                code = selectedRow?.countryCode,
                                colorArgb = selectedRow?.countryColorArgb ?: 0L,
                                large = true,
                            )
                            Text(
                                text = selectedRow?.remarks
                                    ?: stringResource(R.string.vanadium_simple_no_location),
                                style = VanadiumTypography.titleLarge,
                                color = colors.fg,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (selectedRow != null) {
                                SimpleQualityPill(delayMillis = selectedRow.testDelayMillis)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 84.dp)
                            .dpadFocusOutline(
                                focusRequester = heroFocus,
                                cornerRadius = tokens.simpleRadius,
                                focusContainerColor = heroBg,
                            ),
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

                    Surface(
                        shape = RoundedCornerShape(tokens.radiusLg),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 66.dp)
                            .dpadFocusOutline(
                                focusRequester = fixFocus,
                                cornerRadius = tokens.radiusLg,
                            )
                            .dpadClickable {
                                if (connectionState != SimpleConnectionState.PICKING) {
                                    onAction(MainAction.AutoSelectFastestAndConnect)
                                }
                            },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_lucide_zap),
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(24.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.vanadium_simple_fix_connection),
                                    style = VanadiumTypography.titleMedium,
                                    color = colors.fg,
                                )
                                Text(
                                    text = stringResource(R.string.vanadium_simple_fix_connection_desc),
                                    style = VanadiumTypography.bodySmall,
                                    color = colors.textSec,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    if (availableRows.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showLocationPicker = true },
                            shape = RoundedCornerShape(tokens.radiusLg),
                            border = BorderStroke(1.dp, colors.borderStrong),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .dpadFocusOutline(
                                    focusRequester = locationFocus,
                                    cornerRadius = tokens.radiusLg,
                                ),
                        ) {
                            Text(
                                text = stringResource(R.string.vanadium_simple_change_location),
                                style = VanadiumTypography.titleMedium,
                                color = colors.fg,
                            )
                        }
                    }

                    if (simpleAllowSubRefresh && availableRows.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onAction(MainAction.UpdateSubscriptions) },
                            shape = RoundedCornerShape(tokens.radiusLg),
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .dpadFocusOutline(
                                    focusRequester = refreshFocus,
                                    cornerRadius = tokens.radiusLg,
                                ),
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
                }
            }
        }
    }

    if (showLocationPicker) {
        TvSimpleLocationDialog(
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
                TvDialogButton(
                    text = stringResource(R.string.vanadium_welcome_continue),
                    onClick = {
                        showSwitchConfirm = false
                        ThemeManager.setUiMode(VanadiumUiMode.STANDARD)
                    },
                )
            },
            dismissButton = {
                TvDialogButton(
                    text = stringResource(android.R.string.cancel),
                    onClick = { showSwitchConfirm = false },
                )
            },
        )
    }
}

@Composable
private fun TvSimpleStatusCard(state: SimpleConnectionState) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val (titleRes, detailRes, tint, iconRes) = when (state) {
        SimpleConnectionState.CONNECTED -> TripleOrQuad(
            R.string.vanadium_simple_status_on,
            R.string.vanadium_simple_status_on_detail,
            colors.success,
            R.drawable.ic_lucide_shield_check,
        )
        SimpleConnectionState.PICKING -> TripleOrQuad(
            R.string.vanadium_simple_status_picking,
            R.string.vanadium_simple_status_picking_detail,
            colors.accent,
            R.drawable.ic_lucide_zap,
        )
        SimpleConnectionState.ISSUE -> TripleOrQuad(
            R.string.vanadium_simple_status_issue,
            R.string.vanadium_simple_status_issue_detail,
            colors.warning,
            R.drawable.ic_lucide_power,
        )
        SimpleConnectionState.DISCONNECTED -> TripleOrQuad(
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
        contentPadding = PaddingValues(22.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = if (colors.isDark) 0.22f else 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(26.dp),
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
                    style = VanadiumTypography.bodyLarge,
                    color = colors.textSec,
                )
            }
        }
        if (state == SimpleConnectionState.PICKING) {
            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = colors.accent,
            )
        }
    }
}

@Composable
private fun TvSimpleLocationDialog(
    rows: List<ServerRowUiModel>,
    selectedGuid: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(rows) {
        if (rows.isNotEmpty()) {
            try {
                firstFocus.requestFocus()
            } catch (_: IllegalStateException) {
            }
        }
    }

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
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = rows, key = { it.guid }) { row ->
                    val selected = row.guid == selectedGuid
                    val isFirst = rows.firstOrNull()?.guid == row.guid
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
                            .heightIn(min = 60.dp)
                            .dpadFocusOutline(
                                focusRequester = if (isFirst) firstFocus else null,
                                cornerRadius = tokens.radiusMd,
                            )
                            .dpadClickable { onSelect(row.guid) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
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
            TvDialogButton(
                text = stringResource(android.R.string.cancel),
                onClick = onDismiss,
            )
        },
    )
}

private data class TripleOrQuad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)
