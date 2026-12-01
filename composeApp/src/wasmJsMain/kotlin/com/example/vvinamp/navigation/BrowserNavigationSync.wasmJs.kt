package com.example.vvinamp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey
import com.example.vvinamp.navigation.graph.BottomNavDestination
import kotlinx.browser.window
import org.w3c.dom.events.Event

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsFun(
    """(url) => {
        window.history.pushState(null, '', url);
    }"""
)
private external fun pushBrowserHistory(url: String)

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsFun(
    """(url) => {
        window.history.replaceState(null, '', url);
    }"""
)
private external fun replaceBrowserHistory(url: String)

// The URL keeps the item id for screens that need one, so a reload can reopen the same screen.
private fun NavKey.toUrl(): String = when (this) {
    BottomNavDestination.Home -> window.location.pathname
    is BottomNavDestination.PlaylistDetail -> "#playlist/$id"
    is BottomNavDestination.PlaylistEdit -> "#playlist/$id"
    is BottomNavDestination.Album -> "#album/$albumId"
    is BottomNavDestination.Artist -> "#artist/$artistId"
    else -> "#${this::class.simpleName ?: "view"}"
}

// shortcut: only the screens that make sense to land on are restored; anything else opens Home.
private fun routeFromHash(hash: String): NavKey? {
    val parts = hash.removePrefix("#").split("/", limit = 2)
    // A copied share can carry its text after the link ("…#album/<id> Marry Me by …"), which the
    // address bar keeps as %20…, so the id ends at the first space.
    val id = parts.getOrNull(1)?.replace("%20", " ")?.substringBefore(' ')?.takeIf { it.isNotBlank() }
    return when (parts[0]) {
        "playlist" -> id?.let { BottomNavDestination.PlaylistDetail(it) }
        "album" -> id?.let { BottomNavDestination.Album(it) }
        "artist" -> id?.let { BottomNavDestination.Artist(it) }
        "Search" -> BottomNavDestination.Search
        "Library" -> BottomNavDestination.Library
        else -> null
    }
}

@Composable
actual fun BindBrowserNavigation(
    navigator: Navigator,
    navigationState: NavigationState,
    signInFlow: Boolean
) {
    var previousDepth by remember { mutableIntStateOf(1) }
    // Read before the effects below rewrite the URL.
    val hashOnLoad = remember { window.location.hash }

    // 1. Listen for browser back / forward / swipe-back
    DisposableEffect(navigator, navigationState) {
        val handlePopState = { _: Event ->
            val currentStack = navigationState.backStacks[navigationState.topLevelRoute]
            val canGoBack = (currentStack != null && currentStack.size > 1) ||
                    (navigationState.topLevelRoute != navigationState.startRoute)

            if (canGoBack) {
                navigator.goBack()
            }
        }

        window.addEventListener("popstate", handlePopState)
        onDispose {
            window.removeEventListener("popstate", handlePopState)
        }
    }

    // 2. Track stack changes to push browser history entries
    val currentStack = navigationState.backStacks[navigationState.topLevelRoute]
    val currentRoute = currentStack?.lastOrNull() ?: navigationState.topLevelRoute
    val currentDepth = (currentStack?.size ?: 1) + if (navigationState.topLevelRoute != navigationState.startRoute) 1 else 0

    // Going deeper adds a history entry; any other move just updates the URL so it never goes stale.
    LaunchedEffect(currentRoute, currentDepth) {
        val url = if (signInFlow) {
            val link = routeFromHash(window.location.hash)
            val isSharedLink = link is BottomNavDestination.PlaylistDetail || link is BottomNavDestination.Album || link is BottomNavDestination.Artist
            if (isSharedLink) window.location.hash else window.location.pathname
        } else {
            currentRoute.toUrl()
        }
        if (currentDepth > previousDepth) {
            pushBrowserHistory(url)
        } else {
            replaceBrowserHistory(url)
        }
        previousDepth = currentDepth
    }

    // 3. After a reload, reopen the screen the URL points to.
    LaunchedEffect(Unit) {
        if (!signInFlow) routeFromHash(hashOnLoad)?.let { navigator.navigate(it) }
    }

    // 4. A link pasted into the open tab, such as a shared one, changes only the hash. The app's own URL
    //    updates go through pushState and replaceState, which don't fire this event.
    DisposableEffect(navigator) {
        if (signInFlow) return@DisposableEffect onDispose { }
        val handleHashChange: (Event) -> Unit = {
            routeFromHash(window.location.hash)?.let { navigator.navigate(it) }
        }
        window.addEventListener("hashchange", handleHashChange)
        onDispose { window.removeEventListener("hashchange", handleHashChange) }
    }
}
