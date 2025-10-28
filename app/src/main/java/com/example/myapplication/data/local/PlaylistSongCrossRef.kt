package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.Index // Importe a anotação Index

@Entity(
    primaryKeys = ["playlistId", "songId"],
    indices = [Index(value = ["songId"])]
)
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: Long
)