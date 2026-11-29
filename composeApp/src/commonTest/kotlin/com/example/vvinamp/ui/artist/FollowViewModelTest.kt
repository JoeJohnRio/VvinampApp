package com.example.vvinamp.ui.artist

import com.example.domain.usecase.ArtistUseCase
import com.example.domain.usecase.GetArtistScreenDataUseCase
import com.example.vvinamp.ui.home.artist.FollowViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FollowViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeArtistRepository
    private lateinit var viewModel: FollowViewModel
    private val messages = mutableListOf<String>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeArtistRepository()
        viewModel = FollowViewModel(ArtistUseCase(GetArtistScreenDataUseCase(repository), repository)) { messages += it }
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `toggle follows straight away and saves`() = runTest(testDispatcher) {
        viewModel.toggle("a1")
        assertEquals(true, viewModel.following.value["a1"])

        advanceUntilIdle()
        assertTrue("a1" in repository.followed)
        assertEquals(listOf("a1"), viewModel.followedArtists.value?.map { it.id })
    }

    @Test
    fun `toggle again unfollows`() = runTest(testDispatcher) {
        viewModel.setKnown("a1", isFollowed = true)
        repository.followed += "a1"

        viewModel.toggle("a1")
        advanceUntilIdle()

        assertEquals(false, viewModel.following.value["a1"])
        assertFalse("a1" in repository.followed)
    }

    @Test
    fun `a failed save switches back`() = runTest(testDispatcher) {
        repository.failFollowing = true

        viewModel.toggle("a1")
        assertEquals(true, viewModel.following.value["a1"])

        advanceUntilIdle()
        assertEquals(false, viewModel.following.value["a1"])
        assertEquals(listOf("Couldn't follow, try again"), messages)
    }

    @Test
    fun `taps while saving are ignored`() = runTest(testDispatcher) {
        viewModel.toggle("a1")
        viewModel.toggle("a1")
        advanceUntilIdle()

        assertEquals(listOf("a1" to true), repository.setFollowingCalls)
        assertEquals(true, viewModel.following.value["a1"])
    }

    @Test
    fun `load reads the follow state`() = runTest(testDispatcher) {
        repository.followed += "a2"

        viewModel.load("a2")
        advanceUntilIdle()

        assertEquals(true, viewModel.following.value["a2"])
    }
}
