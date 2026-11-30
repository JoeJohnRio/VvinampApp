package com.example.vvinamp.util

import com.example.data.BuildKonfig

// One random id per page load. Nothing is saved in the browser, so a reload counts as a new visit.
@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsFun(
    """(url, event, detail) => {
        if (!window.vvVisit) {
            const ref = new URLSearchParams(window.location.search).get('ref') || '';
            window.vvVisit = { id: crypto.randomUUID(), ref: ref };
        }
        const body = JSON.stringify({ visitId: window.vvVisit.id, ref: window.vvVisit.ref, event: event, detail: detail });
        try { navigator.sendBeacon(url, body); } catch (e) {}
    }"""
)
private external fun sendVisitEvent(url: String, event: String, detail: String)

actual fun trackVisit(event: String, detail: String) {
    sendVisitEvent(BuildKonfig.BASE_URL + "/v1/visit", event, detail)
}
