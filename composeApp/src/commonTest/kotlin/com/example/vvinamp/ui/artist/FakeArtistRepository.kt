package com.example.vvinamp.ui.artist

import com.example.domain.entity.artist.ArtistProfileDomain
import com.example.domain.entity.artist.ArtistScreenDomain
import com.example.domain.repository.ArtistRepository

class FakeArtistRepository : ArtistRepository {
    var resultToReturn: Result<ArtistScreenDomain> = Result.failure(Exception("Not configured"))
    var getArtistScreenDataCallCount: Int = 0
    var lastArtistId: String? = null

    // Follows kept in memory; set failFollowing to make following and unfollowing fail.
    val followed = mutableSetOf<String>()
    var failFollowing = false
    val setFollowingCalls = mutableListOf<Pair<String, Boolean>>()

    override suspend fun getArtistScreenData(artistId: String): Result<ArtistScreenDomain> {
        getArtistScreenDataCallCount++
        lastArtistId = artistId
        return resultToReturn
    }

    override suspend fun isFollowing(artistId: String): Result<Boolean> = Result.success(artistId in followed)

    override suspend fun setFollowing(artistId: String, follow: Boolean): Result<Unit> {
        setFollowingCalls += artistId to follow
        if (failFollowing) return Result.failure(Exception("offline"))
        if (follow) followed += artistId else followed -= artistId
        return Result.success(Unit)
    }

    override suspend fun getFollowedArtists(): Result<List<ArtistProfileDomain>> = Result.success(
        followed.map { ArtistProfileDomain(id = it, name = it, bio = null, profileImage = null, verified = false, monthlyListeners = 0) }
    )
}
