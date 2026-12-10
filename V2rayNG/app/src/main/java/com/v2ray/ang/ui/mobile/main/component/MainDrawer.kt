package com.v2ray.ang.ui.mobile.main.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.v2ray.ang.BuildConfig
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.ThemeManager
import com.v2ray.ang.ui.mobile.compose.resolveDarkTheme
import com.v2ray.ang.ui.vanadium.LocalVanadiumColors
import com.v2ray.ang.ui.vanadium.LocalVanadiumTokens
import com.v2ray.ang.ui.vanadium.VanadiumBrandMark
import com.v2ray.ang.ui.vanadium.VanadiumHairlineDivider
import com.v2ray.ang.ui.vanadium.VanadiumTypography
import com.v2ray.ang.ui.vanadium.VanadiumUiMode
import kotlinx.coroutines.launch

enum class MainDestination(@param:DrawableRes val iconRes: Int, @param:StringRes val labelRes: Int) {
    Subscriptions(R.drawable.ic_subscriptions_24dp, R.string.title_sub_setting),
    PerAppProxy(R.drawable.ic_per_apps_24dp, R.string.per_app_proxy_settings),
    Routing(R.drawable.ic_routing_24dp, R.string.routing_settings_title),
    UserAssets(R.drawable.ic_file_24dp, R.string.title_user_asset_setting),
    Settings(R.drawable.ic_settings_24dp, R.string.title_settings),
    Promotion(R.drawable.ic_promotion_24dp, R.string.title_pref_promotion),
    Logcat(R.drawable.ic_logcat_24dp, R.string.title_logcat),
    CheckUpdate(R.drawable.ic_check_update_24dp, R.string.update_check_for_update),
    BackupRestore(R.drawable.ic_restore_24dp, R.string.title_configuration_backup_restore),
    About(R.drawable.ic_about_24dp, R.string.title_about)
}

internal val primaryDrawerItems = listOf(
    MainDestination.Subscriptions,
    MainDestination.PerAppProxy,
    MainDestination.Routing,
    MainDestination.UserAssets,
    MainDestination.Settings
)

internal val drawerItems = primaryDrawerItems + listOf(
    MainDestination.Promotion,
    MainDestination.Logcat,
    MainDestination.CheckUpdate,
    MainDestination.BackupRestore,
    MainDestination.About
)

@Composable
fun MainDrawerContent(drawerState: DrawerState, onNavigate: (MainDestination) -> Unit) {
    val drawerScrollState = rememberScrollState()
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val uiMode by ThemeManager.uiMode.collectAsState()
    val isDark = resolveDarkTheme()
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    ModalDrawerSheet(
        drawerState = drawerState,
        modifier = Modifier.fillMaxWidth(0.78f),
        drawerContainerColor = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(drawerScrollState)
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceRaised)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VanadiumBrandMark(size = 36.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = VanadiumTypography.headlineSmall,
                            color = colors.fg,
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = com.v2ray.ang.ui.vanadium.VanadiumMonoStyle,
                            color = colors.textMuted,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(tokens.radiusSm),
                        color = colors.surfaceMuted,
                        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .clip(RoundedCornerShape(tokens.radiusSm))
                            .clickable {
                                val nextMode = if (isDark) "1" else "2"
                                ThemeManager.setThemeMode(nextMode)
                            }
                            .padding(0.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_lucide_sun_moon),
                            contentDescription = stringResource(R.string.title_pref_ui_mode_night),
                            tint = colors.fg,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(18.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(tokens.radiusMd))
                        .background(colors.accentSubtle)
                        .border(1.dp, colors.accent.copy(alpha = 0.25f), RoundedCornerShape(tokens.radiusMd))
                        .clickable {
                            scope.launch { drawerState.close() }
                            ThemeManager.setUiMode(
                                if (uiMode == VanadiumUiMode.SIMPLE) VanadiumUiMode.STANDARD else VanadiumUiMode.SIMPLE
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lucide_shield_check),
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(
                            if (uiMode == VanadiumUiMode.SIMPLE) {
                                R.string.vanadium_ui_mode_standard
                            } else {
                                R.string.vanadium_ui_mode_simple
                            },
                        ),
                        style = VanadiumTypography.labelLarge,
                        color = colors.fg,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            VanadiumHairlineDivider()
            Spacer(modifier = Modifier.height(6.dp))

            val navItemColors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Color.Transparent,
                unselectedTextColor = colors.fg,
                unselectedIconColor = colors.textSec,
                selectedContainerColor = colors.accentSubtle,
                selectedTextColor = colors.fg,
                selectedIconColor = colors.accent,
            )

            drawerItems.forEachIndexed { index, item ->
                if (index == primaryDrawerItems.size) {
                    VanadiumHairlineDivider(modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp))
                }
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = stringResource(item.labelRes),
                            style = VanadiumTypography.bodyMedium,
                        )
                    },
                    selected = false,
                    onClick = { onNavigate(item) },
                    icon = {
                        Icon(
                            painter = painterResource(item.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    shape = RoundedCornerShape(tokens.radiusMd),
                    colors = navItemColors,
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                )
            }
        }
    }
}
