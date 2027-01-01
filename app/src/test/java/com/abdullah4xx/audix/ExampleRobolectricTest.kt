package com.abdullah4xx.audix

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.abdullah4xx.audix.data.SettingsRepository
import com.abdullah4xx.audix.playback.SmoothVolumeBoostEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `first install onboarding flag defaults false and stays true once marked`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val initialRepo = SettingsRepository(context)
    assertFalse(initialRepo.isFirstInstallOnboardingDone())

    initialRepo.markFirstInstallOnboardingDone()

    val reloadedRepo = SettingsRepository(context)
    assertTrue(reloadedRepo.isFirstInstallOnboardingDone())
  }

  @Test
  fun `smooth boost profiles scale cleanly up to 400 ultra with anti-clipping limiter`() {
    val base = SmoothVolumeBoostEngine.profileForBoost(100f)
    val mid = SmoothVolumeBoostEngine.profileForBoost(200f)
    val ultra = SmoothVolumeBoostEngine.profileForBoost(400f)

    assertEquals(0f, base.inputGainDb, 0.001f)
    assertEquals(0, base.fallbackMillibels)
    assertTrue(mid.inputGainDb > base.inputGainDb)
    assertTrue(ultra.inputGainDb > mid.inputGainDb)
    assertTrue("Limiter ceiling must remain below 0 dBFS", ultra.limiterThresholdDb <= -1.0f)
    assertTrue("Sub-bass trim prevents speaker distortion", ultra.bandContoursDb.first() < 0f)
    assertTrue("High shelf smooths harsh sibilance", ultra.bandContoursDb.last() < 0f)
    assertTrue("Mid boost brings unmistakable loudness gain", ultra.inputGainDb >= 10f && ultra.assistMillibels >= 600)
    assertTrue("Fallback gain capped safely against clipping", ultra.fallbackMillibels <= 2400)
  }

  @Test
  fun `startup permissions cover audio, storage, notifications, and bluetooth per api level`() {
    val api29 = StartupPermissions.allPermissions(29)
    assertTrue(android.Manifest.permission.READ_EXTERNAL_STORAGE in api29)

    val api31 = StartupPermissions.allPermissions(31)
    assertTrue(android.Manifest.permission.READ_EXTERNAL_STORAGE in api31)
    assertTrue(android.Manifest.permission.BLUETOOTH_CONNECT in api31)
    assertTrue(android.Manifest.permission.BLUETOOTH_SCAN in api31)

    val api34 = StartupPermissions.allPermissions(34)
    assertTrue(android.Manifest.permission.READ_MEDIA_AUDIO in api34)
    assertTrue(android.Manifest.permission.POST_NOTIFICATIONS in api34)
    assertTrue(android.Manifest.permission.BLUETOOTH_CONNECT in api34)
    assertTrue(android.Manifest.permission.BLUETOOTH_SCAN in api34)
  }

  @Test
  fun `wallpaper readability veil adapts safely across light and dark modes`() {
    assertEquals(null, com.abdullah4xx.audix.data.CustomWallpaperStore.resolveModel(""))

    val lightVeil = com.abdullah4xx.audix.data.CustomWallpaperStore.effectiveVeilAlpha(dim = 0.25f, darkProgress = 0f)
    val darkVeil = com.abdullah4xx.audix.data.CustomWallpaperStore.effectiveVeilAlpha(dim = 0.25f, darkProgress = 1f)
    assertTrue("Light mode requires strong veil so dark ink stays legible", lightVeil >= 0.68f)
    assertTrue("Dark mode veil stays translucent enough to reveal dark photo detail", darkVeil in 0.30f..0.75f)
  }

  @Test
  fun `shuffle all randomizes starting track and toggleShuffle reshuffles without order lock`() {
    val songs =
      (1..12).map { idx ->
        com.abdullah4xx.audix.data.Song(
          id = idx.toLong(),
          title = "Track $idx",
          artist = "Artist",
          artistId = 1L,
          album = "Album",
          albumId = 1L,
          genre = "",
          durationMs = 180_000L,
          trackNumber = idx,
          discNumber = 1,
          year = 2025,
          dateAddedSec = idx.toLong(),
          sizeBytes = 1024L,
          mimeType = "audio/mpeg",
          path = "",
          contentUri = android.net.Uri.EMPTY,
          albumArtUri = null,
        )
      }
    val plan =
      com.abdullah4xx.audix.playback.PlaybackController.ShuffleEngine.buildInitialQueue(
        songs = songs,
        startIndex = 0,
        shuffleRequested = true,
        keepShuffle = true,
        currentlyShuffled = false,
        lastPlayedSongId = 1L,
        random = java.util.Random(42L),
      )
    assertTrue(plan.shuffleActive)
    assertEquals(0, plan.startIndex)
    assertEquals(songs.size, plan.queue.size)
    assertTrue("Shuffle should not stay in exact sorted order", plan.queue.map { it.id } != songs.map { it.id })
    assertTrue("Shuffle All must avoid always repeating track 1 first", plan.queue.first().id != 1L)

    val toggledOff =
      com.abdullah4xx.audix.playback.PlaybackController.ShuffleEngine.toggleShuffleQueue(
        currentQueue = plan.queue,
        originalQueue = plan.originalQueue,
        currentIndex = 0,
        enableShuffle = false,
        random = java.util.Random(42L),
      )
    assertFalse(toggledOff.shuffleActive)
    assertEquals(songs.map { it.id }, toggledOff.queue.map { it.id })
    assertEquals(plan.queue.first().id, toggledOff.queue[toggledOff.startIndex].id)
  }

  @Test
  fun `wallpaper master toggle and all-themes toggle gate styles cleanly`() {
    val path = "/data/user/0/com.abdullah4xx.audix/files/wallpapers/custom_wallpaper_1.jpg"

    assertEquals(
      "",
      com.abdullah4xx.audix.ui.theme.resolveEffectiveWallpaperPath(
        wallpaperPath = path,
        visualStyle = com.abdullah4xx.audix.ui.theme.AppVisualStyle.MATERIAL3,
        enabled = false,
        allThemes = true,
      ),
    )

    assertEquals(
      "",
      com.abdullah4xx.audix.ui.theme.resolveEffectiveWallpaperPath(
        wallpaperPath = path,
        visualStyle = com.abdullah4xx.audix.ui.theme.AppVisualStyle.INKLET,
        enabled = true,
        allThemes = false,
      ),
    )

    assertEquals(
      path,
      com.abdullah4xx.audix.ui.theme.resolveEffectiveWallpaperPath(
        wallpaperPath = path,
        visualStyle = com.abdullah4xx.audix.ui.theme.AppVisualStyle.LIQUID_GLASS,
        enabled = true,
        allThemes = false,
      ),
    )

    assertEquals(
      path,
      com.abdullah4xx.audix.ui.theme.resolveEffectiveWallpaperPath(
        wallpaperPath = path,
        visualStyle = com.abdullah4xx.audix.ui.theme.AppVisualStyle.INKLET,
        enabled = true,
        allThemes = true,
      ),
    )
  }

  @Test
  fun `custom wallpaper store saves valid image replaces previous file and rejects missing uri`() =
    kotlinx.coroutines.test.runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val srcDir = java.io.File(context.cacheDir, "test_wp_src").apply { mkdirs() }
      val pngFile = java.io.File(srcDir, "sample.png")
      val bmp =
        android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
      bmp.eraseColor(android.graphics.Color.argb(180, 90, 140, 220))
      java.io.FileOutputStream(pngFile).use { fos ->
        assertTrue(bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, fos))
      }
      bmp.recycle()

      val firstPath =
        com.abdullah4xx.audix.data.CustomWallpaperStore.saveFromUri(
          context = context,
          uri = android.net.Uri.fromFile(pngFile),
        )
      assertTrue("Expected valid saved wallpaper path", !firstPath.isNullOrBlank())
      val firstFile = java.io.File(firstPath!!)
      assertTrue("Saved wallpaper file must exist and be non-empty", firstFile.exists() && firstFile.length() > 0L)

      val secondPath =
        com.abdullah4xx.audix.data.CustomWallpaperStore.saveFromUri(
          context = context,
          uri = android.net.Uri.fromFile(pngFile),
          previousPath = firstPath,
        )
      assertTrue("Expected valid replacement wallpaper path", !secondPath.isNullOrBlank())
      assertTrue("Replacement path must differ so image cache updates", secondPath != firstPath)
      assertFalse("Previous wallpaper file should be cleaned up", firstFile.exists())

      val missingPath =
        com.abdullah4xx.audix.data.CustomWallpaperStore.saveFromUri(
          context = context,
          uri = android.net.Uri.fromFile(java.io.File(srcDir, "does_not_exist.png")),
        )
      assertEquals(null, missingPath)

      com.abdullah4xx.audix.data.CustomWallpaperStore.clear(context, previousPath = secondPath ?: "")
      srcDir.deleteRecursively()
    }

  @Test
  fun `call recording filter hides call recordings in english and arabic while keeping normal tracks`() {
    assertTrue(
      com.abdullah4xx.audix.data.isCallRecording(
        path = "/storage/emulated/0/MIUI/sound_recorder/call_rec/Ahmed_2026.mp3",
        title = "Ahmed_2026",
        album = "sound_recorder",
      ),
    )
    assertTrue(
      com.abdullah4xx.audix.data.isCallRecording(
        path = "/storage/emulated/0/Recordings/Call/Call recording 010234.m4a",
        title = "Call recording 010234",
        album = "Call",
      ),
    )
    assertTrue(
      com.abdullah4xx.audix.data.isCallRecording(
        path = "/storage/emulated/0/Music/تسجيلات المكالمات/مكالمة.m4a",
        title = "مكالمة",
        album = "المكالمات",
      ),
    )
    assertTrue(
      com.abdullah4xx.audix.data.isCallRecording(
        path = "/storage/emulated/0/CubeCallRecorder/all/phone_rec_01.amr",
        title = "phone_rec_01",
        album = "Unknown Album",
      ),
    )
    assertFalse(
      com.abdullah4xx.audix.data.isCallRecording(
        path = "/storage/emulated/0/Music/Quran/Surah_Al_Mulk.mp3",
        title = "Surah Al-Mulk",
        album = "Mishary Alafasy",
      ),
    )
    assertFalse(
      com.abdullah4xx.audix.data.isCallRecording(
        path = "/storage/emulated/0/Music/Calling_Home.mp3",
        title = "Calling Home",
        album = "Acoustic Nights",
      ),
    )
  }

  @Test
  fun `shared link parser extracts valid youtube urls and rejects unsafe schemes`() {
    val yt =
      com.abdullah4xx.audix.data.SharedLinkParser.extractFirstSafeUrl(
        "Check out this recitation https://youtu.be/dQw4w9WgXcQ.",
      )
    assertEquals("https://youtu.be/dQw4w9WgXcQ", yt)
    assertTrue(com.abdullah4xx.audix.data.SharedLinkParser.isYouTubeUrl(yt!!))
    assertEquals("dQw4w9WgXcQ", com.abdullah4xx.audix.data.SharedLinkParser.extractYouTubeVideoId(yt))

    val ytMusic = "https://music.youtube.com/watch?v=abcDEF12345&list=RD123"
    assertTrue(com.abdullah4xx.audix.data.SharedLinkParser.isYouTubeUrl(ytMusic))
    assertEquals("YouTube Music", com.abdullah4xx.audix.data.SharedLinkParser.sourceDisplayName(ytMusic))
    assertEquals("abcDEF12345", com.abdullah4xx.audix.data.SharedLinkParser.extractYouTubeVideoId(ytMusic))

    assertEquals(null, com.abdullah4xx.audix.data.SharedLinkParser.extractFirstSafeUrl("javascript:alert(1)"))
    assertEquals(null, com.abdullah4xx.audix.data.SharedLinkParser.extractFirstSafeUrl("file:///etc/passwd"))
  }

  @Test
  fun `lyrics query cleaner strips noise tags and picks closest synced candidate`() {
    assertEquals(
      "Fairuz - Kifak Inta",
      com.abdullah4xx.audix.data.LyricsQueryCleaner.cleanTitle("02 - Fairuz - Kifak Inta (Official Video) [HD]"),
    )
    assertEquals(
      "",
      com.abdullah4xx.audix.data.LyricsQueryCleaner.cleanArtist("Unknown Artist"),
    )

    val results =
      org.json.JSONArray()
        .put(
          org.json.JSONObject()
            .put("duration", 215.0)
            .put("syncedLyrics", "[00:01.00]Far match")
            .put("plainLyrics", "Far match"),
        )
        .put(
          org.json.JSONObject()
            .put("duration", 199.0)
            .put("syncedLyrics", "[00:01.00]Close synced match")
            .put("plainLyrics", "Close synced match"),
        )
    assertEquals(
      "[00:01.00]Close synced match",
      com.abdullah4xx.audix.data.LyricsQueryCleaner.pickBestCandidate(results, targetDurationSec = 200),
    )
  }

  @Test
  fun `ytdlp audio downloader maps formats qualities mime types and preserves arabic filenames`() {
    assertEquals("m4a", com.abdullah4xx.audix.data.YtDlpAudioDownloader.audioFormatArg(com.abdullah4xx.audix.data.AudioLinkFormat.M4A))
    assertEquals("mp3", com.abdullah4xx.audix.data.YtDlpAudioDownloader.audioFormatArg(com.abdullah4xx.audix.data.AudioLinkFormat.MP3))
    assertEquals("opus", com.abdullah4xx.audix.data.YtDlpAudioDownloader.audioFormatArg(com.abdullah4xx.audix.data.AudioLinkFormat.OPUS))
    assertEquals("flac", com.abdullah4xx.audix.data.YtDlpAudioDownloader.audioFormatArg(com.abdullah4xx.audix.data.AudioLinkFormat.FLAC))

    assertEquals("128K", com.abdullah4xx.audix.data.YtDlpAudioDownloader.audioQualityArg(com.abdullah4xx.audix.data.AudioLinkQuality.Q128))
    assertEquals("320K", com.abdullah4xx.audix.data.YtDlpAudioDownloader.audioQualityArg(com.abdullah4xx.audix.data.AudioLinkQuality.Q320))
    assertEquals("0", com.abdullah4xx.audix.data.YtDlpAudioDownloader.audioQualityArg(com.abdullah4xx.audix.data.AudioLinkQuality.LOSSLESS))

    assertEquals("audio/mpeg", com.abdullah4xx.audix.data.YtDlpAudioDownloader.mimeTypeForExtension("mp3"))
    assertEquals("audio/mp4", com.abdullah4xx.audix.data.YtDlpAudioDownloader.mimeTypeForExtension("m4a"))
    assertEquals("audio/flac", com.abdullah4xx.audix.data.YtDlpAudioDownloader.mimeTypeForExtension("flac"))
    assertTrue(com.abdullah4xx.audix.data.YtDlpAudioDownloader.isAudioExtension("opus"))
    assertFalse(com.abdullah4xx.audix.data.YtDlpAudioDownloader.isAudioExtension("mp4"))

    assertEquals(
      "سورة الملك_ بصوت خاشع.m4a",
      com.abdullah4xx.audix.data.YtDlpAudioDownloader.sanitizeDisplayName("سورة الملك: بصوت خاشع.m4a"),
    )
  }

  @Test
  fun `audio size estimator scales with duration and quality and formats cleanly`() {
    val s128 =
      com.abdullah4xx.audix.data.SharedLinkParser.estimateAudioSizeBytes(
        durationSeconds = 200L,
        format = com.abdullah4xx.audix.data.AudioLinkFormat.M4A,
        quality = com.abdullah4xx.audix.data.AudioLinkQuality.Q128,
      )
    val s320 =
      com.abdullah4xx.audix.data.SharedLinkParser.estimateAudioSizeBytes(
        durationSeconds = 200L,
        format = com.abdullah4xx.audix.data.AudioLinkFormat.MP3,
        quality = com.abdullah4xx.audix.data.AudioLinkQuality.Q320,
      )
    val sLossless =
      com.abdullah4xx.audix.data.SharedLinkParser.estimateAudioSizeBytes(
        durationSeconds = 200L,
        format = com.abdullah4xx.audix.data.AudioLinkFormat.FLAC,
        quality = com.abdullah4xx.audix.data.AudioLinkQuality.LOSSLESS,
      )
    assertTrue(s128 in 3_000_000L..3_600_000L)
    assertTrue(s320 > s128 * 2)
    assertTrue(sLossless > s320 * 2)
    assertEquals("", com.abdullah4xx.audix.data.SharedLinkParser.formatEstimatedSize(0L))
    assertTrue(com.abdullah4xx.audix.data.SharedLinkParser.formatEstimatedSize(s128).contains("MB"))
  }

  @Test
  fun `ytdlp auto update runs only when 24 hours elapsed or never checked`() {
    val dayMs = com.abdullah4xx.audix.data.YtDlpAutoUpdateWorker.CHECK_INTERVAL_MS
    val now = 1_800_000_000_000L
    assertTrue(com.abdullah4xx.audix.data.YtDlpAutoUpdateWorker.shouldCheckForUpdate(0L, now))
    assertFalse(com.abdullah4xx.audix.data.YtDlpAutoUpdateWorker.shouldCheckForUpdate(now - dayMs + 60_000L, now))
    assertTrue(com.abdullah4xx.audix.data.YtDlpAutoUpdateWorker.shouldCheckForUpdate(now - dayMs, now))
    assertTrue(com.abdullah4xx.audix.data.YtDlpAutoUpdateWorker.shouldCheckForUpdate(now + 10_000L, now))
  }

  @Test
  fun `ytdlp embeds cover art only for supported audio formats`() {
    assertTrue(com.abdullah4xx.audix.data.YtDlpAudioDownloader.shouldEmbedThumbnail(com.abdullah4xx.audix.data.AudioLinkFormat.M4A))
    assertTrue(com.abdullah4xx.audix.data.YtDlpAudioDownloader.shouldEmbedThumbnail(com.abdullah4xx.audix.data.AudioLinkFormat.MP3))
    assertTrue(com.abdullah4xx.audix.data.YtDlpAudioDownloader.shouldEmbedThumbnail(com.abdullah4xx.audix.data.AudioLinkFormat.FLAC))
    assertFalse(com.abdullah4xx.audix.data.YtDlpAudioDownloader.shouldEmbedThumbnail(com.abdullah4xx.audix.data.AudioLinkFormat.OPUS))
  }

  @Test
  fun `ytdlp download metrics parse percentage total and fraction bytes cleanly`() {
    val pctMetrics =
      com.abdullah4xx.audix.data.YtDlpAudioDownloader.parseDownloadMetrics(
        rawLine = "[download]  48.5% of ~10.00MiB at  1.50MiB/s ETA 00:03",
        callbackProgress = 48.0f,
      )
    assertEquals(48.5f, pctMetrics.progress, 0.01f)
    assertEquals(10L * 1024L * 1024L, pctMetrics.totalBytes)
    assertTrue(pctMetrics.downloadedBytes > 4_800_000L)

    val fracMetrics =
      com.abdullah4xx.audix.data.YtDlpAudioDownloader.parseDownloadMetrics(
        rawLine = "6.00MiB / 12.00MiB",
        callbackProgress = 0f,
        tempDirDiskBytes = 7L * 1024L * 1024L,
      )
    assertEquals(50f, fracMetrics.progress, 0.1f)
    assertEquals(12L * 1024L * 1024L, fracMetrics.totalBytes)
    assertEquals(7L * 1024L * 1024L, fracMetrics.downloadedBytes)

    val context = ApplicationProvider.getApplicationContext<Context>()
    val dirA = com.abdullah4xx.audix.data.YtDlpAudioDownloader.taskTempDir(context, "task-123")
    val dirB = com.abdullah4xx.audix.data.YtDlpAudioDownloader.taskTempDir(context, "task-123")
    assertEquals(dirA.absolutePath, dirB.absolutePath)
  }

  @Test
  fun `download manager enforces network modes, formatting, and concurrency bounds`() {
    assertFalse(
      com.abdullah4xx.audix.data.AudioDownloadManager.evaluateNetworkAllowed(
        hasInternet = false,
        hasWifiOrEthernet = true,
        hasCellular = true,
        mode = com.abdullah4xx.audix.data.DownloadNetworkMode.WIFI_AND_DATA,
      ),
    )
    assertTrue(
      com.abdullah4xx.audix.data.AudioDownloadManager.evaluateNetworkAllowed(
        hasInternet = true,
        hasWifiOrEthernet = true,
        hasCellular = false,
        mode = com.abdullah4xx.audix.data.DownloadNetworkMode.WIFI_ONLY,
      ),
    )
    assertFalse(
      com.abdullah4xx.audix.data.AudioDownloadManager.evaluateNetworkAllowed(
        hasInternet = true,
        hasWifiOrEthernet = false,
        hasCellular = true,
        mode = com.abdullah4xx.audix.data.DownloadNetworkMode.WIFI_ONLY,
      ),
    )
    assertTrue(
      com.abdullah4xx.audix.data.AudioDownloadManager.evaluateNetworkAllowed(
        hasInternet = true,
        hasWifiOrEthernet = false,
        hasCellular = true,
        mode = com.abdullah4xx.audix.data.DownloadNetworkMode.DATA_ONLY,
      ),
    )

    val label =
      com.abdullah4xx.audix.data.AudioDownloadManager.formatDownloadProgressLabel(
        downloadedBytes = 3L * 1024L * 1024L,
        totalBytes = 10L * 1024L * 1024L,
        progress = 30f,
      )
    assertEquals("3.0 MB / 10.0 MB · 30%", label)

    val pausedTask =
      com.abdullah4xx.audix.data.AudioDownloadTask(
        id = "t1",
        url = "https://youtu.be/abc",
        title = "Track",
        format = com.abdullah4xx.audix.data.AudioLinkFormat.M4A,
        quality = com.abdullah4xx.audix.data.AudioLinkQuality.Q320,
        status = com.abdullah4xx.audix.data.DownloadTaskStatus.PAUSED,
      )
    assertFalse(pausedTask.isActive)
    assertTrue(pausedTask.canResume)

    val context = ApplicationProvider.getApplicationContext<Context>()
    com.abdullah4xx.audix.data.AudioDownloadManager.updateSettings(context) {
      it.copy(
        networkMode = com.abdullah4xx.audix.data.DownloadNetworkMode.WIFI_ONLY,
        maxConcurrent = 99,
      )
    }
    assertEquals(4, com.abdullah4xx.audix.data.AudioDownloadManager.settings.value.maxConcurrent)
    assertEquals(
      com.abdullah4xx.audix.data.DownloadNetworkMode.WIFI_ONLY,
      com.abdullah4xx.audix.data.AudioDownloadManager.settings.value.networkMode,
    )
  }

  @Test
  fun `queue occurrence keys preserve uniqueness when tracks repeat`() {
    val mkSong = { id: Long ->
      com.abdullah4xx.audix.data.Song(
        id = id,
        title = "Track $id",
        artist = "Artist",
        artistId = 1L,
        album = "Album",
        albumId = 1L,
        genre = "",
        durationMs = 120_000L,
        trackNumber = id.toInt(),
        discNumber = 1,
        year = 2025,
        dateAddedSec = 1L,
        sizeBytes = 1024L,
        mimeType = "audio/mpeg",
        path = "",
        contentUri = android.net.Uri.EMPTY,
        albumArtUri = null,
      )
    }
    val keys =
      com.abdullah4xx.audix.ui.screens.buildQueueOccurrenceKeys(
        listOf(mkSong(10L), mkSong(20L), mkSong(10L)),
      )
    assertEquals(listOf("10#0", "20#0", "10#1"), keys)
  }

  @Test
  fun `widget accent harmonization preserves contrast and rejects neutral gray art`() {
    val systemAccent = 0xFF3366CC.toInt()
    val gray = 0xFF7A7A7A.toInt()
    assertEquals(
      systemAccent,
      com.abdullah4xx.audix.widget.AuxioMusicWidgetRenderer.harmonizeAccentColor(gray, systemAccent, isDark = true),
    )

    val vibrantGold = 0xFFFFAA00.toInt()
    val darkHarmonized =
      com.abdullah4xx.audix.widget.AuxioMusicWidgetRenderer.harmonizeAccentColor(vibrantGold, systemAccent, isDark = true)
    val lightHarmonized =
      com.abdullah4xx.audix.widget.AuxioMusicWidgetRenderer.harmonizeAccentColor(vibrantGold, systemAccent, isDark = false)
    val darkHsl = FloatArray(3).also { androidx.core.graphics.ColorUtils.colorToHSL(darkHarmonized, it) }
    val lightHsl = FloatArray(3).also { androidx.core.graphics.ColorUtils.colorToHSL(lightHarmonized, it) }
    assertTrue("Dark accent luminance should stay readable", darkHsl[2] in 0.54f..0.76f)
    assertTrue("Light accent luminance should stay readable", lightHsl[2] in 0.30f..0.52f)
  }
}
