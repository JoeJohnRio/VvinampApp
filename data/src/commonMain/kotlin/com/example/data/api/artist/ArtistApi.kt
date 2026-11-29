package com.example.data.api.artist

import com.example.graphql.GetFollowedArtistsQuery
import com.example.graphql.GetArtistScreenDataQuery

interface ArtistApi {
    suspend fun getArtistScreenData(artistId: String): Result<GetArtistScreenDataQuery.GetArtistScreenData>
    suspend fun isFollowing(artistId: String): Result<Boolean>
    suspend fun followArtist(artistId: String): Result<Boolean>
    suspend fun unfollowArtist(artistId: String): Result<Boolean>
    suspend fun getFollowedArtists(): Result<List<GetFollowedArtistsQuery.GetFollowedArtist>>
}