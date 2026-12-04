@file:JvmName("AndroidViewModelModuleKt")
package com.example.vvinamp.di

import com.example.vvinamp.ui.home.artist.FollowViewModel
import com.example.vvinamp.ui.main.player.AddToPlaylistViewModel
import com.example.vvinamp.ui.auth.viewmodel.AuthViewModel
import com.example.vvinamp.ui.home.HomeViewModel
import com.example.vvinamp.ui.home.album.AlbumViewModel
import com.example.vvinamp.ui.home.artist.ArtistViewModel
import com.example.vvinamp.ui.home.library.LibraryViewModel
import com.example.vvinamp.ui.home.library.createplaylist.CreatePlaylistViewModel
import com.example.vvinamp.ui.home.library.detailplaylist.PlaylistViewModel
import com.example.vvinamp.ui.home.library.detailplaylist.editplaylist.PlaylistEditViewModel
import com.example.vvinamp.ui.main.MainViewModel
import com.example.vvinamp.ui.search.SearchViewModel
import com.example.vvinamp.ui.settings.SettingsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import com.example.vvinamp.ui.main.playback.PlaybackUiEvent
import com.example.vvinamp.ui.main.playback.PlaybackViewModel
import org.koin.dsl.module
import kotlin.jvm.JvmName
import com.example.vvinamp.ui.theme.ThemeSettings
import org.koin.core.qualifier.named

val commonViewModelModule = module {
    viewModelOf(::AuthViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::AlbumViewModel)
    viewModelOf(::ArtistViewModel)
    viewModelOf(::LibraryViewModel)
    viewModelOf(::CreatePlaylistViewModel)
    viewModelOf(::PlaylistViewModel)
    viewModelOf(::PlaylistEditViewModel)
    viewModelOf(::MainViewModel)
    // One instance app-wide, like the player's, so any screen can open the picker MainScreenContainer shows.
    singleOf(::AddToPlaylistViewModel)
    single { FollowViewModel(get()) }
    viewModelOf(::SearchViewModel)
    single { ThemeSettings(get(named("AppSettings"))) }
    viewModel {
        SettingsViewModel(get(), get()) {
            get<PlaybackViewModel>().onEvent(PlaybackUiEvent.SignedOut)
            get<FollowViewModel>().clear()
            get<AddToPlaylistViewModel>().clear()
        }
    }
}
