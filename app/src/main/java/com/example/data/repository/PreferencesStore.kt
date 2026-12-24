package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ugymDataStore by preferencesDataStore(name = "ugym_preferences")

class PreferencesStore(private val context: Context) {
  private val keyLanguage = stringPreferencesKey("language_code")
  private val keyPushEnabled = booleanPreferencesKey("push_enabled")
  private val keyDarkTheme = booleanPreferencesKey("dark_theme")
  private val keyAuthToken = stringPreferencesKey("auth_token")
  private val keyDeviceToken = stringPreferencesKey("device_token")
  private val keyAvatarUri = stringPreferencesKey("avatar_uri")
  private val keyProfileName = stringPreferencesKey("profile_name_override")
  private val keyProfilePhone = stringPreferencesKey("profile_phone_override")

  val languageFlow: Flow<AppLanguage> =
    context.ugymDataStore.data.map { prefs ->
      if (prefs[keyLanguage] == AppLanguage.TJ.code) AppLanguage.TJ else AppLanguage.RU
    }

  val pushEnabledFlow: Flow<Boolean> =
    context.ugymDataStore.data.map { prefs -> prefs[keyPushEnabled] ?: true }

  // Dark-first Figma uGym theme
  val darkThemeFlow: Flow<Boolean> =
    context.ugymDataStore.data.map { prefs -> prefs[keyDarkTheme] ?: true }

  val authTokenFlow: Flow<String?> =
    context.ugymDataStore.data.map { prefs -> prefs[keyAuthToken] }

  val deviceTokenFlow: Flow<String?> =
    context.ugymDataStore.data.map { prefs -> prefs[keyDeviceToken] }

  val avatarUriFlow: Flow<String?> =
    context.ugymDataStore.data.map { prefs -> prefs[keyAvatarUri] }

  val profileNameFlow: Flow<String?> =
    context.ugymDataStore.data.map { prefs -> prefs[keyProfileName] }

  val profilePhoneFlow: Flow<String?> =
    context.ugymDataStore.data.map { prefs -> prefs[keyProfilePhone] }

  suspend fun setLanguage(language: AppLanguage) {
    context.ugymDataStore.edit { it[keyLanguage] = language.code }
  }

  suspend fun setPushEnabled(enabled: Boolean) {
    context.ugymDataStore.edit { it[keyPushEnabled] = enabled }
  }

  suspend fun setDarkTheme(enabled: Boolean) {
    context.ugymDataStore.edit { it[keyDarkTheme] = enabled }
  }

  suspend fun setAuthToken(token: String?) {
    context.ugymDataStore.edit {
      if (token == null) it.remove(keyAuthToken) else it[keyAuthToken] = token
    }
  }

  suspend fun setDeviceToken(token: String?) {
    context.ugymDataStore.edit {
      if (token == null) it.remove(keyDeviceToken) else it[keyDeviceToken] = token
    }
  }

  suspend fun setAvatarUri(uri: String?) {
    context.ugymDataStore.edit {
      if (uri == null) it.remove(keyAvatarUri) else it[keyAvatarUri] = uri
    }
  }

  suspend fun setProfileOverride(name: String?, phone: String?) {
    context.ugymDataStore.edit {
      if (name == null) it.remove(keyProfileName) else it[keyProfileName] = name
      if (phone == null) it.remove(keyProfilePhone) else it[keyProfilePhone] = phone
    }
  }
}
