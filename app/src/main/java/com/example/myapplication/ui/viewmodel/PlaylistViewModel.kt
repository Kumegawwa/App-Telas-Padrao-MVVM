package com.example.myapplication.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.Playlist
import com.example.myapplication.data.local.PlaylistWithSongs
import com.example.myapplication.data.local.Song
import com.example.myapplication.data.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlaylistScreenUiState(
    val playlists: List<PlaylistWithSongs> = emptyList(),
    val allSongs: List<Song> = emptyList(),
    val showDialog: Boolean = false,
    val playlistToEdit: PlaylistWithSongs? = null,
    val dialogPlaylistName: String = "",
    val dialogSelectedSongIds: Set<Long> = emptySet(),
) {
    val dialogTitle: String
        get() = if (playlistToEdit == null) "Criar Nova Playlist" else "Editar Playlist"
    val confirmButtonText: String
        get() = if (playlistToEdit == null) "Criar" else "Salvar"

    fun getSelectedSongs(allSongs: List<Song>): List<Song> {
        return allSongs.filter { it.songId in dialogSelectedSongIds }
    }
}


class PlaylistViewModel(private val repository: PlaylistRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaylistScreenUiState())
    val uiState: StateFlow<PlaylistScreenUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repository.playlists, repository.allSongs) { playlists, songs ->
                Pair(playlists, songs)
            }.collect { (playlists, songs) ->
                _uiState.update { currentState ->
                    currentState.copy(playlists = playlists, allSongs = songs)
                }
            }
        }
    }

    fun onPlaylistNameChange(newName: String) {
        _uiState.update { it.copy(dialogPlaylistName = newName) }
    }

    fun onSongSelectionChange(song: Song, isSelected: Boolean) {
        _uiState.update { currentState ->
            val currentSelection = currentState.dialogSelectedSongIds.toMutableSet()
            if (isSelected) {
                currentSelection.add(song.songId)
            } else {
                currentSelection.remove(song.songId)
            }
            currentState.copy(dialogSelectedSongIds = currentSelection)
        }
    }

    fun onShowCreateDialog() {
        clearDialogState()
        _uiState.update { it.copy(showDialog = true, playlistToEdit = null) }
    }

    fun onShowEditDialog(playlistWithSongs: PlaylistWithSongs) {
        _uiState.update {
            it.copy(
                showDialog = true,
                playlistToEdit = playlistWithSongs,
                dialogPlaylistName = playlistWithSongs.playlist.name,
                dialogSelectedSongIds = playlistWithSongs.songs.map { song -> song.songId }.toSet()
            )
        }
    }

    fun onDismissDialog() {
        clearDialogState()
        _uiState.update { it.copy(showDialog = false) }
    }

    private fun clearDialogState() {
        _uiState.update {
            it.copy(
                playlistToEdit = null,
                dialogPlaylistName = "",
                dialogSelectedSongIds = emptySet()
            )
        }
    }


    fun savePlaylist() {
        val currentState = _uiState.value
        if (currentState.dialogPlaylistName.isBlank()) {
            return
        }

        val selectedSongs = currentState.allSongs.filter { it.songId in currentState.dialogSelectedSongIds }

        viewModelScope.launch {
            if (currentState.playlistToEdit == null) {
                repository.insertPlaylist(currentState.dialogPlaylistName, selectedSongs)
            } else {
                val updatedPlaylist = currentState.playlistToEdit.playlist.copy(name = currentState.dialogPlaylistName)
                repository.updatePlaylist(updatedPlaylist, selectedSongs)
            }
        }
        onDismissDialog()
    }


    fun deletePlaylist(playlist: Playlist) = viewModelScope.launch {
        repository.deletePlaylist(playlist)
    }
}

class PlaylistViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlaylistViewModel::class.java)) {
            val db = AppDatabase.getDatabase(context)
            val repository = PlaylistRepository(db.playlistDao(), db.songDao())
            @Suppress("UNCHECKED_CAST")
            return PlaylistViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}