package `in`.theplantsprouts.plantspace.data.encryption

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * End-to-End Encryption Service using X3DH and AES-GCM
 * Manages encryption sessions and message crypto
 */
class EncryptionService(private val context: Context) {
    
    private val sessionPrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
            
        EncryptedSharedPreferences.create(
            context,
            "encryption_sessions",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    
    private val keyExchangeService = KeyExchangeService(context)
    private val secureRandom = SecureRandom()
    
    companion object {
        private const val AES_MODE = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH = 128 // bits
        private const val IV_LENGTH = 12 // bytes
    }
    
    init {
        // Initialize key exchange keys in background
        // We do not block here
    }
    
    /**
     * initialize global keys
     */
    suspend fun initialize() {
        keyExchangeService.initializeKeys()
    }
    
    /**
     * Check if a session exists for this conversation
     */
    fun hasSession(conversationId: String): Boolean {
        // Simple check if we have a key for this conversation
        // In a real Multi-Device world, we'd need sessions per-device-per-user
        return sessionPrefs.contains("session_$conversationId")
    }

    /**
     * Generate session for a new conversation (Sender side)
     */
    suspend fun establishSessionSender(
        conversationId: String,
        recipientBundle: KeyExchangeService.KeyBundle
    ): KeyExchangeService.HandshakeResult? = withContext(Dispatchers.IO) {
        val result = keyExchangeService.performKeyAgreementSender(recipientBundle)
        if (result != null) {
            saveSessionKey(conversationId, result.sharedSecret)
        }
        result
    }
    
    /**
     * Generate session from received message (Receiver side)
     */
    suspend fun establishSessionReceiver(
        conversationId: String,
        senderIdentityKey: String,
        senderEphemeralKey: String
    ): Boolean = withContext(Dispatchers.IO) {
        val sharedSecret = keyExchangeService.performKeyAgreementReceiver(senderIdentityKey, senderEphemeralKey)
        if (sharedSecret != null) {
            saveSessionKey(conversationId, sharedSecret)
            true
        } else {
            false
        }
    }
    
    /**
     * Encrypt a message using the session key
     * Returns: Base64(IV + CipherText)
     */
    suspend fun encryptMessage(
        plainText: String,
        conversationId: String
    ): String = withContext(Dispatchers.IO) {
        val sessionKey = getSessionKey(conversationId)
            ?: throw EncryptionException("No encryption session found for $conversationId")
            
        try {
            val keySpec = SecretKeySpec(sessionKey, "AES")
            val cipher = Cipher.getInstance(AES_MODE)
            
            // Generate random IV
            val iv = ByteArray(IV_LENGTH)
            secureRandom.nextBytes(iv)
            val ivSpec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)
            val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            
            // Combine IV and CipherText
            val combined = iv + cipherText
            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            throw EncryptionException("Encryption failed: ${e.message}")
        }
    }
    
    /**
     * Decrypt a message
     * Expected Input: Base64(IV + CipherText)
     */
    suspend fun decryptMessage(
        encryptedContent: String,
        conversationId: String
    ): String = withContext(Dispatchers.IO) {
        val sessionKey = getSessionKey(conversationId)
            ?: throw EncryptionException("No encryption session found for $conversationId")
            
        try {
            val combined = Base64.decode(encryptedContent, Base64.NO_WRAP)
            
            // Extract IV
            if (combined.size < IV_LENGTH) throw IllegalArgumentException("Invalid encrypted message format")
            val iv = combined.copyOfRange(0, IV_LENGTH)
            val cipherText = combined.copyOfRange(IV_LENGTH, combined.size)
            
            val keySpec = SecretKeySpec(sessionKey, "AES")
            val ivSpec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            val cipher = Cipher.getInstance(AES_MODE)
            
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
            val plainTextBytes = cipher.doFinal(cipherText)
            
            String(plainTextBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            // Don't crash app on decryption failure, just return raw or error
            throw EncryptionException("Decryption failed: ${e.message}")
        }
    }
    
    private fun saveSessionKey(conversationId: String, key: ByteArray) {
        val keyString = Base64.encodeToString(key, Base64.NO_WRAP)
        sessionPrefs.edit().putString("session_$conversationId", keyString).apply()
    }
    
    private fun getSessionKey(conversationId: String): ByteArray? {
        val keyString = sessionPrefs.getString("session_$conversationId", null) ?: return null
        return Base64.decode(keyString, Base64.NO_WRAP)
    }

    /**
     * Initializer wrapper to match previous interface if needed,
     * but now we rely on explicit session establishment.
     */
    suspend fun initializeConversation(conversationId: String): Boolean {
        // Legacy support or check if session exists
        return hasSession(conversationId)
    }

    // Proxy methods for KeyExchangeService if needed
    suspend fun getKeyBundle() = keyExchangeService.getKeyBundle()
    suspend fun rotateSignedPreKey() = keyExchangeService.rotateSignedPreKey()
    suspend fun replenishOneTimePreKeys() = keyExchangeService.replenishOneTimePreKeys()
    
    /**
     * Clear all encryption keys and sessions
     */
    fun clearKeys() {
        sessionPrefs.edit().clear().apply()
        keyExchangeService.clearKeys()
    }
}

class EncryptionException(message: String) : Exception(message)
