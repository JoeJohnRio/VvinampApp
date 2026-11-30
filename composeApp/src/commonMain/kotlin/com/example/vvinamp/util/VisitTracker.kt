package com.example.vvinamp.util

/**
 * Records what a web visitor does (see the backend's /v1/visit), so the owner can tell which shared link was opened
 * and from which city. Does nothing on Android and iOS.
 */
expect fun trackVisit(event: String, detail: String = "")
