package com.example.myapplication.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: Playlist): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSongCrossRef(crossRef: PlaylistSongCrossRef)

    @Update
    suspend fun updatePlaylist(playlist: Playlist)

    @Delete
    suspend fun deletePlaylist(playlist: Playlist)

    @Transaction
    @Query("SELECT * FROM playlists")
    fun getAllPlaylistsWithSongs(): Flow<List<PlaylistWithSongs>>

    @Query("DELETE FROM PlaylistSongCrossRef WHERE playlistId = :playlistId")
    suspend fun deletePlaylistSongCrossRefs(playlistId: Long)

    @Transaction
    suspend fun updatePlaylistWithSongs(playlist: Playlist, songs: List<Song>) {
        updatePlaylist(playlist)

        deletePlaylistSongCrossRefs(playlist.playlistId)

        songs.forEach { song ->
            insertPlaylistSongCrossRef(PlaylistSongCrossRef(playlist.playlistId, song.songId))
        }
    }
}