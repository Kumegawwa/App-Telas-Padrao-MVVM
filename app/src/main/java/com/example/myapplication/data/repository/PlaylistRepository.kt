package com.example.myapplication.data.repository

import com.example.myapplication.data.local.Playlist
import com.example.myapplication.data.local.PlaylistDao
import com.example.myapplication.data.local.PlaylistWithSongs
import com.example.myapplication.data.local.Song
import com.example.myapplication.data.local.SongDao
import kotlinx.coroutines.flow.Flow

class PlaylistRepository(
    private val playlistDao: PlaylistDao,
    private val songDao: SongDao
) {

    val playlists: Flow<List<PlaylistWithSongs>> = playlistDao.getAllPlaylistsWithSongs()
    val allSongs: Flow<List<Song>> = songDao.getAllSongs()

    suspend fun insertPlaylist(playlistName: String, songs: List<Song>) {
        val playlistId = playlistDao.insertPlaylist(Playlist(name = playlistName))
        songs.forEach { song ->
            playlistDao.insertPlaylistSongCrossRef(
                com.example.myapplication.data.local.PlaylistSongCrossRef(
                    playlistId,
                    song.songId
                )
            )
        }
    }

    suspend fun updatePlaylist(playlist: Playlist, songs: List<Song>) {
        playlistDao.updatePlaylistWithSongs(playlist, songs)
    }

    suspend fun deletePlaylist(playlist: Playlist) {
        playlistDao.deletePlaylist(playlist)
    }
}