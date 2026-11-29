package com.example.data.api.artist

import com.example.data.util.safeMutation
import com.example.graphql.GetFollowedArtistsQuery
import com.example.graphql.UnfollowArtistMutation
import com.example.graphql.FollowArtistMutation
import com.example.graphql.GetArtistFollowStateQuery
import com.apollographql.apollo.ApolloClient
import com.example.data.util.safeQuery
import com.example.graphql.GetArtistScreenDataQuery
import com.example.graphql.ListRecentHistoryQuery
class ArtistApiImpl(
    private val apolloClient: ApolloClient
) : ArtistApi {
    override suspend fun getArtistScreenData(artistId: String): Result<GetArtistScreenDataQuery.GetArtistScreenData> {
        return apolloClient.safeQuery(
            GetArtistScreenDataQuery(artistId)
        ) {
            it.getArtistScreenData
        }
    }

    override suspend fun isFollowing(artistId: String): Result<Boolean> =
        apolloClient.safeQuery(GetArtistFollowStateQuery(artistId)) { it.getArtistHeader?.isFollowed }

    override suspend fun followArtist(artistId: String): Result<Boolean> =
        apolloClient.safeMutation(FollowArtistMutation(artistId)) { it.followArtist }

    override suspend fun unfollowArtist(artistId: String): Result<Boolean> =
        apolloClient.safeMutation(UnfollowArtistMutation(artistId)) { it.unfollowArtist }

    override suspend fun getFollowedArtists(): Result<List<GetFollowedArtistsQuery.GetFollowedArtist>> =
        apolloClient.safeQuery(GetFollowedArtistsQuery()) { it.getFollowedArtists }
}
