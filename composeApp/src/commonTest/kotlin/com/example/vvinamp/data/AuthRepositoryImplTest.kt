package com.example.vvinamp.data

import com.example.data.api.auth.AuthApi
import com.example.data.db.playback.RecentPlaybackDao
import com.example.data.entities.RecentPlaybackEntity
import com.example.data.repository.auth.AuthRepositoryImpl
import com.example.data.repository.auth.AuthStore
import com.example.domain.entity.AuthSession
import com.example.domain.entity.user.User
import com.example.graphql.GetCurrentUserDetailQuery
import com.example.graphql.LoginQuery
import com.example.graphql.RegisterMutation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AuthRepositoryImplTest {

    @Test
    fun `logout clears saved playback before auth session`() = runTest {
        val calls = mutableListOf<String>()
        val authStore = object : AuthStore {
            override suspend fun getAccessToken(): String? = null
            override suspend fun getRefreshToken(): String? = null
            override suspend fun getExpiresAt(): String? = null
            override suspend fun clear() {
                calls += "authStore.clear"
            }
            override fun getSession(): Flow<AuthSession?> = MutableStateFlow(null)
            override suspend fun saveTokens(access: String, refresh: String?, expiresAt: String) {}
            override suspend fun saveUser(userId: String, username: String, email: String, profilePicture: String?) {}
        }
        val playbackDao = object : RecentPlaybackDao {
            override suspend fun saveCurrentTrack(track: RecentPlaybackEntity) {}
            override fun getCurrentTrackFlow(): Flow<RecentPlaybackEntity?> = MutableStateFlow(null)
            override suspend fun getCurrentTrack(): RecentPlaybackEntity? = null
            override suspend fun clear() {
                calls += "recentPlaybackDao.clear"
            }
        }
        val authApi = object : AuthApi {
            override suspend fun register(user: User): Result<RegisterMutation.Register> =
                Result.failure(NotImplementedError())
            override suspend fun login(email: String, password: String): Result<LoginQuery.Login> =
                Result.failure(NotImplementedError())
            override suspend fun getCurrentUserDetail(): Result<GetCurrentUserDetailQuery.GetCurrentUserDetail> =
                Result.failure(NotImplementedError())
        }

        AuthRepositoryImpl(authApi, authStore, playbackDao).logout()

        assertEquals(listOf("recentPlaybackDao.clear", "authStore.clear"), calls)
    }
}
