package com.abdullah4xx.audix.ui.screens

import android.content.Intent
import android.media.audiofx.AudioEffect
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AudixBackupStore
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.ActiveSheet
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.components.AuxioTopBar
import com.abdullah4xx.audix.ui.components.eqPresetLabelRes
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import kotlinx.coroutines.launch
import com.abdullah4xx.audix.ui.theme.BlurFloatingTopBarScaffold
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import java.util.Locale

@Composable
internal fun AudioSettingsPage(
    settings: AuxioSettings,
    playbackSpeed: Float,
    sleepTimerRemainingSec: Long,
    viewModel: AuxioViewModel,
    onBack: () -> Unit,
) {
    val volumeState by viewModel.volumeState.collectAsStateWithLifecycle()
    val timerText =
        when {
            sleepTimerRemainingSec > 0L -> formatDuration(sleepTimerRemainingSec * 1000L)
            sleepTimerRemainingSec < 0L -> stringResource(R.string.lbl_sleep_end_of_track_active)
            else -> stringResource(R.string.lbl_timer_off)
        }

    BlurFloatingTopBarScaffold(
        topBar = { haze ->
            AuxioTopBar(title = stringResource(R.string.set_audio), showBack = true, blurHazeStateOverride = haze, onBack = onBack)
        },
    ) { topPad ->
        val visualStyle = LocalAppVisualStyle.current
        val blurBottomPad =
            if (visualStyle == AppVisualStyle.LIQUID_GLASS) 128.dp
            else AuxioSpace.md
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = AuxioSpace.lg, end = AuxioSpace.lg, top = AuxioSpace.md + topPad, bottom = blurBottomPad),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "sec_volume_eq") {
                SettingSectionHeader(title = stringResource(R.string.set_sec_volume_eq))
            }
            item(key = "audio_devices_entry") {
                SettingActionRow(
                    title = stringResource(R.string.audio_dev_settings_entry),
                    subtitle = stringResource(R.string.audio_dev_settings_entry_desc),
                    onClick = { viewModel.openSheet(ActiveSheet.AudioDevices) },
                    testTag = "setting_audio_devices",
                    seed = 2014,
                )
            }
            item(key = "open_volume_bar") {
                SettingActionRow(
                    title = stringResource(R.string.lbl_open_volume_bar),
                    subtitle = stringResource(R.string.fmt_volume_bar_desc, volumeState.effectivePercent),
                    onClick = { viewModel.showVolumeHud() },
                    testTag = "setting_open_volume_bar",
                    seed = 2015,
                )
            }
            item(key = "volume_boost_toggle") {
                SettingToggleRow(
                    title = stringResource(R.string.lbl_volume_boost),
                    subtitle = stringResource(R.string.set_volume_boost_desc),
                    checked = settings.volumeBoostEnabled,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(volumeBoostEnabled = checked) }
                    },
                    testTag = "setting_volume_boost",
                    seed = 2016,
                )
            }
            item(key = "equalizer") {
                val eqSubtitle =
                    if (settings.eqEnabled) {
                        "${stringResource(eqPresetLabelRes(settings.eqPreset))} • ${stringResource(R.string.set_eq_builtin_desc)}"
                    } else {
                        stringResource(R.string.set_eq_builtin_desc)
                    }
                SettingActionRow(
                    title = stringResource(R.string.lbl_equalizer),
                    subtitle = eqSubtitle,
                    onClick = { viewModel.openSheet(ActiveSheet.Equalizer) },
                    testTag = "setting_equalizer",
                    seed = 2017,
                )
            }
            item(key = "replay_gain_auto") {
                SettingToggleRow(
                    title = stringResource(R.string.lbl_replay_gain_auto),
                    subtitle = stringResource(R.string.lbl_replay_gain_auto_desc),
                    checked = settings.replayGainEnabled,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(replayGainEnabled = checked) }
                    },
                    testTag = "setting_replay_gain_auto",
                    seed = 2026,
                )
            }
            item(key = "pre_amp") {
                SettingActionRow(
                    title = stringResource(R.string.set_replay_gain),
                    subtitle = stringResource(R.string.fmt_pre_amp_db, settings.preAmpDb),
                    onClick = { viewModel.openSheet(ActiveSheet.PreAmp) },
                    testTag = "setting_pre_amp",
                    seed = 2020,
                )
            }
            item(key = "sec_playback_tools") {
                Spacer(modifier = Modifier.height(AuxioSpace.xs))
                SettingSectionHeader(title = stringResource(R.string.set_sec_playback_tools))
            }
            item(key = "playback_speed") {
                SettingActionRow(
                    title = stringResource(R.string.lbl_playback_speed),
                    subtitle = String.format(Locale.getDefault(), "%.2gx", playbackSpeed),
                    onClick = { viewModel.openSheet(ActiveSheet.PlaybackSpeed) },
                    testTag = "setting_playback_speed",
                    seed = 2019,
                )
            }
            item(key = "crossfade") {
                val crossfadeSubtitle =
                    if (settings.crossfadeSec <= 0) {
                        stringResource(R.string.lbl_crossfade_desc_off)
                    } else {
                        stringResource(R.string.fmt_crossfade_desc_on, settings.crossfadeSec)
                    }
                SettingActionRow(
                    title = stringResource(R.string.lbl_crossfade),
                    subtitle = crossfadeSubtitle,
                    onClick = { viewModel.openSheet(ActiveSheet.Crossfade) },
                    testTag = "setting_crossfade",
                    seed = 2025,
                )
            }
            item(key = "sleep_timer") {
                SettingActionRow(
                    title = stringResource(R.string.lbl_sleep_timer),
                    subtitle = timerText,
                    onClick = { viewModel.openSheet(ActiveSheet.SleepTimer) },
                    testTag = "setting_sleep_timer",
                    seed = 2018,
                )
            }
            item(key = "sec_playback_behavior") {
                Spacer(modifier = Modifier.height(AuxioSpace.xs))
                SettingSectionHeader(title = stringResource(R.string.set_sec_playback_behavior))
            }
            item(key = "keep_shuffle") {
                SettingToggleRow(
                    title = stringResource(R.string.set_keep_shuffle),
                    subtitle = stringResource(R.string.set_keep_shuffle_desc),
                    checked = settings.keepShuffle,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(keepShuffle = checked) }
                    },
                    testTag = "setting_keep_shuffle",
                    seed = 2021,
                )
            }
            item(key = "remember_pause") {
                SettingToggleRow(
                    title = stringResource(R.string.set_remember_pause),
                    subtitle = stringResource(R.string.set_remember_pause_desc),
                    checked = settings.rememberPause,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(rememberPause = checked) }
                    },
                    testTag = "setting_remember_pause",
                    seed = 2022,
                )
            }
            item(key = "rewind_prev") {
                SettingToggleRow(
                    title = stringResource(R.string.set_rewind_prev),
                    subtitle = stringResource(R.string.set_rewind_prev_desc),
                    checked = settings.rewindBeforePrev,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(rewindBeforePrev = checked) }
                    },
                    testTag = "setting_rewind_prev",
                    seed = 2023,
                )
            }
            item(key = "repeat_pause") {
                SettingToggleRow(
                    title = stringResource(R.string.set_repeat_pause),
                    subtitle = stringResource(R.string.set_repeat_pause_desc),
                    checked = settings.repeatPause,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(repeatPause = checked) }
                    },
                    testTag = "setting_repeat_pause",
                    seed = 2024,
                )
            }
            item(key = "auto_resume_long_tracks") {
                SettingToggleRow(
                    title = stringResource(R.string.set_auto_resume_long),
                    subtitle = stringResource(R.string.set_auto_resume_long_desc),
                    checked = settings.autoResumeLongTracks,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(autoResumeLongTracks = checked) }
                    },
                    testTag = "setting_auto_resume_long",
                    seed = 2027,
                )
            }
        }
    }
}

@Composable
internal fun MusicSettingsPage(
    settings: AuxioSettings,
    viewModel: AuxioViewModel,
    onBack: () -> Unit,
) {
    BlurFloatingTopBarScaffold(
        topBar = { haze ->
            AuxioTopBar(title = stringResource(R.string.set_music), showBack = true, blurHazeStateOverride = haze, onBack = onBack)
        },
    ) { topPad ->
        val visualStyle = LocalAppVisualStyle.current
        val blurBottomPad =
            if (visualStyle == AppVisualStyle.LIQUID_GLASS) 128.dp
            else AuxioSpace.md
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = AuxioSpace.lg, end = AuxioSpace.lg, top = AuxioSpace.md + topPad, bottom = blurBottomPad),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "sec_layout_sorting") {
                SettingSectionHeader(title = stringResource(R.string.set_sec_layout_sorting))
            }
            item(key = "lib_tabs") {
                SettingActionRow(
                    title = stringResource(R.string.set_lib_tabs),
                    subtitle = stringResource(R.string.set_lib_tabs_desc),
                    onClick = { viewModel.openSheet(ActiveSheet.CustomizeTabs) },
                    testTag = "setting_lib_tabs",
                    seed = 2010,
                )
            }
            item(key = "intelligent_sorting") {
                SettingToggleRow(
                    title = stringResource(R.string.set_intelligent_sorting),
                    subtitle = stringResource(R.string.set_intelligent_sorting_desc),
                    checked = settings.intelligentSorting,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(intelligentSorting = checked) }
                    },
                    testTag = "setting_intelligent_sorting",
                    seed = 2011,
                )
            }
            item(key = "sec_files_artists") {
                Spacer(modifier = Modifier.height(AuxioSpace.xs))
                SettingSectionHeader(title = stringResource(R.string.set_sec_files_artists))
            }
            item(key = "exclude_non_music") {
                SettingToggleRow(
                    title = stringResource(R.string.set_exclude_non_music),
                    subtitle = stringResource(R.string.set_exclude_non_music_desc),
                    checked = settings.excludeNonMusic,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(excludeNonMusic = checked) }
                    },
                    testTag = "setting_exclude_non_music",
                    seed = 2030,
                )
            }
            item(key = "hide_call_recordings") {
                SettingToggleRow(
                    title = stringResource(R.string.set_hide_call_recordings),
                    subtitle = stringResource(R.string.set_hide_call_recordings_desc),
                    checked = settings.hideCallRecordings,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(hideCallRecordings = checked) }
                    },
                    testTag = "setting_hide_call_recordings",
                    seed = 2036,
                )
            }
            item(key = "min_track_duration") {
                val durSub =
                    if (settings.minTrackDurationSec <= 0) stringResource(R.string.lbl_min_duration_off)
                    else stringResource(R.string.fmt_min_duration_sec, settings.minTrackDurationSec)
                SettingActionRow(
                    title = stringResource(R.string.set_min_duration),
                    subtitle = durSub,
                    onClick = { viewModel.openSheet(ActiveSheet.MinDurationPicker) },
                    testTag = "setting_min_duration",
                    seed = 2034,
                )
            }
            item(key = "excluded_folders") {
                val folderSub =
                    if (settings.excludedFolderPaths.isEmpty()) stringResource(R.string.lbl_excluded_folders_none)
                    else stringResource(R.string.fmt_excluded_folders_count, settings.excludedFolderPaths.size)
                SettingActionRow(
                    title = stringResource(R.string.set_excluded_folders),
                    subtitle = folderSub,
                    onClick = { viewModel.openSheet(ActiveSheet.FolderFilter) },
                    testTag = "setting_excluded_folders",
                    seed = 2035,
                )
            }
            item(key = "hide_collaborators") {
                SettingToggleRow(
                    title = stringResource(R.string.set_hide_collaborators),
                    subtitle = stringResource(R.string.set_hide_collaborators_desc),
                    checked = settings.hideCollaborators,
                    onCheckedChange = { checked ->
                        viewModel.updateSettings { it.copy(hideCollaborators = checked) }
                    },
                    testTag = "setting_hide_collaborators",
                    seed = 2031,
                )
            }
            item(key = "separators") {
                SettingActionRow(
                    title = stringResource(R.string.set_separators),
                    subtitle = stringResource(R.string.set_separators_desc),
                    onClick = { viewModel.openSheet(ActiveSheet.Separators) },
                    testTag = "setting_separators",
                    seed = 2032,
                )
            }
            item(key = "sec_refresh") {
                Spacer(modifier = Modifier.height(AuxioSpace.xs))
                SettingSectionHeader(title = stringResource(R.string.set_sec_refresh))
            }
            item(key = "rescan") {
                SettingActionRow(
                    title = stringResource(R.string.set_rescan),
                    subtitle = stringResource(R.string.set_rescan_desc),
                    onClick = { viewModel.scanLibrary() },
                    testTag = "setting_rescan",
                    seed = 2033,
                )
            }
            item(key = "sec_backup") {
                Spacer(modifier = Modifier.height(AuxioSpace.xs))
                SettingSectionHeader(title = stringResource(R.string.set_sec_backup))
            }
            item(key = "backup_export") {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val savedMsg = stringResource(R.string.msg_backup_saved)
                val failMsg = stringResource(R.string.msg_backup_failed)
                val exportLauncher =
                    rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.CreateDocument("application/json"),
                    ) { uri ->
                        if (uri != null) {
                            scope.launch {
                                val ok = AudixBackupStore.writeToUri(context, uri, viewModel.buildBackupData())
                                Toast.makeText(context, if (ok) savedMsg else failMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                SettingActionRow(
                    title = stringResource(R.string.set_backup_export),
                    subtitle = stringResource(R.string.set_backup_export_desc),
                    onClick = { exportLauncher.launch("audix-backup.json") },
                    testTag = "setting_backup_export",
                    seed = 2040,
                )
            }
            item(key = "backup_restore") {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val restoredMsg = stringResource(R.string.msg_backup_restored)
                val failMsg = stringResource(R.string.msg_backup_failed)
                val restoreLauncher =
                    rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument(),
                    ) { uri ->
                        if (uri != null) {
                            scope.launch {
                                val data = AudixBackupStore.readFromUri(context, uri, settings)
                                if (data != null) {
                                    viewModel.restoreBackup(data)
                                    Toast.makeText(context, restoredMsg, Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, failMsg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                SettingActionRow(
                    title = stringResource(R.string.set_backup_restore),
                    subtitle = stringResource(R.string.set_backup_restore_desc),
                    onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain")) },
                    testTag = "setting_backup_restore",
                    seed = 2041,
                )
            }
        }
    }
}
