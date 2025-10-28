package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Playlist::class, Song::class, PlaylistSongCrossRef::class, Artist::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun playlistDao(): PlaylistDao
    abstract fun songDao(): SongDao
    abstract fun artistDao(): ArtistDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addCallback(AppDatabaseCallback()).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.songDao(), database.playlistDao(), database.artistDao())
                }
            }
        }

        suspend fun populateDatabase(songDao: SongDao, playlistDao: PlaylistDao, artistDao: ArtistDao) {
            artistDao.insertArtist(Artist(name = "Matuê", bio = "Trap Brasileiro"))
            artistDao.insertArtist(Artist(name = "Kanye West", bio = "Hip-Hop/Rap"))
            artistDao.insertArtist(Artist(name = "Frank Ocean", bio = "R&B Alternativo"))
            artistDao.insertArtist(Artist(name = "Tyler, The Creator", bio = "Hip-Hop Alternativo"))

            val songs = listOf(
                Song(songId = 1, title = "Máquina do Tempo", artist = "Matuê"),
                Song(songId = 2, title = "Kenny G", artist = "Matuê"),
                Song(songId = 3, title = "777-666", artist = "Matuê"),
                Song(songId = 4, title = "Blonde", artist = "Frank Ocean"),
                Song(songId = 5, title = "IGOR'S THEME", artist = "Tyler, The Creator"),
                Song(songId = 6, title = "EARFQUAKE", artist = "Tyler, The Creator"),
                Song(songId = 7, title = "Good Morning", artist = "Kanye West"),
                Song(songId = 8, title = "Stronger", artist = "Kanye West")
            )
            songDao.insertAll(songs)

            val playlistId1 = playlistDao.insertPlaylist(Playlist(name = "As melhores do Trap BR"))
            playlistDao.insertPlaylistSongCrossRef(PlaylistSongCrossRef(playlistId1, 1)) // Máquina do Tempo
            playlistDao.insertPlaylistSongCrossRef(PlaylistSongCrossRef(playlistId1, 2)) // Kenny G
            playlistDao.insertPlaylistSongCrossRef(PlaylistSongCrossRef(playlistId1, 3)) // 777-666

            val playlistId2 = playlistDao.insertPlaylist(Playlist(name = "Indie para relaxar"))
            playlistDao.insertPlaylistSongCrossRef(PlaylistSongCrossRef(playlistId2, 4)) // Blonde
            playlistDao.insertPlaylistSongCrossRef(PlaylistSongCrossRef(playlistId2, 5)) // IGOR'S THEME
            playlistDao.insertPlaylistSongCrossRef(PlaylistSongCrossRef(playlistId2, 6)) // EARFQUAKE
        }
    }
}