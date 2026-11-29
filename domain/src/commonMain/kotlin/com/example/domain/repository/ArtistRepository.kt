package com.example.domain.repository

import com.example.domain.entity.artist.ArtistProfileDomain
import com.example.domain.entity.artist.ArtistScreenDomain

interface ArtistRepository {
    suspend fun getArtistScreenData(artistId: String): Result<ArtistScreenDomain>
    suspend fun isFollowing(artistId: String): Result<Boolean>
    suspend fun setFollowing(artistId: String, follow: Boolean): Result<Unit>
    suspend fun getFollowedArtists(): Result<List<ArtistProfileDomain>>
}