package com.example.vvinamp.ui.main.player

import androidx.paging.PagingData
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import app.cash.turbine.test
import com.example.domain.entity.playlist.PlaylistMinimal
import com.example.domain.entity.playlist.playlistMinimalListDummy
import com.example.domain.entity.song.trackDummy
import com.example.domain.usecase.AlbumUseCase
import com.example.domain.usecase.GetAlbum
import com.example.vvinamp.ui.album.FakeAlbumRepository
import com.example.vvinamp.ui.playlist.FakePlaylistRepository
import com.example.vvinamp.ui.playlist.buildPlaylistUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class AddToPlaylistViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakePlaylistRepository: FakePlaylistRepository
    private lateinit var viewModel: AddToPlaylistViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakePlaylistRepository = FakePlaylistRepository()
        val albumUseCase = AlbumUseCase(GetAlbum(FakeAlbumRepository()))
        viewModel = AddToPlaylistViewModel(buildPlaylistUseCase(fakePlaylistRepository), albumUseCase)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `clear closes open item and reloads myPlaylists for the next account`() = runTest(testDispatcher) {
        fakePlaylistRepository.myPlaylistsFlow = flowOf(PagingData.from(playlistMinimalListDummy.take(2)))
        viewModel.open(trackDummy.first())

        viewModel.myPlaylists.test {
            awaitItem()
            assertEquals(1, fakePlaylistRepository.getMyPlaylistsCallCount)

            viewModel.clear()
            assertNull(viewModel.track.value)
            assertNull(viewModel.album.value)

            awaitItem()
            assertEquals(2, fakePlaylistRepository.getMyPlaylistsCallCount)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `myPlaylists filters out deleted playlist ids`() = runTest(testDispatcher) {
        fakePlaylistRepository.myPlaylistsFlow = flowOf(PagingData.from(playlistMinimalListDummy.take(2)))
        val presenter = object : PagingDataPresenter<PlaylistMinimal>(testDispatcher) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<PlaylistMinimal>) {}
        }

        viewModel.myPlaylists.test {
            presenter.collectFrom(awaitItem())
            assertEquals(listOf("pl-001", "pl-002"), presenter.snapshot().items.map { it.id })

            fakePlaylistRepository.deletedPlaylistIds.value = setOf("pl-001")
            presenter.collectFrom(awaitItem())
            assertEquals(listOf("pl-002"), presenter.snapshot().items.map { it.id })

            cancelAndIgnoreRemainingEvents()
        }
    }
}
