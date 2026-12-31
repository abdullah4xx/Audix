package com.abdullah4xx.audix.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AudioDownloadManager
import com.abdullah4xx.audix.data.AudioLinkFormat
import com.abdullah4xx.audix.data.AudioLinkQuality
import com.abdullah4xx.audix.data.SharedAudioLink
import com.abdullah4xx.audix.data.SharedAudioLinkStore
import com.abdullah4xx.audix.data.SharedLinkParser
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.theme.AdaptiveButton
import com.abdullah4xx.audix.ui.theme.AdaptiveFilterChip
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import dev.ggoggam.inklet.material3.InkletVariant

@Composable
fun ShareLinkSheet(
    sharedUrl: String,
    @Suppress("UNUSED_PARAMETER") onDownloadComplete: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val store = remember(context) { SharedAudioLinkStore(context.applicationContext) }
    val unknownSourceLabel = stringResource(R.string.share_link_unknown_source)
    val copiedMsg = stringResource(R.string.share_link_copied_msg)
    val startedBgMsg = stringResource(R.string.dl_started_bg)

    var loadingMeta by remember(sharedUrl) { mutableStateOf(true) }
    var resolvedTitle by remember(sharedUrl) { mutableStateOf(unknownSourceLabel) }
    var resolvedAuthor by remember(sharedUrl) { mutableStateOf("") }
    var resolvedThumb by remember(sharedUrl) { mutableStateOf("") }
    var resolvedSource by remember(sharedUrl) { mutableStateOf(SharedLinkParser.sourceDisplayName(sharedUrl)) }
    var durationSeconds by remember(sharedUrl) { mutableLongStateOf(0L) }

    var selectedFormat by remember { mutableStateOf(AudioLinkFormat.M4A) }
    var selectedQuality by remember { mutableStateOf(AudioLinkQuality.Q320) }

    LaunchedEffect(sharedUrl) {
        loadingMeta = true
        val meta = store.fetchMetadata(sharedUrl)
        if (meta != null) {
            if (meta.title.isNotBlank()) resolvedTitle = meta.title
            resolvedAuthor = meta.author
            resolvedThumb = meta.thumbnailUrl
            if (meta.sourceName.isNotBlank()) resolvedSource = meta.sourceName
            durationSeconds = meta.durationSeconds
        }
        loadingMeta = false
    }

    val q128Label = stringResource(R.string.share_link_q_128)
    val q192Label = stringResource(R.string.share_link_q_192)
    val q320Label = stringResource(R.string.share_link_q_320)
    val qLosslessLabel = stringResource(R.string.share_link_q_lossless)
    val qualityWithSize: (AudioLinkQuality) -> String = { q ->
        val base =
            when (q) {
                AudioLinkQuality.Q128 -> q128Label
                AudioLinkQuality.Q192 -> q192Label
                AudioLinkQuality.Q320 -> q320Label
                AudioLinkQuality.LOSSLESS -> qLosslessLabel
            }
        val estBytes = SharedLinkParser.estimateAudioSizeBytes(durationSeconds, selectedFormat, q)
        val estStr = SharedLinkParser.formatEstimatedSize(estBytes)
        if (estStr.isNotBlank()) "$base · $estStr" else base
    }

    InkDialogShell(
        title = stringResource(R.string.share_link_title),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm)) {
            // Compact preview card
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(AuxioRadius.md))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(AuxioRadius.sm))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    if (resolvedThumb.isNotBlank()) {
                        AsyncImage(
                            model = resolvedThumb,
                            contentDescription = resolvedTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(54.dp),
                        )
                    } else if (loadingMeta) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    } else {
                        AuxioThemedIcon(
                            icon = AuxioIcon.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (loadingMeta) stringResource(R.string.share_link_loading) else resolvedTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val metaParts = buildList {
                        if (resolvedSource.isNotBlank()) add(resolvedSource)
                        if (resolvedAuthor.isNotBlank()) add(resolvedAuthor)
                        if (durationSeconds > 0L) add(formatDuration(durationSeconds * 1000L))
                    }
                    if (metaParts.isNotEmpty()) {
                        Text(
                            text = metaParts.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Format selector
            Text(
                text = stringResource(R.string.share_link_format),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AudioLinkFormat.entries.forEachIndexed { idx, fmt ->
                    AdaptiveFilterChip(
                        selected = selectedFormat == fmt,
                        onClick = { selectedFormat = fmt },
                        label = { Text(fmt.label, maxLines = 1) },
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.weight(1f).testTag("share_format_${fmt.name.lowercase()}"),
                        seed = 5100 + idx,
                    )
                }
            }

            // Quality selector with live estimated file size beside every option
            Text(
                text = stringResource(R.string.share_link_quality),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AudioLinkQuality.entries.forEachIndexed { idx, q ->
                    AdaptiveFilterChip(
                        selected = selectedQuality == q,
                        onClick = { selectedQuality = q },
                        label = {
                            Text(
                                text = qualityWithSize(q),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.fillMaxWidth().testTag("share_quality_${q.key}"),
                        seed = 5110 + idx,
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            AuxioButtonInkScope {
                AdaptiveButton(
                    onClick = {
                        val estBytes =
                            SharedLinkParser.estimateAudioSizeBytes(durationSeconds, selectedFormat, selectedQuality)
                        store.save(
                            SharedAudioLink(
                                url = sharedUrl,
                                title = resolvedTitle,
                                author = resolvedAuthor,
                                thumbnailUrl = resolvedThumb,
                                sourceName = resolvedSource,
                                format = selectedFormat,
                                quality = selectedQuality,
                            ),
                        )
                        AudioDownloadManager.enqueue(
                            context = context,
                            url = sharedUrl,
                            title = resolvedTitle,
                            format = selectedFormat,
                            quality = selectedQuality,
                            estimatedBytes = estBytes,
                        )
                        Toast.makeText(context, startedBgMsg, Toast.LENGTH_LONG).show()
                        onDismiss()
                    },
                    variant = InkletVariant.Solid,
                    cornerRadius = AuxioRadius.md,
                    modifier = Modifier.fillMaxWidth().testTag("share_link_download_button"),
                    seed = 5120,
                ) {
                    Text(stringResource(R.string.share_link_download), maxLines = 1)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    AdaptiveButton(
                        onClick = { openSafeExternalUrl(context, sharedUrl) },
                        variant = InkletVariant.Outline,
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.weight(1f).testTag("share_link_open_button"),
                        seed = 5123,
                    ) {
                        Text(stringResource(R.string.share_link_open), maxLines = 1)
                    }
                    AdaptiveButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("Audix Link", sharedUrl))
                            Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                        },
                        variant = InkletVariant.Outline,
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.weight(1f).testTag("share_link_copy_button"),
                        seed = 5124,
                    ) {
                        Text(stringResource(R.string.share_link_copy), maxLines = 1)
                    }
                }
            }

            DialogButtons(
                cancelLabel = stringResource(R.string.lbl_cancel),
                onCancel = onDismiss,
            )
        }
    }
}

private fun openSafeExternalUrl(context: Context, url: String) {
    if (!SharedLinkParser.isSafeExternalUrl(url)) return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
