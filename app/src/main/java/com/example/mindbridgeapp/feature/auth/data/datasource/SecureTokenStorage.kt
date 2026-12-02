package com.example.mindbridgeapp.feature.auth.data.datasource

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

data class SavedCredentials(
    val userId: String,
    val fullName: String,
    val email: String,
    val passwordSalt: String,
    val passwordHash: String
)

/**
 * Encrypts and persists authentication tokens and optional salted credentials
 * using Android Keystore (AES-GCM). Never stores raw passwords.
 */
@Singleton
open class SecureTokenStorage @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        const val OFFLINE_LOCAL_SESSION = "offline_local_session"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "mindbridge_auth_token_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private val KEY_ENCRYPTED_TOKEN = stringPreferencesKey("secure_encrypted_auth_token")
        private val KEY_ENCRYPTED_CREDENTIALS = stringPreferencesKey("secure_encrypted_credentials")
    }

    @Volatile
    private var cachedToken: String? = null

    open fun getTokenSync(): String? = cachedToken

    open fun updateCachedToken(token: String?) {
        cachedToken = token
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return keyGenerator.generateKey()
    }

    private fun encrypt(plaintext: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(ciphertext, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String? {
        val parts = encoded.split(":")
        if (parts.size != 2) return null
        return try {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    open suspend fun saveToken(token: String) {
        cachedToken = token
        val encoded = encrypt(token)
        dataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_TOKEN] = encoded
        }
    }

    open suspend fun getToken(): String? {
        val encoded = dataStore.data.first()[KEY_ENCRYPTED_TOKEN] ?: run {
            cachedToken = null
            return null
        }
        val token = decrypt(encoded)
        cachedToken = token
        return token
    }

    open suspend fun clearToken() {
        cachedToken = null
        dataStore.edit { prefs ->
            prefs.remove(KEY_ENCRYPTED_TOKEN)
        }
    }

    suspend fun saveCredentials(
        userId: String,
        fullName: String,
        email: String,
        password: String
    ) {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = CredentialHashHelper.toHex(saltBytes)
        val hash = CredentialHashHelper.hashPassword(password, saltBytes)
        val payload = JSONObject().apply {
            put("userId", userId)
            put("fullName", fullName)
            put("email", email.trim())
            put("salt", salt)
            put("hash", hash)
        }.toString()
        val encoded = encrypt(payload)
        dataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_CREDENTIALS] = encoded
        }
    }

    suspend fun getSavedCredentials(): SavedCredentials? {
        val encoded = dataStore.data.first()[KEY_ENCRYPTED_CREDENTIALS] ?: return null
        val json = decrypt(encoded) ?: return null
        return try {
            val obj = JSONObject(json)
            SavedCredentials(
                userId = obj.getString("userId"),
                fullName = obj.getString("fullName"),
                email = obj.getString("email"),
                passwordSalt = obj.getString("salt"),
                passwordHash = obj.getString("hash")
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun verifySavedPassword(email: String, password: String): SavedCredentials? {
        val saved = getSavedCredentials() ?: return null
        if (!saved.email.equals(email.trim(), ignoreCase = true)) return null
        return if (CredentialHashHelper.verifyPassword(password, saved.passwordSalt, saved.passwordHash)) {
            saved
        } else {
            null
        }
    }

    suspend fun clearSavedCredentials() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ENCRYPTED_CREDENTIALS)
        }
    }
}

internal object CredentialHashHelper {
    fun toHex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

    fun fromHex(hex: String): ByteArray {
        require(hex.length % 2 == 0)
        return ByteArray(hex.length / 2) { idx ->
            hex.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
        }
    }

    fun hashPassword(password: String, saltBytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltBytes)
        val hashed = digest.digest(password.toByteArray(Charsets.UTF_8))
        return toHex(hashed)
    }

    fun verifyPassword(password: String, saltHex: String, expectedHashHex: String): Boolean {
        return try {
            val saltBytes = fromHex(saltHex)
            val actualHash = hashPassword(password, saltBytes)
            MessageDigest.isEqual(
                actualHash.toByteArray(Charsets.UTF_8),
                expectedHashHex.toByteArray(Charsets.UTF_8)
            )
        } catch (_: Exception) {
            false
        }
    }
}
