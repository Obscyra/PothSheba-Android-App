package com.example.pothsheba.core.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.model.UserDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pothsheba_prefs")

enum class ThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}

enum class AppLanguage(val code: String, val nativeName: String) {
    ENGLISH("en", "English"),
    BENGALI("bn", "বাংলা");

    companion object {
        fun fromCode(value: String?): AppLanguage =
            entries.firstOrNull { it.code == value } ?: ENGLISH
    }
}

class SessionManager(
    private val context: Context,
    private val gson: Gson = Gson()
) {
    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER_JSON = stringPreferencesKey("cached_user_json")
        private val KEY_BASE_URL = stringPreferencesKey("server_base_url")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_APP_LANGUAGE = stringPreferencesKey("app_language")
        private val KEY_MAP_PRELOAD_ENABLED = booleanPreferencesKey("map_preload_enabled")
        private const val MAP_REPORTS_CACHE_FILE = "cached_map_reports.json"
    }

    @Volatile
    var currentToken: String? = null
        private set

    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_TOKEN]
    }

    val userFlow: Flow<UserDto?> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_USER_JSON] ?: return@map null
        runCatching { gson.fromJson(json, UserDto::class.java) }.getOrNull()
    }

    val baseUrlFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_BASE_URL] ?: ApiConfig.DEFAULT_BASE_URL
    }

    val themeModeFlow: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        ThemeMode.fromStorage(prefs[KEY_THEME_MODE])
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[KEY_APP_LANGUAGE])
    }

    val mapPreloadEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_MAP_PRELOAD_ENABLED] ?: true
    }

    suspend fun initialize() {
        val prefs = context.dataStore.data.first()
        currentToken = prefs[KEY_TOKEN]
        val savedUrl = prefs[KEY_BASE_URL]
        if (!savedUrl.isNullOrBlank()) {
            ApiConfig.updateBaseUrl(savedUrl)
        } else {
            ApiConfig.updateBaseUrl(ApiConfig.DEFAULT_BASE_URL)
        }
    }

    suspend fun isMapPreloadEnabled(): Boolean {
        val prefs = context.dataStore.data.first()
        return prefs[KEY_MAP_PRELOAD_ENABLED] ?: true
    }

    suspend fun saveMapPreloadEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_MAP_PRELOAD_ENABLED] = enabled
        }
    }

    suspend fun saveCachedMapReports(reports: List<ReportDto>) = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(context.filesDir, MAP_REPORTS_CACHE_FILE)
            file.writeText(gson.toJson(reports))
        }
    }

    suspend fun loadCachedMapReports(): List<ReportDto> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(context.filesDir, MAP_REPORTS_CACHE_FILE)
            if (!file.exists()) return@runCatching emptyList()
            val json = file.readText()
            if (json.isBlank()) return@runCatching emptyList()
            val listType = object : TypeToken<List<ReportDto>>() {}.type
            gson.fromJson<List<ReportDto>>(json, listType) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    suspend fun clearCachedMapReports() = withContext(Dispatchers.IO) {
        runCatching {
            File(context.filesDir, MAP_REPORTS_CACHE_FILE).delete()
        }
        Unit
    }

    suspend fun saveSession(token: String, user: UserDto) {
        currentToken = token
        val userJson = gson.toJson(user)
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_JSON] = userJson
        }
    }

    suspend fun updateCachedUser(user: UserDto) {
        val userJson = gson.toJson(user)
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_JSON] = userJson
        }
    }

    suspend fun clearSession() {
        currentToken = null
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER_JSON)
        }
        clearCachedMapReports()
    }

    suspend fun saveBaseUrl(url: String) {
        val normalized = ApiConfig.normalizeBaseUrl(url)
        ApiConfig.updateBaseUrl(normalized)
        ApiConfig.notifyBaseUrlApplied()
        context.dataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = normalized
        }
        clearCachedMapReports()
    }

    suspend fun resetBaseUrl() {
        ApiConfig.updateBaseUrl(ApiConfig.DEFAULT_BASE_URL)
        ApiConfig.notifyBaseUrlApplied()
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_BASE_URL)
        }
        clearCachedMapReports()
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.storageValue
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[KEY_APP_LANGUAGE] = language.code
        }
    }
}
