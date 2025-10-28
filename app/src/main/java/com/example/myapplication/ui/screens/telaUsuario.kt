package com.example.myapplication.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.data.local.*
import com.example.myapplication.ui.viewmodel.PlaylistViewModel
import com.example.myapplication.ui.viewmodel.PlaylistViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilUsuarioTela(
    navController: NavHostController,
    viewModel: PlaylistViewModel = viewModel(factory = PlaylistViewModelFactory(LocalContext.current))
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(Color(0xFF1E003D), Color(0xFF131313))))
    ) {
        Scaffold(
            topBar = { SubScreenTopBar(navController = navController, "Meu Perfil") },
            bottomBar = { AppBottomBar() },
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .background(Color(0xFF131313).copy(alpha = 0.25f), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountCircle, "Avatar", tint = Color.LightGray, modifier = Modifier.size(100.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Lucas K", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("@kumegawa_lucas", color = Color.LightGray, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        EstatisticaItem("12", "Playlists") // TODO: Tornar dinâmico se necessário
                        EstatisticaItem("142", "Seguidores")
                        EstatisticaItem("89", "Seguindo")
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = "Playlists Públicas",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    CreatePlaylistItem {
                        viewModel.onShowCreateDialog()
                    }
                }

                items(uiState.playlists, key = { it.playlist.playlistId }) { playlistWithSongs ->
                    PlaylistItemUsuario(
                        playlistWithSongs = playlistWithSongs,
                        onEdit = {
                            viewModel.onShowEditDialog(it)
                        },
                        onDelete = {
                            viewModel.deletePlaylist(it.playlist)
                        }
                    )
                }
            }
        }
    }

    if (uiState.showDialog) {
        CreatePlaylistDialog(
            dialogTitle = uiState.dialogTitle,
            confirmButtonText = uiState.confirmButtonText,
            playlistName = uiState.dialogPlaylistName,
            allSongs = uiState.allSongs,
            selectedSongIds = uiState.dialogSelectedSongIds,
            onNameChange = viewModel::onPlaylistNameChange,
            onSongSelectionChange = viewModel::onSongSelectionChange,
            onDismiss = viewModel::onDismissDialog,
            onConfirm = {
                if (uiState.dialogPlaylistName.isNotBlank()) {
                    viewModel.savePlaylist()
                } else {
                    Toast.makeText(context, "O nome da playlist não pode estar vazio.", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePlaylistDialog(
    // Recebe todo o estado e callbacks como parâmetros
    dialogTitle: String,
    confirmButtonText: String,
    playlistName: String,
    allSongs: List<Song>,
    selectedSongIds: Set<Long>,
    onNameChange: (String) -> Unit,
    onSongSelectionChange: (Song, Boolean) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle, color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = onNameChange,
                    label = { Text("Nome da Playlist") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.Gray,
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text("Selecione as músicas:", color = Color.LightGray)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(allSongs, key = { it.songId }) { song ->
                        val isSelected = song.songId in selectedSongIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSongSelectionChange(song, !isSelected)
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { isChecked ->
                                    onSongSelectionChange(song, isChecked)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(song.title, color = Color.White)
                        }
                    }
                }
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

@Composable
fun EstatisticaItem(numero: String, rotulo: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(numero, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(rotulo, color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun CreatePlaylistItem(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .border(2.dp, Color.Transparent, shape = RoundedCornerShape(12.dp))
                .background(Color.DarkGray, shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Criar Playlist", tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Criar playlist", color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
fun PlaylistItemUsuario(
    playlistWithSongs: PlaylistWithSongs,
    onEdit: (PlaylistWithSongs) -> Unit,
    onDelete: (PlaylistWithSongs) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .border(2.dp, Color.Transparent, shape = RoundedCornerShape(12.dp))
                .background(Color(0xFF6C1A9E), shape = RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // TODO: Usar uma imagem real ou um ícone mais representativo se possível
            Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = playlistWithSongs.playlist.name, color = Color.White, fontSize = 16.sp)
            Text(text = "${playlistWithSongs.songs.size} músicas", color = Color.Gray, fontSize = 12.sp)
        }
        IconButton(onClick = { onEdit(playlistWithSongs) }) {
            Icon(Icons.Default.Edit, "Editar", tint = Color.White)
        }
        IconButton(onClick = { onDelete(playlistWithSongs) }) {
            Icon(Icons.Default.Delete, "Apagar", tint = Color.White)
        }
    }
}