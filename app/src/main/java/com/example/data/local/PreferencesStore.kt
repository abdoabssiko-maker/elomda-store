package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "omda_prefs")

data class StoreIntegrationSettings(
    val supabaseUrl: String,
    val supabaseAnonKey: String,
    val whatsappNumber: String,
    val lastSyncIso: String,
    val isUsingDefaultPin: Boolean
) {
    val isSupabaseConfigured: Boolean
        get() = supabaseUrl.isNotBlank() && supabaseAnonKey.isNotBlank()
}

class PreferencesStore(private val context: Context) {
    private val keyPinHash = stringPreferencesKey("owner_pin_hash")
    private val keySupabaseUrl = stringPreferencesKey("supabase_url")
    private val keySupabaseKey = stringPreferencesKey("supabase_anon_key")
    private val keyWhatsApp = stringPreferencesKey("store_whatsapp_number")
    private val keyLastSync = stringPreferencesKey("last_sync_iso")

    private val defaultPinHash = sha256("1234")

    val settingsFlow: Flow<StoreIntegrationSettings> = context.dataStore.data.map { prefs ->
        val url = prefs[keySupabaseUrl]?.takeIf { it.isNotBlank() }
            ?: BuildConfig.SUPABASE_URL.takeIf { it.isNotBlank() && !it.startsWith("YOUR_") }.orEmpty()
        val key = prefs[keySupabaseKey]?.takeIf { it.isNotBlank() }
            ?: BuildConfig.SUPABASE_ANON_KEY.takeIf { it.isNotBlank() && !it.startsWith("YOUR_") }.orEmpty()
        val wa = prefs[keyWhatsApp]?.takeIf { it.isNotBlank() }
            ?: BuildConfig.STORE_WHATSAPP_NUMBER.takeIf { it.isNotBlank() && !it.startsWith("YOUR_") }.orEmpty()
        val storedHash = prefs[keyPinHash]
        StoreIntegrationSettings(
            supabaseUrl = url.trim().trimEnd('/'),
            supabaseAnonKey = key.trim(),
            whatsappNumber = wa.trim(),
            lastSyncIso = prefs[keyLastSync].orEmpty(),
            isUsingDefaultPin = storedHash == null || storedHash == defaultPinHash
        )
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.dataStore.data.first()
        val stored = prefs[keyPinHash] ?: defaultPinHash
        return sha256(pin.trim()) == stored
    }

    suspend fun updatePin(newPin: String) {
        context.dataStore.edit { prefs ->
            prefs[keyPinHash] = sha256(newPin.trim())
        }
    }

    suspend fun saveIntegrationSettings(
        supabaseUrl: String,
        supabaseAnonKey: String,
        whatsappNumber: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[keySupabaseUrl] = supabaseUrl.trim().trimEnd('/')
            prefs[keySupabaseKey] = supabaseAnonKey.trim()
            prefs[keyWhatsApp] = whatsappNumber.trim()
        }
    }

    suspend fun setLastSync(iso: String) {
        context.dataStore.edit { prefs ->
            prefs[keyLastSync] = iso
        }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
