package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v2ray.ang.R
import com.v2ray.ang.dto.LocateTarget
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.dto.entities.ServersCache
import com.v2ray.ang.extension.isComplexType
import com.v2ray.ang.extension.moveItem
import com.v2ray.ang.extension.nullIfBlank
import com.v2ray.ang.handler.AngConfigManager
import com.v2ray.ang.ui.mobile.compose.ReorderableGridItem
import com.v2ray.ang.ui.mobile.compose.ReorderableListItem
import com.v2ray.ang.ui.mobile.compose.verticalScrollbar
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.ui.mobile.main.ServerStatusFilter
import com.v2ray.ang.ui.vanadium.CountryBadge
import com.v2ray.ang.ui.vanadium.LatencyBadge
import com.v2ray.ang.ui.vanadium.LocalVanadiumColors
import com.v2ray.ang.ui.vanadium.LocalVanadiumTokens
import com.v2ray.ang.ui.vanadium.ProtocolBadge
import com.v2ray.ang.ui.vanadium.ServerViewMode
import com.v2ray.ang.ui.vanadium.VanadiumBrandMark
import com.v2ray.ang.ui.vanadium.VanadiumCard
import com.v2ray.ang.ui.vanadium.VanadiumHairlineDivider
import com.v2ray.ang.ui.vanadium.VanadiumMonoStyle
import com.v2ray.ang.ui.vanadium.VanadiumTypography
import com.v2ray.ang.ui.vanadium.extractCountryBadge
import com.v2ray.ang.ui.vanadium.protocolShortTag
import com.v2ray.ang.vm.MainViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.math.abs

internal data class ServerRowUiModel(
    val guid: String,
    val profile: ProfileItem,
    val remarks: String,
    val statistics: String,
    val typeDescription: String,
    val testDelayMillis: Long,
    val subscriptionBadge: String,
    val countryCode: String? = null,
    val countryColorArgb: Long = 0L,
    val protocolTag: String = "",
)

internal fun filterServerRows(
    rows: List<ServerRowUiModel>,
    filter: ServerStatusFilter,
    selectedGuid: String?,
): List<ServerRowUiModel> = when (filter) {
    ServerStatusFilter.ALL -> rows
    ServerStatusFilter.FAST -> rows.filter { it.testDelayMillis in 1L..250L }
    ServerStatusFilter.ACTIVE -> rows.filter { it.guid == selectedGuid }
    ServerStatusFilter.UNTESTED -> rows.filter { it.testDelayMillis == 0L }
}

internal data class ServerGroupUiState(
    val servers: List<ServersCache> = emptyList(),
    val rows: List<ServerRowUiModel> = emptyList(),
    val isFiltered: Boolean = false,
) {
    fun canReorder(groupId: String, searchQuery: String): Boolean =
        groupId.isNotEmpty() && searchQuery.isEmpty() && !isFiltered

    fun moveServer(fromGuid: String, toGuid: String): ServerGroupUiState? {
        if (isFiltered) return null
        val from = servers.indexOfFirst { it.guid == fromGuid }
        val to = servers.indexOfFirst { it.guid == toGuid }
        if (from == to || from < 0 || to < 0) return null
        return ServerGroupUiState(
            servers = servers.toMutableList().apply { moveItem(from, to) },
            rows = rows.toMutableList().apply { moveItem(from, to) },
        )
    }
}

internal fun buildServerRowUiModel(
    server: ServersCache,
    subscriptionRemarks: String,
): ServerRowUiModel {
    val profile = server.profile
    val country = extractCountryBadge(profile.remarks, profile.server)
    return ServerRowUiModel(
        guid = server.guid,
        profile = profile,
        remarks = profile.remarks,
        statistics = profile.description.nullIfBlank()
            ?: AngConfigManager.generateDescription(profile),
        typeDescription = serverProtocolDescription(profile),
        testDelayMillis = server.testDelayMillis,
        subscriptionBadge = subscriptionRemarks.firstOrNull()?.toString().orEmpty(),
        countryCode = country?.code,
        countryColorArgb = country?.colorArgb ?: 0L,
        protocolTag = protocolShortTag(profile.configType),
    )
}

private fun serverProtocolDescription(profile: ProfileItem): String {
    if (profile.configType.isComplexType()) return profile.configType.name
    val parts = mutableListOf(profile.configType.name)
    profile.network?.let { network ->
        if (network.isNotBlank() && !network.equals("tcp", ignoreCase = true)) {
            parts.add(network)
        }
    }
    profile.security?.let { security ->
        if (security.isNotBlank()) {
            parts.add(
                if (profile.insecure == true && security.equals("tls", ignoreCase = true)) {
                    "$security insecure"
                } else {
                    security
                },
            )
        }
    }
    return parts.joinToString(" · ")
}

@Composable
internal fun GroupPagerPage(
    groupId: String,
    mainViewModel: MainViewModel,
    selectedGuid: String?,
    locateTarget: LocateTarget?,
    doubleColumnDisplay: Boolean,
    searchQuery: String,
    onSelectServer: (String) -> Unit,
    onEditServer: (String, ProfileItem) -> Unit,
    onShareServer: (String, ProfileItem) -> Unit,
    onMoreServer: (String, ProfileItem) -> Unit,
    onRemoveServer: (String, String) -> Unit,
    contentPadding: PaddingValues,
    serverViewMode: ServerViewMode = ServerViewMode.CARDS,
    isConnected: Boolean = false,
    gradientWashEnabled: Boolean = true,
    onImportQr: () -> Unit = {},
    onImportClipboard: () -> Unit = {},
    onClearFilter: () -> Unit = {},
) {
    val groupStateFlow = remember(groupId) {
        mainViewModel.serverGroupState(groupId)
    }
    val groupState by groupStateFlow.collectAsStateWithLifecycle()
    val canReorder = groupState.canReorder(groupId, searchQuery)
    val groupLocateTarget = locateTarget?.takeIf { it.groupId == groupId }
    val actions = remember(
        onSelectServer,
        onEditServer,
        onShareServer,
        onMoreServer,
        onRemoveServer,
    ) {
        ServerRowActions(
            select = onSelectServer,
            edit = onEditServer,
            share = onShareServer,
            more = onMoreServer,
            remove = onRemoveServer,
        )
    }

    if (groupState.rows.isEmpty()) {
        EmptyServerPageState(
            isFiltered = groupState.isFiltered || searchQuery.isNotEmpty(),
            onImportQr = onImportQr,
            onImportClipboard = onImportClipboard,
            onClearFilter = onClearFilter,
            contentPadding = contentPadding,
        )
        return
    }

    ServerListPage(
        rows = groupState.rows,
        selectedGuid = selectedGuid,
        locateTarget = groupLocateTarget,
        canReorder = canReorder,
        doubleColumnDisplay = doubleColumnDisplay,
        serverViewMode = serverViewMode,
        isConnected = isConnected,
        gradientWashEnabled = gradientWashEnabled,
        actions = actions,
        onLocateHandled = { groupLocateTarget?.let { mainViewModel.onAction(MainAction.LocateHandled(it)) } },
        onMoveServer = { from, to ->
            mainViewModel.onAction(MainAction.MoveServer(groupId, from, to))
        },
        contentPadding = contentPadding,
    )
}

private class ServerRowActions(
    val select: (String) -> Unit,
    val edit: (String, ProfileItem) -> Unit,
    val share: (String, ProfileItem) -> Unit,
    val more: (String, ProfileItem) -> Unit,
    val remove: (String, String) -> Unit,
)

@Composable
private fun EmptyServerPageState(
    isFiltered: Boolean,
    onImportQr: () -> Unit,
    onImportClipboard: () -> Unit,
    onClearFilter: () -> Unit,
    contentPadding: PaddingValues,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 24.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        VanadiumCard(
            contentPadding = PaddingValues(22.dp),
            shape = RoundedCornerShape(tokens.radiusXl),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VanadiumBrandMark(size = 44.dp)
                Text(
                    text = stringResource(R.string.vanadium_no_servers_title),
                    style = VanadiumTypography.titleLarge,
                    color = colors.fg,
                    textAlign = TextAlign.Center,
                )
                if (!isFiltered) {
                    Text(
                        text = stringResource(R.string.vanadium_no_servers_body),
                        style = VanadiumTypography.bodyMedium,
                        color = colors.textSec,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onImportQr,
                            shape = RoundedCornerShape(tokens.radiusMd),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = colors.accentFg,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = stringResource(R.string.vanadium_simple_scan_qr),
                                style = VanadiumTypography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = onImportClipboard,
                            shape = RoundedCornerShape(tokens.radiusMd),
                            border = BorderStroke(1.dp, colors.borderStrong),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = stringResource(R.string.vanadium_simple_paste_link),
                                style = VanadiumTypography.labelLarge,
                                color = colors.fg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                } else {
                    TextButton(onClick = onClearFilter) {
                        Text(
                            text = stringResource(R.string.vanadium_filter_all),
                            style = VanadiumTypography.labelLarge,
                            color = colors.accent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServerListPage(
    rows: List<ServerRowUiModel>,
    selectedGuid: String?,
    locateTarget: LocateTarget?,
    canReorder: Boolean,
    doubleColumnDisplay: Boolean,
    serverViewMode: ServerViewMode,
    isConnected: Boolean,
    gradientWashEnabled: Boolean,
    actions: ServerRowActions,
    onLocateHandled: () -> Unit,
    onMoveServer: (String, String) -> Unit,
    contentPadding: PaddingValues,
) {
    fun move(from: Any?, to: Any?) {
        if (from is String && to is String) onMoveServer(from, to)
    }

    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val cardsMode = serverViewMode == ServerViewMode.CARDS
    val listPadding = if (cardsMode) {
        PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 6.dp,
            bottom = contentPadding.calculateBottomPadding() + 8.dp,
        )
    } else {
        contentPadding
    }

    if (doubleColumnDisplay) {
        val reorderableGridState = if (canReorder) {
            rememberReorderableLazyGridState(gridState) { from, to ->
                move(from.key, to.key)
            }
        } else null

        LocateTargetEffect(locateTarget, rows, gridState, onLocateHandled)

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            verticalArrangement = if (cardsMode) Arrangement.spacedBy(10.dp) else Arrangement.Top,
            horizontalArrangement = if (cardsMode) Arrangement.spacedBy(10.dp) else Arrangement.Start,
            modifier = Modifier
                .fillMaxSize()
                .verticalScrollbar(gridState),
            contentPadding = listPadding,
        ) {
            itemsIndexed(items = rows, key = { _, item -> item.guid }) { _, row ->
                val content: @Composable () -> Unit = {
                    ServerItemColumn(
                        row = row,
                        isSelected = row.guid == selectedGuid,
                        doubleColumnDisplay = true,
                        cardsMode = cardsMode,
                        isConnected = isConnected,
                        gradientWashEnabled = gradientWashEnabled,
                        actions = actions,
                    )
                }
                if (canReorder && reorderableGridState != null) {
                    ReorderableItem(
                        reorderableGridState,
                        key = row.guid,
                    ) { isDragging ->
                        ReorderableGridItem(
                            scope = this,
                            isDragging = isDragging,
                        ) { content() }
                    }
                } else {
                    content()
                }
            }
        }
    } else {
        val reorderableState = if (canReorder) {
            rememberReorderableLazyListState(listState) { from, to ->
                move(from.key, to.key)
            }
        } else null

        LocateTargetEffect(locateTarget, rows, listState, onLocateHandled)

        LazyColumn(
            state = listState,
            verticalArrangement = if (cardsMode) Arrangement.spacedBy(10.dp) else Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .verticalScrollbar(listState),
            contentPadding = listPadding,
        ) {
            itemsIndexed(items = rows, key = { _, item -> item.guid }) { _, row ->
                if (canReorder && reorderableState != null) {
                    ReorderableItem(
                        reorderableState,
                        key = row.guid,
                    ) { isDragging ->
                        val itemScope = this
                        Column {
                            ReorderableListItem(
                                scope = itemScope,
                                isDragging = isDragging,
                            ) {
                                ServerItemRow(
                                    row = row,
                                    isSelected = row.guid == selectedGuid,
                                    cardsMode = cardsMode,
                                    isConnected = isConnected,
                                    gradientWashEnabled = gradientWashEnabled,
                                    actions = actions,
                                )
                            }
                            if (!cardsMode) VanadiumHairlineDivider()
                        }
                    }
                } else {
                    ServerItemRow(
                        row = row,
                        isSelected = row.guid == selectedGuid,
                        cardsMode = cardsMode,
                        isConnected = isConnected,
                        gradientWashEnabled = gradientWashEnabled,
                        actions = actions,
                    )
                    if (!cardsMode) VanadiumHairlineDivider()
                }
            }
        }
    }
}

@Composable
private fun LocateTargetEffect(
    target: LocateTarget?,
    rows: List<ServerRowUiModel>,
    state: LazyListState,
    onHandled: () -> Unit,
) {
    if (target == null) return
    LaunchedEffect(target, rows) {
        val index = rows.indexOfFirst { it.guid == target.serverGuid }
        if (index < 0) return@LaunchedEffect
        state.animateScrollToItem(index)
        onHandled()
    }
}

@Composable
private fun LocateTargetEffect(
    target: LocateTarget?,
    rows: List<ServerRowUiModel>,
    state: LazyGridState,
    onHandled: () -> Unit,
) {
    if (target == null) return
    LaunchedEffect(target, rows) {
        val index = rows.indexOfFirst { it.guid == target.serverGuid }
        if (index < 0) return@LaunchedEffect
        state.animateScrollToItem(index)
        onHandled()
    }
}

@Composable
private fun ServerItemRow(
    row: ServerRowUiModel,
    isSelected: Boolean,
    cardsMode: Boolean,
    isConnected: Boolean,
    gradientWashEnabled: Boolean,
    actions: ServerRowActions,
) {
    if (cardsMode) {
        ServerCardItem(
            row = row,
            isSelected = isSelected,
            doubleColumnDisplay = false,
            isConnected = isConnected,
            gradientWashEnabled = gradientWashEnabled,
            actions = actions,
        )
    } else {
        ServerCompactRowItem(
            row = row,
            isSelected = isSelected,
            doubleColumnDisplay = false,
            actions = actions,
        )
    }
}

@Composable
private fun ServerItemColumn(
    row: ServerRowUiModel,
    isSelected: Boolean,
    doubleColumnDisplay: Boolean,
    cardsMode: Boolean,
    isConnected: Boolean,
    gradientWashEnabled: Boolean,
    actions: ServerRowActions,
) {
    if (cardsMode) {
        ServerCardItem(
            row = row,
            isSelected = isSelected,
            doubleColumnDisplay = doubleColumnDisplay,
            isConnected = isConnected,
            gradientWashEnabled = gradientWashEnabled,
            actions = actions,
        )
    } else {
        Column {
            ServerCompactRowItem(
                row = row,
                isSelected = isSelected,
                doubleColumnDisplay = doubleColumnDisplay,
                actions = actions,
            )
            VanadiumHairlineDivider()
        }
    }
}

@Composable
private fun ServerCardItem(
    row: ServerRowUiModel,
    isSelected: Boolean,
    doubleColumnDisplay: Boolean,
    isConnected: Boolean,
    gradientWashEnabled: Boolean,
    actions: ServerRowActions,
) {
    val colors = LocalVanadiumColors.current
    val selectedStateDescription = if (isSelected) stringResource(R.string.acc_selected_server) else null

    VanadiumCard(
        selected = isSelected,
        accentGlow = isSelected && isConnected && gradientWashEnabled,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = { actions.select(row.guid) },
        modifier = Modifier.semantics {
            if (selectedStateDescription != null) {
                stateDescription = selectedStateDescription
            }
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CountryBadge(
                code = row.countryCode,
                colorArgb = row.countryColorArgb,
            )
            Text(
                text = row.remarks,
                modifier = Modifier.weight(1f),
                style = VanadiumTypography.titleMedium.copy(lineBreak = LineBreak.Paragraph),
                color = colors.fg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (doubleColumnDisplay) {
                IconButton(
                    onClick = { actions.more(row.guid, row.profile) },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_more_vert_24dp),
                        contentDescription = stringResource(R.string.acc_more),
                        tint = colors.textSec,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                IconButton(
                    onClick = { actions.share(row.guid, row.profile) },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_share_24dp),
                        contentDescription = stringResource(R.string.title_configuration_share),
                        tint = colors.textSec,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(
                    onClick = { actions.edit(row.guid, row.profile) },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_edit_24dp),
                        contentDescription = stringResource(R.string.acc_edit),
                        tint = colors.textSec,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(
                    onClick = { actions.remove(row.guid, row.remarks) },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_delete_24dp),
                        contentDescription = stringResource(R.string.acc_delete),
                        tint = colors.textSec,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (row.subscriptionBadge.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colors.accentSubtle,
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.25f)),
                ) {
                    Text(
                        text = row.subscriptionBadge.uppercase(),
                        style = VanadiumMonoStyle.copy(fontSize = 10.sp),
                        color = colors.accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            if (row.protocolTag.isNotBlank()) {
                ProtocolBadge(tag = row.protocolTag)
            }
            Text(
                text = row.statistics,
                modifier = Modifier.weight(1f),
                style = VanadiumMonoStyle,
                color = colors.textSec,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            LatencyBadge(
                delayMillis = row.testDelayMillis,
                compact = true,
            )
        }
    }
}

@Composable
private fun ServerCompactRowItem(
    row: ServerRowUiModel,
    isSelected: Boolean,
    doubleColumnDisplay: Boolean,
    actions: ServerRowActions,
) {
    val colors = LocalVanadiumColors.current
    val selectedStateDescription = if (isSelected) {
        stringResource(R.string.acc_selected_server)
    } else {
        null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(if (isSelected) colors.accentSubtle.copy(alpha = 0.5f) else colors.surface)
            .semantics {
                if (selectedStateDescription != null) {
                    stateDescription = selectedStateDescription
                }
            }
            .clickable { actions.select(row.guid) },
    ) {
        Box(
            Modifier
                .width(6.dp)
                .fillMaxHeight(),
        ) {
            if (isSelected) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
                        .background(colors.accent),
                )
            }
        }

        Column(
            Modifier
                .weight(1f)
                .padding(start = 10.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CountryBadge(code = row.countryCode, colorArgb = row.countryColorArgb)
                Text(
                    text = row.remarks,
                    modifier = Modifier.weight(1f),
                    style = VanadiumTypography.bodyLarge.copy(lineBreak = LineBreak.Paragraph),
                    color = colors.fg,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (doubleColumnDisplay) {
                    IconButton(onClick = { actions.more(row.guid, row.profile) }, Modifier.size(34.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_more_vert_24dp),
                            stringResource(R.string.acc_more),
                            tint = colors.textSec,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    IconButton(onClick = { actions.share(row.guid, row.profile) }, Modifier.size(34.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_share_24dp),
                            stringResource(R.string.title_configuration_share),
                            tint = colors.textSec,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = { actions.edit(row.guid, row.profile) }, Modifier.size(34.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_edit_24dp),
                            stringResource(R.string.acc_edit),
                            tint = colors.textSec,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = { actions.remove(row.guid, row.remarks) }, Modifier.size(34.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_delete_24dp),
                            stringResource(R.string.acc_delete),
                            tint = colors.textSec,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (row.subscriptionBadge.isNotBlank()) {
                    Text(
                        text = row.subscriptionBadge.uppercase(),
                        style = VanadiumMonoStyle.copy(fontSize = 10.sp),
                        color = colors.accent,
                    )
                }
                if (row.protocolTag.isNotBlank()) {
                    ProtocolBadge(tag = row.protocolTag)
                }
                Text(
                    text = row.statistics,
                    modifier = Modifier.weight(1f),
                    style = VanadiumMonoStyle,
                    color = colors.textSec,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                LatencyBadge(delayMillis = row.testDelayMillis, compact = true)
            }
        }
    }
}

internal suspend fun PagerState.navigateToPageOptimized(
    targetPage: Int,
    animateAdjacentPage: Boolean = true,
) {
    if (pageCount <= 0) return
    val target = targetPage.coerceIn(0, pageCount - 1)
    val current = settledPage.coerceIn(0, pageCount - 1)
    if (target == current) return

    if (abs(target - current) == 1 && animateAdjacentPage) {
        animateScrollToPage(target)
    } else {
        scrollToPage(target)
    }
}
