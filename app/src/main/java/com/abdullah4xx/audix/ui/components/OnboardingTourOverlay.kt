package com.abdullah4xx.audix.ui.components

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.audio.visual.AudioDeviceVisualCategory
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.ui.screens.AppearanceModeSelector
import com.abdullah4xx.audix.ui.screens.VisualStylePreviewGrid
import com.abdullah4xx.audix.ui.theme.AppLanguage
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress
import com.abdullah4xx.audix.ui.theme.ThemeMode
import com.abdullah4xx.audix.ui.theme.m3ExpressivePressScale
import kotlin.math.abs
import kotlinx.coroutines.launch

private const val TOUR_PAGE_COUNT = 4

/**
 * Redesigned flagship first-install onboarding flow.
 *
 * Open editorial layout with bespoke animated hero stages, zero nested box clutter,
 * live interactive theme preview, story-style progress segments, and calm M3 Expressive motion.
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
    val pagerState = rememberPagerState(pageCount = { TOUR_PAGE_COUNT })
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val isDark = LocalLiquidDarkProgress.current >= 0.5f
    val reduceMotion = settings.reduceMotion

    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val bg = MaterialTheme.colorScheme.background

    BackHandler {
        if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else {
            onFinish()
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(bg)
                .testTag("onboarding_tour_root"),
    ) {
        // Soft, sweeping ambient halo drifting subtly with pager scroll
        val scrollProgress =
            ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / (TOUR_PAGE_COUNT - 1).coerceAtLeast(1))
                .coerceIn(0f, 1f)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topX = size.width * (0.28f + scrollProgress * 0.44f)
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors = listOf(primaryContainer.copy(alpha = if (isDark) 0.28f else 0.45f), Color.Transparent),
                        center = Offset(topX, size.height * 0.14f),
                        radius = size.width * 0.85f,
                    ),
                radius = size.width * 0.85f,
                center = Offset(topX, size.height * 0.14f),
            )
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors = listOf(tertiaryContainer.copy(alpha = if (isDark) 0.20f else 0.30f), Color.Transparent),
                        center = Offset(size.width * (1f - scrollProgress * 0.5f), size.height * 0.88f),
                        radius = size.width * 0.72f,
                    ),
                radius = size.width * 0.72f,
                center = Offset(size.width * (1f - scrollProgress * 0.5f), size.height * 0.88f),
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .widthIn(max = 560.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Story-style segmented progress bar + clean borderless Skip
            TourStoryHeader(
                currentPage = pagerState.currentPage,
                pageOffset = pagerState.currentPageOffsetFraction,
                totalPages = TOUR_PAGE_COUNT,
                primary = primary,
                onSkip = {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    onFinish()
                },
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { page ->
                val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = abs(pageOffset).coerceIn(0f, 1f)
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (!reduceMotion) {
                                    alpha = 1f - absOffset * 0.42f
                                    val s = 0.95f + (1f - absOffset) * 0.05f
                                    scaleX = s
                                    scaleY = s
                                    translationX = pageOffset * -28f
                                }
                            }
                            .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    when (page) {
                        0 ->
                            WelcomeStage(
                                isDark = isDark,
                                reduceMotion = reduceMotion,
                                selectedLanguage = settings.appLanguage,
                                onSelectLanguage = onSelectLanguage,
                            )
                        1 ->
                            LibraryPlaybackStage(
                                isDark = isDark,
                                reduceMotion = reduceMotion,
                            )
                        2 ->
                            SmartAudioStage(
                                isDark = isDark,
                                reduceMotion = reduceMotion,
                            )
                        else ->
                            AppearanceSetupStage(
                                selectedStyle = settings.visualStyle,
                                selectedThemeMode = settings.themeMode,
                                isDark = isDark,
                                onSelectStyle = onSelectStyle,
                                onSelectThemeMode = onSelectThemeMode,
                            )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fixed, calm Expressive pill navigation footer
            TourActionFooter(
                currentPage = pagerState.currentPage,
                pageCount = TOUR_PAGE_COUNT,
                reduceMotion = reduceMotion,
                onBack = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                },
                onNext = {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                },
                onFinish = {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    onFinish()
                },
            )
        }
    }
}

@Composable
private fun TourStoryHeader(
    currentPage: Int,
    pageOffset: Float,
    totalPages: Int,
    primary: Color,
    onSkip: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(totalPages) { index ->
                val rawProgress = (currentPage + pageOffset - index + 1f).coerceIn(0f, 1f)
                val targetFill = if (index < currentPage) 1f else if (index == currentPage) rawProgress.coerceAtLeast(0.18f) else 0f
                val fill by animateFloatAsState(
                    targetValue = targetFill,
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 320f),
                    label = "tour_seg_$index",
                )
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fill)
                                .clip(CircleShape)
                                .background(primary),
                    )
                }
            }
        }

        Box(
            modifier =
                Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSkip)
                    .padding(horizontal = 12.dp)
                    .testTag("tour_skip_button"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.tour_skip),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TourActionFooter(
    currentPage: Int,
    pageCount: Int,
    reduceMotion: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
) {
    val isLast = currentPage == pageCount - 1
    val nextInteraction = remember { MutableInteractionSource() }
    val backInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedVisibility(
            visible = currentPage > 0,
            enter = fadeIn(tween(180)) + expandHorizontally(expandFrom = Alignment.Start),
            exit = fadeOut(tween(140)) + shrinkHorizontally(shrinkTowards = Alignment.Start),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(56.dp)
                        .m3ExpressivePressScale(backInteraction, pressedScale = 0.92f)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable(
                            interactionSource = backInteraction,
                            indication = null,
                            onClick = onBack,
                        )
                        .testTag("tour_back_button"),
                contentAlignment = Alignment.Center,
            ) {
                AuxioThemedIcon(
                    icon = AuxioIcon.ArrowBack,
                    contentDescription = stringResource(R.string.tour_back),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .height(56.dp)
                    .m3ExpressivePressScale(nextInteraction, pressedScale = 0.96f)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(
                        interactionSource = nextInteraction,
                        indication = null,
                        onClick = if (isLast) onFinish else onNext,
                    )
                    .testTag(if (isLast) "tour_start_button" else "tour_next_button"),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = isLast,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                    } else {
                        (fadeIn(tween(200)) + scaleIn(initialScale = 0.92f)) togetherWith
                            (fadeOut(tween(120)) + scaleOut(targetScale = 0.92f))
                    }
                },
                label = "tour_cta_label",
            ) { last ->
                Text(
                    text = stringResource(if (last) R.string.tour_start else R.string.tour_next),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun WelcomeStage(
    isDark: Boolean,
    reduceMotion: Boolean,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = AuxioSpace.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        OnboardingWelcomeHero(
            isDark = isDark,
            reduceMotion = reduceMotion,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.tour_welcome_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.tour_welcome_desc),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // Sleek borderless segmented language selector
        val options =
            listOf(
                AppLanguage.ARABIC to stringResource(R.string.set_lang_ar),
                AppLanguage.ENGLISH to stringResource(R.string.set_lang_en),
                AppLanguage.SYSTEM to stringResource(R.string.set_lang_system),
            )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { (lang, label) ->
                TourLanguageSegment(
                    label = label,
                    selected = selectedLanguage == lang,
                    onClick = { onSelectLanguage(lang) },
                    modifier = Modifier.weight(1f).testTag("tour_lang_${lang.name.lowercase()}"),
                )
            }
        }

        // Calm dot-separated inline metadata line (no redundant pill clutter)
        Text(
            text =
                "${stringResource(R.string.tour_pill_offline)}  ·  " +
                    "${stringResource(R.string.tour_pill_private)}  ·  " +
                    stringResource(R.string.tour_pill_widget),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LibraryPlaybackStage(
    isDark: Boolean,
    reduceMotion: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = AuxioSpace.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        OnboardingLibraryHero(
            isDark = isDark,
            reduceMotion = reduceMotion,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.tour_library_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.tour_library_desc),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // Clean borderless 2x2 tonal feature grid (generous spacing, zero outer card box)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TourCleanFeatureCell(
                    icon = AuxioIcon.Equalizer,
                    label = stringResource(R.string.tour_feat_eq),
                    modifier = Modifier.weight(1f),
                )
                TourCleanFeatureCell(
                    icon = AuxioIcon.Tune,
                    label = stringResource(R.string.tour_feat_playback),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TourCleanFeatureCell(
                    icon = AuxioIcon.Timer,
                    label = stringResource(R.string.tour_feat_queue),
                    modifier = Modifier.weight(1f),
                )
                TourCleanFeatureCell(
                    icon = AuxioIcon.MusicNote,
                    label = stringResource(R.string.tour_feat_widget),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SmartAudioStage(
    isDark: Boolean,
    reduceMotion: Boolean,
) {
    val demoCategories =
        remember {
            listOf(
                AudioDeviceVisualCategory.TWS_IN_EAR,
                AudioDeviceVisualCategory.OVER_EAR,
                AudioDeviceVisualCategory.SMART_DISPLAY_CASE,
                AudioDeviceVisualCategory.SPEAKER,
            )
        }
    var categoryIdx by remember { mutableIntStateOf(0) }
    var caseOpen by remember { mutableStateOf(true) }
    val currentCategory = demoCategories[categoryIdx % demoCategories.size]

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = AuxioSpace.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        OnboardingAudioHero(
            category = currentCategory,
            caseOpen = caseOpen,
            isDark = isDark,
            reduceMotion = reduceMotion,
            onTapPreview = {
                caseOpen = !caseOpen
                categoryIdx = (categoryIdx + 1) % demoCategories.size
            },
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Text(
                text = stringResource(R.string.tour_audio_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.tour_audio_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // Open, breathable editorial list — zero cramped nested cards or tiny % boxes
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TourHighlightRow(
                icon = AuxioIcon.Tune,
                title = stringResource(R.string.tour_bt_title),
                subtitle = stringResource(R.string.tour_bt_sample_battery),
            )
            TourHighlightRow(
                icon = AuxioIcon.GraphicEq,
                title = stringResource(R.string.tour_quran_title),
                subtitle = stringResource(R.string.tour_quran_desc),
            )
            TourHighlightRow(
                icon = AuxioIcon.VolumeUp,
                title = stringResource(R.string.tour_boost_title),
                subtitle = stringResource(R.string.tour_boost_note),
            )
        }
    }
}

@Composable
private fun AppearanceSetupStage(
    selectedStyle: AppVisualStyle,
    selectedThemeMode: ThemeMode,
    isDark: Boolean,
    onSelectStyle: (AppVisualStyle) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = AuxioSpace.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        OnboardingLiveThemePreview(
            selectedStyle = selectedStyle,
            isDark = isDark,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.tour_style_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.tour_style_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        AppearanceModeSelector(
            selectedMode = selectedThemeMode,
            onSelect = onSelectThemeMode,
        )
        VisualStylePreviewGrid(
            selectedStyle = selectedStyle,
            onSelect = onSelectStyle,
        )
    }
}

@Composable
private fun TourCleanFeatureCell(
    icon: AuxioIcon,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Box(
            modifier =
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            AuxioThemedIcon(
                icon = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TourHighlightRow(
    icon: AuxioIcon,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            AuxioThemedIcon(
                icon = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(21.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TourLanguageSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "tour_lang_bg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "tour_lang_fg",
    )

    Box(
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .m3ExpressivePressScale(interaction, pressedScale = 0.94f)
                .clip(RoundedCornerShape(22.dp))
                .background(bg)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.RadioButton,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onClick()
                    },
                )
                .semantics { this.selected = selected }
                .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style =
                MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
