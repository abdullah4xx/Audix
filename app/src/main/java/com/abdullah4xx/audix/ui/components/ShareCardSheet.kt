package com.abdullah4xx.audix.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.graphics.ColorUtils
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.LrcParser
import com.abdullah4xx.audix.data.LyricsDocument
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.theme.AdaptiveButton
import com.abdullah4xx.audix.ui.theme.AdaptiveToggle
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import dev.ggoggam.inklet.material3.InkletVariant
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ShareCardModalSheet(
    song: Song,
    lyricsDoc: LyricsDocument?,
    playbackState: PlaybackState,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val visualStyle = LocalAppVisualStyle.current
    val colors = MaterialTheme.colorScheme
    val appTitle = stringResource(R.string.app_name)
    val shareErrMsg = stringResource(R.string.msg_share_card_error)

    val activeLyricLine =
        remember(song.id, lyricsDoc, playbackState.currentSong?.id, playbackState.positionMs) {
            val doc = lyricsDoc?.takeIf { it.songId == song.id } ?: return@remember null
            if (doc.hasSyncedLines) {
                val pos = if (playbackState.currentSong?.id == song.id) playbackState.positionMs else 0L
                val idx = LrcParser.activeLineIndex(doc.lines, pos, doc.offsetMs)
                doc.lines.getOrNull(if (idx >= 0) idx else 0)?.text
            } else {
                doc.plainText.lineSequence().firstOrNull { it.isNotBlank() }
            }
        }

    var includeLyric by remember(song.id, activeLyricLine) {
        mutableStateOf(!activeLyricLine.isNullOrBlank())
    }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val bgArgb = colors.background.toArgb()
    val surfaceArgb = colors.surface.toArgb()
    val onSurfaceArgb = colors.onSurface.toArgb()
    val primaryArgb = colors.primary.toArgb()
    val secondaryArgb = colors.onSurfaceVariant.toArgb()
    val outlineArgb = colors.outlineVariant.toArgb()

    LaunchedEffect(song.id, visualStyle, includeLyric, activeLyricLine, bgArgb, surfaceArgb, primaryArgb) {
        previewBitmap =
            withContext(Dispatchers.IO) {
                renderThemeShareCardBitmap(
                    context = context,
                    song = song,
                    appTitle = appTitle,
                    lyricLine = if (includeLyric) activeLyricLine else null,
                    visualStyle = visualStyle,
                    bgColor = bgArgb,
                    surfaceColor = surfaceArgb,
                    onSurfaceColor = onSurfaceArgb,
                    primaryColor = primaryArgb,
                    secondaryColor = secondaryArgb,
                    outlineColor = outlineArgb,
                )
            }
    }

    InkDialogShell(
        title = stringResource(R.string.lbl_share_card),
        onDismiss = onDismiss,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            previewBitmap?.let { bmp ->
                Box(
                    modifier =
                        Modifier
                            .widthIn(max = 260.dp)
                            .fillMaxWidth(0.76f)
                            .aspectRatio(4f / 5f)
                            .clip(RoundedCornerShape(AuxioRadius.lg)),
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = song.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (!activeLyricLine.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.lbl_include_lyric_quote),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    AdaptiveToggle(
                        checked = includeLyric,
                        onCheckedChange = { includeLyric = it },
                        modifier = Modifier.testTag("share_card_lyric_toggle"),
                        seed = 4701,
                    )
                }
            }

            AuxioButtonInkScope {
                AdaptiveButton(
                    onClick = {
                        val bmp = previewBitmap
                        if (bmp == null) {
                            Toast.makeText(context, shareErrMsg, Toast.LENGTH_SHORT).show()
                            return@AdaptiveButton
                        }
                        scope.launch {
                            val shareUri =
                                withContext(Dispatchers.IO) {
                                    saveShareCardAndGetUri(context, song.id, bmp)
                                }
                            if (shareUri == null) {
                                Toast.makeText(context, shareErrMsg, Toast.LENGTH_SHORT).show()
                            } else {
                                val intent =
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "image/png"
                                        putExtra(Intent.EXTRA_STREAM, shareUri)
                                        putExtra(Intent.EXTRA_TEXT, "${song.title} — ${song.artist}")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                runCatching {
                                    context.startActivity(Intent.createChooser(intent, song.title))
                                }.onFailure {
                                    Toast.makeText(context, shareErrMsg, Toast.LENGTH_SHORT).show()
                                }
                                onDismiss()
                            }
                        }
                    },
                    variant = InkletVariant.Solid,
                    cornerRadius = AuxioRadius.md,
                    modifier = Modifier.fillMaxWidth().testTag("share_card_image_button"),
                    seed = 4702,
                ) {
                    Text(stringResource(R.string.lbl_share_image))
                }

                AdaptiveButton(
                    onClick = {
                        val text =
                            buildString {
                                append("${song.title} — ${song.artist}")
                                if (includeLyric && !activeLyricLine.isNullOrBlank()) {
                                    append("\n\"$activeLyricLine\"")
                                }
                            }
                        val intent =
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, song.title))
                        }
                        onDismiss()
                    },
                    variant = InkletVariant.Outline,
                    cornerRadius = AuxioRadius.md,
                    modifier = Modifier.fillMaxWidth().testTag("share_card_text_button"),
                    seed = 4703,
                ) {
                    Text(stringResource(R.string.lbl_share_text_only))
                }
            }

            DialogButtons(
                cancelLabel = stringResource(R.string.lbl_cancel),
                onCancel = onDismiss,
            )
        }
    }
}

private fun saveShareCardAndGetUri(
    context: Context,
    songId: Long,
    bitmap: Bitmap,
): Uri? =
    runCatching {
        val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        val outFile = File(dir, "share_${songId}.png")
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 96, stream)
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }.getOrNull()

private fun renderThemeShareCardBitmap(
    context: Context,
    song: Song,
    appTitle: String,
    lyricLine: String?,
    visualStyle: AppVisualStyle,
    bgColor: Int,
    surfaceColor: Int,
    onSurfaceColor: Int,
    primaryColor: Int,
    secondaryColor: Int,
    outlineColor: Int,
): Bitmap {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // 1. Theme-matched backdrop
    val backdropPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    when (visualStyle) {
        AppVisualStyle.MATERIAL3 -> {
            backdropPaint.shader =
                LinearGradient(
                    0f,
                    0f,
                    width.toFloat(),
                    height.toFloat(),
                    intArrayOf(
                        bgColor,
                        ColorUtils.blendARGB(bgColor, primaryColor, 0.16f),
                        ColorUtils.blendARGB(surfaceColor, primaryColor, 0.08f),
                    ),
                    null,
                    Shader.TileMode.CLAMP,
                )
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backdropPaint)
        }
        AppVisualStyle.LIQUID_GLASS -> {
            backdropPaint.shader =
                LinearGradient(
                    0f,
                    0f,
                    width.toFloat(),
                    height.toFloat(),
                    intArrayOf(
                        ColorUtils.blendARGB(bgColor, primaryColor, 0.22f),
                        bgColor,
                        ColorUtils.blendARGB(surfaceColor, primaryColor, 0.14f),
                    ),
                    null,
                    Shader.TileMode.CLAMP,
                )
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backdropPaint)
            val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            orbPaint.shader =
                RadialGradient(
                    width * 0.22f,
                    height * 0.18f,
                    width * 0.65f,
                    ColorUtils.setAlphaComponent(primaryColor, 90),
                    ColorUtils.setAlphaComponent(primaryColor, 0),
                    Shader.TileMode.CLAMP,
                )
            canvas.drawCircle(width * 0.22f, height * 0.18f, width * 0.65f, orbPaint)
        }
        AppVisualStyle.INKLET -> {
            backdropPaint.color = bgColor
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backdropPaint)
        }
        AppVisualStyle.BLUR_THEME -> {
            backdropPaint.color = bgColor
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backdropPaint)
            val ringPaint =
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    color = ColorUtils.setAlphaComponent(onSurfaceColor, 26)
                }
            canvas.drawCircle(width * 0.5f, height * 0.38f, 440f, ringPaint)
            canvas.drawCircle(width * 0.5f, height * 0.38f, 540f, ringPaint)
        }
    }

    // 2. Central Card Panel
    val margin = 76f
    val cardRect = RectF(margin, margin, width - margin, height - margin)
    val cardRadius =
        when (visualStyle) {
            AppVisualStyle.INKLET -> 28f
            AppVisualStyle.MATERIAL3 -> 64f
            AppVisualStyle.LIQUID_GLASS -> 68f
            AppVisualStyle.BLUR_THEME -> 52f
        }
    val cardFillPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color =
                when (visualStyle) {
                    AppVisualStyle.LIQUID_GLASS -> ColorUtils.setAlphaComponent(surfaceColor, 185)
                    AppVisualStyle.BLUR_THEME -> ColorUtils.setAlphaComponent(surfaceColor, 215)
                    else -> surfaceColor
                }
        }
    canvas.drawRoundRect(cardRect, cardRadius, cardRadius, cardFillPaint)

    val borderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (visualStyle == AppVisualStyle.INKLET) 4.5f else 2.5f
            color =
                when (visualStyle) {
                    AppVisualStyle.INKLET -> ColorUtils.setAlphaComponent(onSurfaceColor, 165)
                    AppVisualStyle.LIQUID_GLASS -> ColorUtils.setAlphaComponent(primaryColor, 125)
                    else -> ColorUtils.setAlphaComponent(outlineColor, 160)
                }
        }
    canvas.drawRoundRect(cardRect, cardRadius, cardRadius, borderPaint)

    if (visualStyle == AppVisualStyle.INKLET) {
        val innerRect = RectF(margin + 14f, margin + 14f, width - margin - 14f, height - margin - 14f)
        val innerBorder =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = ColorUtils.setAlphaComponent(outlineColor, 120)
            }
        canvas.drawRoundRect(innerRect, cardRadius - 8f, cardRadius - 8f, innerBorder)
    }

    // 3. Album Art Square inside Card
    val artPad = 148f
    val artSize = width - artPad * 2f
    val artRect = RectF(artPad, 164f, artPad + artSize, 164f + artSize)
    val artRadius = if (visualStyle == AppVisualStyle.INKLET) 24f else 48f
    val artBitmap = loadArtBitmap(context, song.albumArtUri)

    canvas.save()
    val clipPath = Path().apply { addRoundRect(artRect, artRadius, artRadius, Path.Direction.CW) }
    canvas.clipPath(clipPath)
    if (artBitmap != null) {
        val scale =
            maxOf(
                artRect.width() / artBitmap.width.coerceAtLeast(1),
                artRect.height() / artBitmap.height.coerceAtLeast(1),
            )
        val drawW = artBitmap.width * scale
        val drawH = artBitmap.height * scale
        val left = artRect.centerX() - drawW / 2f
        val top = artRect.centerY() - drawH / 2f
        canvas.drawBitmap(
            artBitmap,
            null,
            RectF(left, top, left + drawW, top + drawH),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
        )
        artBitmap.recycle()
    } else {
        val artFallbackPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ColorUtils.blendARGB(surfaceColor, primaryColor, 0.2f)
            }
        canvas.drawRect(artRect, artFallbackPaint)
        val notePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 10f
                strokeCap = Paint.Cap.ROUND
                color = primaryColor
            }
        canvas.drawCircle(artRect.centerX(), artRect.centerY(), 110f, notePaint)
        canvas.drawCircle(artRect.centerX(), artRect.centerY(), 26f, notePaint)
    }
    canvas.restore()

    // 4. Typography: Title, Artist/Album, Optional Lyric Quote, Footer Stamp
    val textWidth = (width - artPad * 2f).toInt()
    val isSerif = visualStyle == AppVisualStyle.INKLET
    val titlePaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = onSurfaceColor
            textSize = 54f
            typeface = Typeface.create(if (isSerif) Typeface.SERIF else Typeface.SANS_SERIF, Typeface.BOLD)
        }
    val titleLayout =
        StaticLayout.Builder
            .obtain(song.title, 0, song.title.length, titlePaint, textWidth)
            .setMaxLines(2)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
    var cursorY = artRect.bottom + 46f
    canvas.save()
    canvas.translate(artPad, cursorY)
    titleLayout.draw(canvas)
    canvas.restore()
    cursorY += titleLayout.height + 16f

    val subPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryColor
            textSize = 34f
            typeface = Typeface.create(if (isSerif) Typeface.SERIF else Typeface.SANS_SERIF, Typeface.NORMAL)
        }
    val subText = "${song.artist} • ${song.album}"
    val subLayout =
        StaticLayout.Builder
            .obtain(subText, 0, subText.length, subPaint, textWidth)
            .setMaxLines(1)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
    canvas.save()
    canvas.translate(artPad, cursorY)
    subLayout.draw(canvas)
    canvas.restore()
    cursorY += subLayout.height + 28f

    if (!lyricLine.isNullOrBlank()) {
        val quotePaint =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = primaryColor
                textSize = 32f
                typeface = Typeface.create(if (isSerif) Typeface.SERIF else Typeface.SANS_SERIF, Typeface.ITALIC)
            }
        val quote = "\"$lyricLine\""
        val quoteLayout =
            StaticLayout.Builder
                .obtain(quote, 0, quote.length, quotePaint, textWidth)
                .setMaxLines(2)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()
        canvas.save()
        canvas.translate(artPad, cursorY)
        quoteLayout.draw(canvas)
        canvas.restore()
    }

    // Footer stamp inside bottom of card
    val footerY = cardRect.bottom - 52f
    val footerPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryColor
            textSize = 28f
            typeface = Typeface.create(if (isSerif) Typeface.SERIF else Typeface.SANS_SERIF, Typeface.BOLD)
        }
    canvas.drawText(appTitle.uppercase(), artPad, footerY, footerPaint)
    val durationText = formatDuration(song.durationMs)
    val durW = footerPaint.measureText(durationText)
    canvas.drawText(durationText, width - artPad - durW, footerY, footerPaint)

    return bitmap
}

private fun loadArtBitmap(context: Context, uri: Uri?): Bitmap? {
    if (uri == null) return null
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = false
                decoder.setTargetSize(800, 800)
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }
    }.getOrNull()
}
