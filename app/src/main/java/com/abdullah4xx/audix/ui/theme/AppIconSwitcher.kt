package com.abdullah4xx.audix.ui.theme

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import com.abdullah4xx.audix.R

/**
 * Locks the home-screen launcher icon permanently to the Ink Dark icon regardless of theme switches.
 */
object AppIconSwitcher {
    private const val FIXED_LAUNCHER_ALIAS = "com.abdullah4xx.audix.MainActivityLight"
    private const val INK_DARK_ALIAS = "com.abdullah4xx.audix.MainActivityDark"
    private const val M3_ALIAS = "com.abdullah4xx.audix.MainActivityM3"
    private const val LIQUID_ALIAS = "com.abdullah4xx.audix.MainActivityLiquid"
    private const val LEGACY_BLUR_ALIAS = "com.abdullah4xx.audix.MainActivityBlur"

    private val legacyAliases =
        listOf(
            INK_DARK_ALIAS,
            M3_ALIAS,
            LIQUID_ALIAS,
            LEGACY_BLUR_ALIAS,
        )

    @DrawableRes
    fun themeBrandIconRes(
        visualStyle: AppVisualStyle,
        isDark: Boolean,
    ): Int = R.drawable.auxio_ink_icon_dark

    fun applyAppIcon(
        context: Context,
        visualStyle: AppVisualStyle,
        useDarkIcon: Boolean,
    ) {
        val pm = context.packageManager
        val targetComponent = ComponentName(context, FIXED_LAUNCHER_ALIAS)
        val targetState = pm.getComponentEnabledSetting(targetComponent)
        val isTargetEnabled =
            targetState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
                targetState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT

        // Always keep the fixed Ink Dark alias enabled BEFORE disabling legacy aliases.
        if (!isTargetEnabled) {
            pm.setComponentEnabledSetting(
                targetComponent,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
        }

        for (alias in legacyAliases) {
            val comp = ComponentName(context, alias)
            val state = pm.getComponentEnabledSetting(comp)
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(
                    comp,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }
}
