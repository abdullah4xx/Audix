package com.abdullah4xx.audix.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("playlistId")],
)
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: Long,
    val position: Int,
)

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAtMs DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlist_songs ORDER BY playlistId, position ASC")
    fun observeAllEntries(): Flow<List<PlaylistSongCrossRef>>

    @Query("SELECT songId FROM playlist_songs WHERE playlistId = :playlistId ORDER BY position ASC")
    suspend fun getSongIdsForPlaylist(playlistId: Long): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(entity: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :id")
    suspend fun renamePlaylist(id: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: Long)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun clearPlaylistSongs(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<PlaylistSongCrossRef>)

    @Transaction
    suspend fun replacePlaylistSongs(playlistId: Long, songIds: List<Long>) {
        clearPlaylistSongs(playlistId)
        if (songIds.isNotEmpty()) {
            insertEntries(
                songIds.mapIndexed { index, songId ->
                    PlaylistSongCrossRef(playlistId = playlistId, songId = songId, position = index)
                },
            )
        }
    }

    @Transaction
    suspend fun appendSongs(playlistId: Long, newSongIds: List<Long>) {
        val current = getSongIdsForPlaylist(playlistId).toMutableList()
        newSongIds.forEach { id ->
            if (!current.contains(id)) current.add(id)
        }
        replacePlaylistSongs(playlistId, current)
    }
}

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val songId: Long,
    val addedAtMs: Long = System.currentTimeMillis(),
)

@Dao
interface FavoriteDao {
    @Query("SELECT songId FROM favorites ORDER BY addedAtMs DESC")
    fun observeFavoriteIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE songId = :songId")
    suspend fun removeFavorite(songId: Long)
}

@Entity(tableName = "listening_history")
data class ListeningHistoryEntity(
    @PrimaryKey val songId: Long,
    val playCount: Int = 1,
    val lastPlayedAtMs: Long = System.currentTimeMillis(),
    val totalListenMs: Long = 0L,
)

@Dao
interface HistoryDao {
    @Query("SELECT * FROM listening_history ORDER BY lastPlayedAtMs DESC")
    fun observeHistory(): Flow<List<ListeningHistoryEntity>>

    @Query("SELECT * FROM listening_history WHERE songId = :songId LIMIT 1")
    suspend fun getBySongId(songId: Long): ListeningHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ListeningHistoryEntity)

    @Transaction
    suspend fun recordPlay(songId: Long, playedAtMs: Long) {
        val existing = getBySongId(songId)
        val nextCount = (existing?.playCount ?: 0) + 1
        upsert(
            ListeningHistoryEntity(
                songId = songId,
                playCount = nextCount,
                lastPlayedAtMs = playedAtMs,
                totalListenMs = existing?.totalListenMs ?: 0L,
            ),
        )
    }

    @Transaction
    suspend fun addListenDuration(songId: Long, deltaMs: Long, nowMs: Long) {
        if (deltaMs <= 0L) return
        val existing = getBySongId(songId)
        upsert(
            ListeningHistoryEntity(
                songId = songId,
                playCount = existing?.playCount ?: 1,
                lastPlayedAtMs = existing?.lastPlayedAtMs ?: nowMs,
                totalListenMs = (existing?.totalListenMs ?: 0L) + deltaMs,
            ),
        )
    }

    @Query("DELETE FROM listening_history")
    suspend fun clearAll()
}

@Entity(
    tableName = "song_bookmarks",
    indices = [Index("songId")],
)
data class SongBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val positionMs: Long,
    val label: String,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM song_bookmarks WHERE songId = :songId ORDER BY positionMs ASC")
    fun observeForSong(songId: Long): Flow<List<SongBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SongBookmarkEntity): Long

    @Query("DELETE FROM song_bookmarks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Entity(tableName = "song_playback_meta")
data class SongPlaybackMetaEntity(
    @PrimaryKey val songId: Long,
    val lrcUri: String? = null,
    val lrcOffsetMs: Long = 0L,
    val resumePositionMs: Long = 0L,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Dao
interface PlaybackMetaDao {
    @Query("SELECT * FROM song_playback_meta WHERE songId = :songId LIMIT 1")
    suspend fun getBySongId(songId: Long): SongPlaybackMetaEntity?

    @Query("SELECT * FROM song_playback_meta WHERE songId = :songId LIMIT 1")
    fun observeBySongId(songId: Long): Flow<SongPlaybackMetaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SongPlaybackMetaEntity)
}

@Database(
    entities = [
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        FavoriteEntity::class,
        ListeningHistoryEntity::class,
        SongBookmarkEntity::class,
        SongPlaybackMetaEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AuxioDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun historyDao(): HistoryDao

    abstract fun bookmarkDao(): BookmarkDao

    abstract fun playbackMetaDao(): PlaybackMetaDao

    companion object {
        @Volatile private var instance: AuxioDatabase? = null

        // Version 1 shipped with the app's first installs; 2 is not described
        // anywhere in this repository's history, so this migration brings any
        // older file up to the current shape instead of guessing what 2 added:
        // it creates what is missing and leaves the rows it finds alone. A file
        // already at 2 passes through untouched.
        private val MIGRATION_1_2 =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `playlists` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAtMs` INTEGER NOT NULL)",
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `playlist_songs` (`playlistId` INTEGER NOT NULL, `songId` INTEGER NOT NULL, `position` INTEGER NOT NULL, PRIMARY KEY(`playlistId`, `position`), FOREIGN KEY(`playlistId`) REFERENCES `playlists`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS `index_playlist_songs_playlistId` ON `playlist_songs` (`playlistId`)",
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `favorites` (`songId` INTEGER NOT NULL, `addedAtMs` INTEGER NOT NULL, PRIMARY KEY(`songId`))",
                    )
                    addColumnIfMissing(db, "playlists", "createdAtMs", "INTEGER NOT NULL DEFAULT 0")
                    addColumnIfMissing(db, "favorites", "addedAtMs", "INTEGER NOT NULL DEFAULT 0")
                }
            }

        private fun addColumnIfMissing(
            db: SupportSQLiteDatabase,
            table: String,
            column: String,
            type: String,
        ) {
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIndex >= 0 && cursor.getString(nameIndex) == column) return
                }
            }
            db.execSQL("ALTER TABLE `$table` ADD COLUMN `$column` $type")
        }

        private val MIGRATION_2_3 =
            object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `listening_history` (`songId` INTEGER NOT NULL, `playCount` INTEGER NOT NULL, `lastPlayedAtMs` INTEGER NOT NULL, PRIMARY KEY(`songId`))",
                    )
                }
            }

        private val MIGRATION_3_4 =
            object : Migration(3, 4) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "ALTER TABLE `listening_history` ADD COLUMN `totalListenMs` INTEGER NOT NULL DEFAULT 0",
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `song_bookmarks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `songId` INTEGER NOT NULL, `positionMs` INTEGER NOT NULL, `label` TEXT NOT NULL, `createdAtMs` INTEGER NOT NULL)",
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS `index_song_bookmarks_songId` ON `song_bookmarks` (`songId`)",
                    )
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `song_playback_meta` (`songId` INTEGER NOT NULL, `lrcUri` TEXT, `lrcOffsetMs` INTEGER NOT NULL, `resumePositionMs` INTEGER NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`songId`))",
                    )
                }
            }

        fun getInstance(context: Context): AuxioDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AuxioDatabase::class.java,
                    "auxio_ink_playlists.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
    }
}

class PlaylistRepository(
    private val dao: PlaylistDao,
    private val favoriteDao: FavoriteDao,
    private val historyDao: HistoryDao,
    private val bookmarkDao: BookmarkDao,
    private val playbackMetaDao: PlaybackMetaDao,
) {
    val historyEntries: Flow<List<ListeningHistoryEntity>> = historyDao.observeHistory()
    val favoriteIds: Flow<Set<Long>> =
        favoriteDao.observeFavoriteIds().map { it.toSet() }

    val playlists: Flow<List<Playlist>> =
        combine(dao.observePlaylists(), dao.observeAllEntries()) { entities, entries ->
            val byPlaylist = entries.groupBy { it.playlistId }
            entities.map { entity ->
                Playlist(
                    id = entity.id,
                    name = entity.name,
                    songIds = byPlaylist[entity.id]?.sortedBy { it.position }?.map { it.songId } ?: emptyList(),
                    createdAtMs = entity.createdAtMs,
                )
            }
        }

    fun observeBookmarksForSong(songId: Long): Flow<List<BookmarkItem>> =
        bookmarkDao.observeForSong(songId).map { list ->
            list.map {
                BookmarkItem(
                    id = it.id,
                    songId = it.songId,
                    positionMs = it.positionMs,
                    label = it.label,
                    createdAtMs = it.createdAtMs,
                )
            }
        }

    suspend fun addBookmark(songId: Long, positionMs: Long, label: String): Long =
        bookmarkDao.insert(
            SongBookmarkEntity(
                songId = songId,
                positionMs = positionMs.coerceAtLeast(0L),
                label = label.trim(),
            ),
        )

    suspend fun deleteBookmark(id: Long) = bookmarkDao.deleteById(id)

    suspend fun getPlaybackMeta(songId: Long): SongPlaybackMetaEntity? =
        playbackMetaDao.getBySongId(songId)

    suspend fun saveResumePosition(songId: Long, positionMs: Long) {
        val current = playbackMetaDao.getBySongId(songId)
        playbackMetaDao.upsert(
            SongPlaybackMetaEntity(
                songId = songId,
                lrcUri = current?.lrcUri,
                lrcOffsetMs = current?.lrcOffsetMs ?: 0L,
                resumePositionMs = positionMs.coerceAtLeast(0L),
                updatedAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun setCustomLrcUri(songId: Long, uri: String?) {
        val current = playbackMetaDao.getBySongId(songId)
        playbackMetaDao.upsert(
            SongPlaybackMetaEntity(
                songId = songId,
                lrcUri = uri,
                lrcOffsetMs = current?.lrcOffsetMs ?: 0L,
                resumePositionMs = current?.resumePositionMs ?: 0L,
                updatedAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun setLrcOffsetMs(songId: Long, offsetMs: Long) {
        val current = playbackMetaDao.getBySongId(songId)
        playbackMetaDao.upsert(
            SongPlaybackMetaEntity(
                songId = songId,
                lrcUri = current?.lrcUri,
                lrcOffsetMs = offsetMs.coerceIn(-30_000L, 30_000L),
                resumePositionMs = current?.resumePositionMs ?: 0L,
                updatedAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun toggleFavorite(songId: Long, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            favoriteDao.removeFavorite(songId)
        } else {
            favoriteDao.addFavorite(FavoriteEntity(songId = songId))
        }
    }

    suspend fun recordSongPlay(songId: Long) {
        historyDao.recordPlay(songId = songId, playedAtMs = System.currentTimeMillis())
    }

    suspend fun addListenDuration(songId: Long, deltaMs: Long) {
        historyDao.addListenDuration(
            songId = songId,
            deltaMs = deltaMs,
            nowMs = System.currentTimeMillis(),
        )
    }

    suspend fun clearHistory() {
        historyDao.clearAll()
    }

    suspend fun createPlaylist(name: String, initialSongIds: List<Long> = emptyList()): Long {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return -1L
        val id = dao.insertPlaylist(PlaylistEntity(name = trimmed))
        if (initialSongIds.isNotEmpty()) {
            dao.replacePlaylistSongs(id, initialSongIds)
        }
        return id
    }

    suspend fun renamePlaylist(id: Long, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            dao.renamePlaylist(id, trimmed)
        }
    }

    suspend fun deletePlaylist(id: Long) = dao.deletePlaylist(id)

    suspend fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>) {
        if (songIds.isNotEmpty()) {
            dao.appendSongs(playlistId, songIds)
        }
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        val current = dao.getSongIdsForPlaylist(playlistId).filter { it != songId }
        dao.replacePlaylistSongs(playlistId, current)
    }

    suspend fun reorderPlaylistSongs(playlistId: Long, orderedSongIds: List<Long>) {
        dao.replacePlaylistSongs(playlistId, orderedSongIds)
    }
}
