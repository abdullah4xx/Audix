package com.abdullah4xx.audix.ui.components

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.ui.theme.AppLanguage
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress
import com.abdullah4xx.audix.ui.theme.ThemeMode
import com.abdullah4xx.audix.ui.theme.m3ExpressivePressScale

private const val STEP_COUNT = 2

/**
 * Whisper-minimal 2-step onboarding:
 * 1. Language (single-word clean choices, zero clutter)
 * 2. Look & Mode (live specimen + 3 compact mode buttons + 3 single-line styles)
 */
@Composable
fun OnboardingTourOverlay(
    settings: AuxioSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectStyle: (AppVisualStyle) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableIntStateOf(0) }
    val view = LocalView.current
    val isDark = LocalLiquidDarkProgress.current >= 0.5f
    val reduceMotion = settings.reduceMotion

    val bg = if (isDark) Color(0xFF0A0B0E) else Color(0xFFF8F9FB)
    val ink = if (isDark) Color(0xFFF4F6FA) else Color(0xFF14161B)
    val inkMuted = if (isDark) Color(0xFF8F97A6) else Color(0xFF6B7280)
    val surface = if (isDark) Color(0xFF13151B) else Color(0xFFFFFFFF)
    val line = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f)
    val accent = MaterialTheme.colorScheme.primary

    BackHandler {
        if (step > 0) step -= 1 else onFinish()
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(bg)
                .testTag("onboarding_tour_root"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .widthIn(max = 460.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Minimal top dots + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(STEP_COUNT) { idx ->
                        Box(
                            modifier =
                                Modifier
                                    .height(5.dp)
                                    .size(width = if (step == idx) 22.dp else 6.dp, height = 5.dp)
                                    .clip(CircleShape)
                                    .background(if (step == idx) accent else line),
                        )
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onFinish()
                            }
                            .padding(horizontal = 8.dp)
                            .testTag("tour_skip_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.tour_skip),
                        style = MaterialTheme.typography.labelLarge,
                        color = inkMuted,
                    )
                }
            }

            // Quiet centered body
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (reduceMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                    else fadeIn(tween(240, easing = FastOutSlowInEasing)) togetherWith fadeOut(tween(160))
                },
                label = "minimal_onb_step",
                modifier = Modifier.fillMaxWidth(),
            ) { current ->
                if (current == 0) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(28.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OnboardingAcousticEmblem(
                                isDark = isDark,
                                reduceMotion = reduceMotion,
                                accent = accent,
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                style =
                                    MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 36.sp,
                                        letterSpacing = 0.5.sp,
                                    ),
                                color = ink,
                            )
                        }

                        val languages =
                            listOf(
                                AppLanguage.ARABIC to stringResource(R.string.set_lang_ar),
                                AppLanguage.ENGLISH to stringResource(R.string.set_lang_en),
                                AppLanguage.SYSTEM to stringResource(R.string.set_lang_system),
                            )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            languages.forEach { (lang, label) ->
                                MinimalChoiceRow(
                                    label = label,
                                    selected = settings.appLanguage == lang,
                                    isDark = isDark,
                                    ink = ink,
                                    surface = surface,
                                    line = line,
                                    accent = accent,
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        onSelectLanguage(lang)
                                    },
                                    modifier = Modifier.testTag("tour_lang_${lang.name.lowercase()}"),
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        OnboardingStyleSpecimen(
                            selectedStyle = settings.visualStyle,
                            isDark = isDark,
                            accent = accent,
                        )

                        // Dark / Light / System
                        val modes =
                            listOf(
                                ThemeMode.DARK to stringResource(R.string.set_theme_dark),
                                ThemeMode.LIGHT to stringResource(R.string.set_theme_light),
                                ThemeMode.SYSTEM to stringResource(R.string.set_theme_auto),
                            )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            modes.forEach { (mode, label) ->
                                val active = settings.themeMode == mode
                                Box(
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (active) accent.copy(alpha = if (isDark) 0.16f else 0.10f) else surface)
                                            .border(
                                                width = if (active) 1.2.dp else 0.8.dp,
                                                color = if (active) accent else line,
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                            .clickable(role = Role.RadioButton) {
                                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                onSelectThemeMode(mode)
                                            }
                                            .semantics { selected = active }
                                            .testTag("tour_theme_${mode.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style =
                                            MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                            ),
                                        color = if (active) accent else inkMuted,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        // Material 3 / Liquid Glass / Inklet
                        val styles =
                            listOf(
                                AppVisualStyle.MATERIAL3 to stringResource(R.string.set_style_m3),
                                AppVisualStyle.LIQUID_GLASS to stringResource(R.string.set_style_liquid),
                                AppVisualStyle.INKLET to stringResource(R.string.set_style_inklet),
                            )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            styles.forEach { (style, label) ->
                                MinimalChoiceRow(
                                    label = label,
                                    selected = settings.visualStyle == style,
                                    isDark = isDark,
                                    ink = ink,
                                    surface = surface,
                                    line = line,
                                    accent = accent,
                                    leading = {
                                        ThemeOrbAvatar(
                                            orbStyle = style,
                                            isDark = isDark,
                                            isCurrent = settings.visualStyle == style,
                                            sizeDp = 30.dp,
                                        )
                                    },
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        onSelectStyle(style)
                                    },
                                    modifier = Modifier.testTag("tour_style_${style.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom navigation
            val isLast = step == STEP_COUNT - 1
            val nextInteraction = remember { MutableInteractionSource() }
            val backInteraction = remember { MutableInteractionSource() }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedVisibility(visible = step > 0) {
                    Box(
                        modifier =
                            Modifier
                                .size(54.dp)
                                .m3ExpressivePressScale(backInteraction, pressedScale = 0.94f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(surface)
                                .border(0.9.dp, line, RoundedCornerShape(16.dp))
                                .clickable(
                                    interactionSource = backInteraction,
                                    indication = null,
                                    onClick = {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        step -= 1
                                    },
                                )
                                .testTag("tour_back_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.ArrowBack,
                            contentDescription = stringResource(R.string.tour_back),
                            tint = ink,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(54.dp)
                            .m3ExpressivePressScale(nextInteraction, pressedScale = 0.97f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(accent)
                            .clickable(
                                interactionSource = nextInteraction,
                                indication = null,
                                onClick = {
                                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                    if (isLast) onFinish() else step += 1
                                },
                            )
                            .testTag(if (isLast) "tour_start_button" else "tour_next_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(if (isLast) R.string.onb_enter else R.string.onb_continue),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isDark) Color(0xFF0A0B0E) else Color.White,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalChoiceRow(
    label: String,
    selected: Boolean,
    isDark: Boolean,
    ink: Color,
    surface: Color,
    line: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    val borderCol by animateColorAsState(if (selected) accent else line, tween(200), label = "mc_border")
    val bgCol by animateColorAsState(
        if (selected) accent.copy(alpha = if (isDark) 0.14f else 0.08f) else surface,
        tween(200),
        label = "mc_bg",
    )
    val interaction = remember { MutableInteractionSource() }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .m3ExpressivePressScale(interaction, pressedScale = 0.97f)
                .clip(RoundedCornerShape(16.dp))
                .background(bgCol)
                .border(if (selected) 1.3.dp else 0.9.dp, borderCol, RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
                .semantics { this.selected = selected }
                .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leading != null) leading()
        Text(
            text = label,
            style =
                MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier =
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (selected) accent else Color.Transparent)
                    .border(1.3.dp, if (selected) accent else line, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                AuxioThemedIcon(
                    icon = AuxioIcon.Check,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFF0A0B0E) else Color.White,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
    }
}
