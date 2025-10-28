package com.example.myapplication.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.Artist
import com.example.myapplication.data.repository.ArtistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArtistScreenUiState(
    val artistsList: List<Artist> = emptyList(),
    val showDialog: Boolean = false,
    val artistToEdit: Artist? = null,
    val dialogArtistName: String = "",
    val dialogArtistBio: String = ""
) {
    val dialogTitle: String
        get() = if (artistToEdit == null) "Adicionar Artista" else "Editar Artista"

    val confirmButtonText: String
        get() = if (artistToEdit == null) "Adicionar" else "Salvar"
}

class ArtistViewModel(private val repository: ArtistRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtistScreenUiState())
    val uiState: StateFlow<ArtistScreenUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.allArtists.collect { artists ->
                _uiState.update { currentState ->
                    currentState.copy(artistsList = artists)
                }
            }
        }
    }


    fun onArtistNameChange(newName: String) {
        _uiState.update { it.copy(dialogArtistName = newName) }
    }

    fun onArtistBioChange(newBio: String) {
        _uiState.update { it.copy(dialogArtistBio = newBio) }
    }

    fun onShowDialog() {
        _uiState.update { it.copy(showDialog = true) }
    }

    fun onDismissDialog() {
        clearDialogState()
        _uiState.update { it.copy(showDialog = false, artistToEdit = null) }
    }

    fun loadArtistForEditing(artist: Artist) {
        _uiState.update {
            it.copy(
                artistToEdit = artist,
                dialogArtistName = artist.name,
                dialogArtistBio = artist.bio,
                showDialog = true
            )
        }
    }

    private fun clearDialogState() {
        _uiState.update {
            it.copy(
                artistToEdit = null,
                dialogArtistName = "",
                dialogArtistBio = ""
            )
        }
    }

    fun saveArtist() {
        val currentState = _uiState.value
        if (currentState.dialogArtistName.isBlank()) {
            return
        }

        val artistToSave = currentState.artistToEdit?.copy(
            name = currentState.dialogArtistName,
            bio = currentState.dialogArtistBio
        ) ?: Artist(
            name = currentState.dialogArtistName,
            bio = currentState.dialogArtistBio
        )

        viewModelScope.launch {
            if (currentState.artistToEdit == null) {
                repository.insertArtist(artistToSave)
            } else {
                repository.updateArtist(artistToSave)
            }
        }
        onDismissDialog()
    }

    fun deleteArtist(artist: Artist) = viewModelScope.launch {
        repository.deleteArtist(artist)
    }
}

class ArtistViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArtistViewModel::class.java)) {
            val db = AppDatabase.getDatabase(context)
            val repository = ArtistRepository(db.artistDao())
            @Suppress("UNCHECKED_CAST")
            return ArtistViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}