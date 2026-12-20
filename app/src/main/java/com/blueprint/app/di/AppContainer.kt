@file:Suppress("DEPRECATION")

package com.blueprint.app.di

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.blueprint.app.data.AppDatabase
import com.blueprint.app.data.ProjectRepository

class SecureKeyStore(context: Context) {
    private val prefs: SharedPreferences = createEncryptedPrefs(context)

    fun saveApiKey(name: String, value: String) {
        prefs.edit().putString(name, value.trim()).apply()
    }

    fun getApiKey(name: String): String = prefs.getString(name, "").orEmpty()

    fun clearApiKey(name: String) {
        prefs.edit().remove(name).apply()
    }

    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context.applicationContext,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    companion object {
        private const val PREFS_FILE_NAME = "blueprint_secure_keys"
        const val KEY_GEMINI_API = "gemini_api_key"
        const val KEY_YOU_COM_API = "you_com_api_key"
    }
}

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    val projectRepository: ProjectRepository by lazy {
        ProjectRepository(
            projectDao = database.projectDao(),
            projectSpecDao = database.projectSpecDao(),
            artifactDao = database.artifactDao(),
            researchNoteDao = database.researchNoteDao(),
        )
    }

    val secureKeyStore: SecureKeyStore by lazy {
        SecureKeyStore(appContext)
    }
}
