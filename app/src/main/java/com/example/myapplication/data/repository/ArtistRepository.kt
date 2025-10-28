package com.example.myapplication.data.repository

import com.example.myapplication.data.local.Artist
import com.example.myapplication.data.local.ArtistDao
import kotlinx.coroutines.flow.Flow

class ArtistRepository(private val artistDao: ArtistDao) {

    val allArtists: Flow<List<Artist>> = artistDao.getAllArtists()

    suspend fun insertArtist(artist: Artist) {
        artistDao.insertArtist(artist)
    }

    suspend fun updateArtist(artist: Artist) {
        artistDao.updateArtist(artist)
    }

    suspend fun deleteArtist(artist: Artist) {
        artistDao.deleteArtist(artist)
    }
}