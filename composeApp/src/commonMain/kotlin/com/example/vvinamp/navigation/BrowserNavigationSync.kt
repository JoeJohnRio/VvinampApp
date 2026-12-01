package com.example.vvinamp.navigation

import androidx.compose.runtime.Composable

// [signInFlow]: the sign-in screens get browser Back too, but the URL only keeps a shared link
// (opened after Try as Guest), never a stale screen name like #Settings.
@Composable
expect fun BindBrowserNavigation(
    navigator: Navigator,
    navigationState: NavigationState,
    signInFlow: Boolean = false
)
