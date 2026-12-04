package com.example.vvinamp.ui.theme

import com.example.vvinamp.util.AppSettings

class FakeAppSettings : AppSettings {
    val values = mutableMapOf<String, Any>()

    override fun putString(key: String, value: String) { values[key] = value }
    override fun getString(key: String, defaultValue: String) = values[key] as? String ?: defaultValue
    override fun putBoolean(key: String, value: Boolean) { values[key] = value }
    override fun getBoolean(key: String, defaultValue: Boolean) = values[key] as? Boolean ?: defaultValue
    override fun putInt(key: String, value: Int) { values[key] = value }
    override fun getInt(key: String, defaultValue: Int) = values[key] as? Int ?: defaultValue
    override fun remove(key: String) { values.remove(key) }
    override fun clear() { values.clear() }
}
