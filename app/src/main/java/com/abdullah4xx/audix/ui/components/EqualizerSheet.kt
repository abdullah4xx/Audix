package com.abdullah4xx.audix.ui.components

import android.content.Intent
import android.media.audiofx.AudioEffect
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.EqPreset
import com.abdullah4xx.audix.ui.ActiveSheet
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.theme.AdaptiveButton
import com.abdullah4xx.audix.ui.theme.AdaptiveDivider
import com.abdullah4xx.audix.ui.theme.AdaptiveFilterChip
import com.abdullah4xx.audix.ui.theme.AdaptiveSlider
import com.abdullah4xx.audix.ui.theme.AdaptiveToggle
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import dev.ggoggam.inklet.material3.InkletVariant
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EqualizerModalSheet(
    settings: AuxioSettings,
    viewModel: AuxioViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val eqUnavailableMsg = stringResource(R.string.msg_equalizer_unavailable)
    val bands =
        remember(settings.eqBandLevelsMb) {
            List(5) { idx -> settings.eqBandLevelsMb.getOrElse(idx) { 0 }.coerceIn(-1200, 1200) }
        }

    InkDialogShell(
        title = stringResource(R.string.lbl_equalizer),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.lbl_eq_enabled),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AdaptiveToggle(
                    checked = settings.eqEnabled,
                    onCheckedChange = { viewModel.setEqEnabled(it) },
                    modifier = Modifier.testTag("eq_enabled_switch"),
                    seed = 4201,
                )
            }

            Text(
                text = stringResource(R.string.lbl_eq_presets),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                verticalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
            ) {
                EqPreset.entries.forEachIndexed { idx, preset ->
                    AdaptiveFilterChip(
                        selected = settings.eqPreset == preset,
                        onClick = { viewModel.selectEqPreset(preset) },
                        label = { Text(stringResource(eqPresetLabelRes(preset)), maxLines = 1) },
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.testTag("eq_preset_${preset.key}"),
                        seed = 4210 + idx,
                    )
                }
            }

            AdaptiveDivider(seed = 4220)

            bands.forEachIndexed { idx, levelMb ->
                val freqLabel = EqPreset.BAND_FREQUENCIES_LABELS[idx]
                val dbValue = levelMb / 100f
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = freqLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = String.format(Locale.getDefault(), "%+.1f dB", dbValue),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color =
                                if (settings.eqEnabled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AdaptiveSlider(
                        value = levelMb.toFloat(),
                        onValueChange = { raw ->
                            viewModel.setEqBandLevel(idx, raw.roundToInt())
                        },
                        valueRange = -1200f..1200f,
                        modifier = Modifier.fillMaxWidth().testTag("eq_band_$idx"),
                        seed = 4230 + idx,
                    )
                }
            }

            AdaptiveDivider(seed = 4240)

            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.lbl_replay_gain_auto),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.lbl_replay_gain_auto_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AdaptiveToggle(
                    checked = settings.replayGainEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.updateSettings { it.copy(replayGainEnabled = enabled) }
                    },
                    modifier = Modifier.testTag("eq_replay_gain_switch"),
                    seed = 4241,
                )
            }

            AuxioButtonInkScope {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                ) {
                    AdaptiveButton(
                        onClick = { viewModel.resetEqualizer() },
                        variant = InkletVariant.Outline,
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.weight(1f).testTag("eq_reset_button"),
                        seed = 4250,
                    ) {
                        Text(stringResource(R.string.lbl_eq_reset), maxLines = 1)
                    }
                    AdaptiveButton(
                        onClick = { viewModel.openSheet(ActiveSheet.PreAmp) },
                        variant = InkletVariant.Outline,
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.weight(1f).testTag("eq_preamp_button"),
                        seed = 4251,
                    ) {
                        Text(stringResource(R.string.set_replay_gain), maxLines = 1)
                    }
                }
                AdaptiveButton(
                    onClick = {
                        val intent =
                            Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
                                putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
                                putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
                            }
                        runCatching { context.startActivity(intent) }.onFailure {
                            Toast.makeText(context, eqUnavailableMsg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    variant = InkletVariant.Outline,
                    cornerRadius = AuxioRadius.md,
                    modifier = Modifier.fillMaxWidth().testTag("eq_system_panel_button"),
                    seed = 4252,
                ) {
                    Text(stringResource(R.string.lbl_eq_system_panel))
                }
            }

            DialogButtons(
                cancelLabel = stringResource(R.string.lbl_cancel),
                onCancel = onDismiss,
            )
        }
    }
}

internal fun eqPresetLabelRes(preset: EqPreset): Int =
    when (preset) {
        EqPreset.FLAT -> R.string.eq_preset_flat
        EqPreset.BASS_BOOST -> R.string.eq_preset_bass
        EqPreset.VOCAL_CLARITY -> R.string.eq_preset_vocal
        EqPreset.ACOUSTIC -> R.string.eq_preset_acoustic
        EqPreset.NIGHT -> R.string.eq_preset_night
        EqPreset.CUSTOM -> R.string.eq_preset_custom
    }
