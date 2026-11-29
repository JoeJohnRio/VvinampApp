package com.example.data.repository.artist

import com.example.domain.entity.artist.ArtistProfileDomain
import com.example.data.api.artist.ArtistApi
import com.example.data.api.artist.toDomain
import com.example.domain.entity.artist.ArtistScreenDomain
import com.example.domain.repository.ArtistRepository
class ArtistRepositoryImpl(
    private val artistApi: ArtistApi
): ArtistRepository {
    override suspend fun getArtistScreenData(artistId: String): Result<ArtistScreenDomain> {
        return artistApi.getArtistScreenData(artistId).map {
            it.toDomain()
        }
    }

    override suspend fun isFollowing(artistId: String): Result<Boolean> = artistApi.isFollowing(artistId)

    override suspend fun setFollowing(artistId: String, follow: Boolean): Result<Unit> =
        (if (follow) artistApi.followArtist(artistId) else artistApi.unfollowArtist(artistId)).map { }

    override suspend fun getFollowedArtists(): Result<List<ArtistProfileDomain>> =
        artistApi.getFollowedArtists().map { list -> list.map { it.toDomain() } }
}
