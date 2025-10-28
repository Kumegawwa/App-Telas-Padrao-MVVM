package com.example.myapplication.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.data.local.Artist
import com.example.myapplication.ui.viewmodel.ArtistViewModel
import com.example.myapplication.ui.viewmodel.ArtistViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistasCRUDScreen(
    navController: NavHostController,
    viewModel: ArtistViewModel = viewModel(factory = ArtistViewModelFactory(LocalContext.current))
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gerenciar Artistas", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF1E003D)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.onShowDialog()
                },
                containerColor = Color(0xFF6C1A9E)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Artista", tint = Color.White)
            }
        },
        containerColor = Color(0xFF131313)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.artistsList, key = { it.artistId }) { artist ->
                ArtistListItem(
                    artist = artist,
                    onEdit = {
                        viewModel.loadArtistForEditing(it)
                    },
                    onDelete = {
                        viewModel.deleteArtist(it)
                    }
                )
            }
        }

        if (uiState.showDialog) {
            ArtistDialog(
                dialogTitle = uiState.dialogTitle,
                confirmButtonText = uiState.confirmButtonText,
                artistName = uiState.dialogArtistName,
                artistBio = uiState.dialogArtistBio,
                onNameChange = viewModel::onArtistNameChange,
                onBioChange = viewModel::onArtistBioChange,
                onDismiss = viewModel::onDismissDialog,
                onConfirm = {
                    if (uiState.dialogArtistName.isNotBlank()) {
                        viewModel.saveArtist()
                    } else {
                        Toast.makeText(context, "O nome do artista não pode estar vazio.", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}

@Composable
fun ArtistListItem(artist: Artist, onEdit: (Artist) -> Unit, onDelete: (Artist) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF222222))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(artist.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (artist.bio.isNotBlank()) {
                    Text(artist.bio, color = Color.Gray, fontSize = 14.sp, maxLines = 3)
                }
            }
            IconButton(onClick = { onEdit(artist) }) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.White)
            }
            IconButton(onClick = { onDelete(artist) }) {
                Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = Color.Red)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistDialog(
    dialogTitle: String,
    confirmButtonText: String,
    artistName: String,
    artistBio: String,
    onNameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle, color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = artistName,
                    onValueChange = onNameChange,
                    label = { Text("Nome do Artista") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.Gray,
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = artistBio,
                    onValueChange = onBioChange,
                    label = { Text("Biografia (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.Gray,
                    )
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(confirmButtonText)
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancelar")
            }
        },
        containerColor = Color(0xFF222222)
    )
}