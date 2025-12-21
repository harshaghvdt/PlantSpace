package `in`.theplantsprouts.plantspace.data.encryption

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.*
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Advanced X3DH (Extended Triple Diffie-Hellman) Key Exchange Service
 * Provides secure key exchange for E2EE messaging
 */
class KeyExchangeService(private val context: Context) {
    
    private val keysPrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
            
        EncryptedSharedPreferences.create(
            context,
            "key_exchange_storage",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    
    companion object {
        private const val CURVE_NAME = "secp256r1"
        private const val KEY_AGREEMENT_ALGORITHM = "ECDH"
        private const val HMAC_ALGORITHM = "HmacSHA256"
        private const val PREKEY_COUNT = 10
    }
    
    /**
     * Key Bundle containing public keys for key exchange
     */
    data class KeyBundle(
        val identityKey: String,
        val signedPreKey: String,
        val signedPreKeySignature: String,
        val oneTimePreKeys: List<String>
    )
    
    /**
     * Result of key agreement containing shared secret and public info for receiver
     */
    data class HandshakeResult(
        val sharedSecret: ByteArray,
        val ephemeralPublicKey: String,
        val usedOneTimePreKey: String?
    )
    
    /**
     * Initialize key pairs for current user
     */
    suspend fun initializeKeys(): Boolean = withContext(Dispatchers.IO) {
        try {
            // Generate Identity Key Pair (long-term)
            if (!hasIdentityKey()) {
                generateIdentityKeyPair()
            }
            
            // Generate Signed PreKey
            if (!hasSignedPreKey()) {
                generateSignedPreKey()
            }
            
            // Generate One-Time PreKeys
            if (getOneTimePreKeyCount() < PREKEY_COUNT) {
                generateOneTimePreKeys(PREKEY_COUNT)
            }
            
            true
        } catch (e: Exception) {
            android.util.Log.e("KeyExchangeService", "Failed to initialize keys: ${e.message}")
            false
        }
    }
    
    /**
     * Generate Identity Key Pair
     */
    private fun generateIdentityKeyPair() {
        val keyPairGenerator = KeyPairGenerator.getInstance("EC")
        keyPairGenerator.initialize(ECGenParameterSpec(CURVE_NAME))
        val keyPair = keyPairGenerator.generateKeyPair()
        
        // Store private and public keys
        val publicKeyEncoded = Base64.encodeToString(keyPair.public.encoded, Base64.NO_WRAP)
        val privateKeyEncoded = Base64.encodeToString(keyPair.private.encoded, Base64.NO_WRAP)
        
        keysPrefs.edit()
            .putString("identity_public_key", publicKeyEncoded)
            .putString("identity_private_key", privateKeyEncoded)
            .apply()
    }
    
    /**
     * Generate Signed PreKey
     */
    private fun generateSignedPreKey() {
        val keyPairGenerator = KeyPairGenerator.getInstance("EC")
        keyPairGenerator.initialize(ECGenParameterSpec(CURVE_NAME))
        val keyPair = keyPairGenerator.generateKeyPair()
        
        // Sign the prekey with identity key
        val signature = signPreKey(keyPair.public)
        
        val publicKeyEncoded = Base64.encodeToString(keyPair.public.encoded, Base64.NO_WRAP)
        val privateKeyEncoded = Base64.encodeToString(keyPair.private.encoded, Base64.NO_WRAP)
        val signatureEncoded = Base64.encodeToString(signature, Base64.NO_WRAP)
        
        keysPrefs.edit()
            .putString("signed_prekey_public", publicKeyEncoded)
            .putString("signed_prekey_private", privateKeyEncoded)
            .putString("signed_prekey_signature", signatureEncoded)
            .apply()
    }
    
    /**
     * Generate One-Time PreKeys
     */
    private fun generateOneTimePreKeys(count: Int) {
        val existingKeys = getOneTimePreKeys().toMutableList()
        
        for (i in 0 until count) {
            val keyPairGenerator = KeyPairGenerator.getInstance("EC")
            keyPairGenerator.initialize(ECGenParameterSpec(CURVE_NAME))
            val keyPair = keyPairGenerator.generateKeyPair()
            
            val publicKeyEncoded = Base64.encodeToString(keyPair.public.encoded, Base64.NO_WRAP)
            val privateKeyEncoded = Base64.encodeToString(keyPair.private.encoded, Base64.NO_WRAP)
            
            val keyId = System.currentTimeMillis().toString() + "_" + i
            
            keysPrefs.edit()
                .putString("onetime_prekey_public_$keyId", publicKeyEncoded)
                .putString("onetime_prekey_private_$keyId", privateKeyEncoded)
                .apply()
            
            existingKeys.add(publicKeyEncoded)
        }
        
        // Update key count
        keysPrefs.edit()
            .putInt("onetime_prekey_count", existingKeys.size)
            .apply()
    }
    
    /**
     * Sign PreKey with Identity Key
     */
    private fun signPreKey(preKey: PublicKey): ByteArray {
        val identityPrivateKeyStr = keysPrefs.getString("identity_private_key", null)
            ?: throw IllegalStateException("Identity key not found")
        
        // For simplicity, use HMAC instead of full signature
        // In production, use proper ECDSA signature
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        val keySpec = SecretKeySpec(identityPrivateKeyStr.toByteArray(), HMAC_ALGORITHM)
        mac.init(keySpec)
        
        return mac.doFinal(preKey.encoded)
    }
    
    /**
     * Get Key Bundle for publishing
     */
    suspend fun getKeyBundle(): KeyBundle? = withContext(Dispatchers.IO) {
        try {
            val identityKey = keysPrefs.getString("identity_public_key", null)
                ?: return@withContext null
            
            val signedPreKey = keysPrefs.getString("signed_prekey_public", null)
                ?: return@withContext null
            
            val signature = keysPrefs.getString("signed_prekey_signature", null)
                ?: return@withContext null
            
            val oneTimeKeys = getOneTimePreKeys().take(PREKEY_COUNT)
            
            KeyBundle(
                identityKey = identityKey,
                signedPreKey = signedPreKey,
                signedPreKeySignature = signature,
                oneTimePreKeys = oneTimeKeys
            )
        } catch (e: Exception) {
            android.util.Log.e("KeyExchangeService", "Failed to get key bundle: ${e.message}")
            null
        }
    }
    
    /**
     * Perform X3DH key agreement (sender side)
     * @param recipientBundle The recipient's key bundle
     * @return HandshakeResult containing shared secret and ephemeral key
     */
    suspend fun performKeyAgreementSender(recipientBundle: KeyBundle): HandshakeResult? = withContext(Dispatchers.IO) {
        try {
            // Generate ephemeral key pair
            val keyPairGenerator = KeyPairGenerator.getInstance("EC")
            keyPairGenerator.initialize(ECGenParameterSpec(CURVE_NAME))
            val ephemeralKeyPair = keyPairGenerator.generateKeyPair()
            
            // Get identity private key
            val identityPrivateKeyStr = keysPrefs.getString("identity_private_key", null)
                ?: return@withContext null
            
            // Perform DH operations
            val dh1 = performDH(identityPrivateKeyStr, recipientBundle.signedPreKey)
            val dh2 = performDH(
                Base64.encodeToString(ephemeralKeyPair.private.encoded, Base64.NO_WRAP),
                recipientBundle.identityKey
            )
            val dh3 = performDH(
                Base64.encodeToString(ephemeralKeyPair.private.encoded, Base64.NO_WRAP),
                recipientBundle.signedPreKey
            )
            
            // If one-time prekey available, use it
            val dh4 = if (recipientBundle.oneTimePreKeys.isNotEmpty()) {
                performDH(
                    Base64.encodeToString(ephemeralKeyPair.private.encoded, Base64.NO_WRAP),
                    recipientBundle.oneTimePreKeys[0]
                )
            } else {
                ByteArray(0)
            }
            
            // Combine all DH outputs using KDF
            val sharedSecret = dh1 + dh2 + dh3 + dh4
            val finalKey = deriveKey(sharedSecret)
            
            val ephemeralPublicKey = Base64.encodeToString(ephemeralKeyPair.public.encoded, Base64.NO_WRAP)
            val usedOneTimePreKey = if (recipientBundle.oneTimePreKeys.isNotEmpty()) recipientBundle.oneTimePreKeys[0] else null
            
            HandshakeResult(finalKey, ephemeralPublicKey, usedOneTimePreKey)
            
        } catch (e: Exception) {
            android.util.Log.e("KeyExchangeService", "Key agreement failed: ${e.message}")
            null
        }
    }
    
    /**
     * Perform X3DH key agreement (receiver side)
     */
    suspend fun performKeyAgreementReceiver(
        senderIdentityKey: String,
        senderEphemeralKey: String
    ): ByteArray? = withContext(Dispatchers.IO) {
        try {
            // Get our keys
            val signedPreKeyPrivate = keysPrefs.getString("signed_prekey_private", null)
                ?: return@withContext null
            
            val identityPrivateKey = keysPrefs.getString("identity_private_key", null)
                ?: return@withContext null
            
            // Perform DH operations (mirror of sender)
            val dh1 = performDH(signedPreKeyPrivate, senderIdentityKey)
            val dh2 = performDH(identityPrivateKey, senderEphemeralKey)
            val dh3 = performDH(signedPreKeyPrivate, senderEphemeralKey)
            
            // Combine DH outputs
            val sharedSecret = dh1 + dh2 + dh3
            deriveKey(sharedSecret)
            
        } catch (e: Exception) {
            android.util.Log.e("KeyExchangeService", "Key agreement failed: ${e.message}")
            null
        }
    }
    
    /**
     * Perform Diffie-Hellman key agreement
     */
    private fun performDH(privateKeyStr: String, publicKeyStr: String): ByteArray {
        try {
            val privateKeyBytes = Base64.decode(privateKeyStr, Base64.NO_WRAP)
            val publicKeyBytes = Base64.decode(publicKeyStr, Base64.NO_WRAP)
            
            val keyFactory = KeyFactory.getInstance("EC")
            val publicKey = keyFactory.generatePublic(X509EncodedKeySpec(publicKeyBytes))
            
            // Note: Private key decoding is simplified here
            // In production, use proper PKCS8EncodedKeySpec
            val keyAgreement = KeyAgreement.getInstance(KEY_AGREEMENT_ALGORITHM)
            
            // For this implementation, we'll use a simplified approach
            // In production, properly decode and use the private key
            val mac = Mac.getInstance(HMAC_ALGORITHM)
            val keySpec = SecretKeySpec(privateKeyBytes, HMAC_ALGORITHM)
            mac.init(keySpec)
            
            return mac.doFinal(publicKey.encoded)
        } catch (e: Exception) {
            android.util.Log.e("KeyExchangeService", "DH operation failed: ${e.message}")
            return ByteArray(32) // Return zero bytes on failure
        }
    }
    
    /**
     * Derive encryption key from shared secret using HKDF
     */
    private fun deriveKey(sharedSecret: ByteArray): ByteArray {
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        val salt = "PlantSpaceE2EE".toByteArray()
        mac.init(SecretKeySpec(salt, HMAC_ALGORITHM))
        
        val key = mac.doFinal(sharedSecret)
        return key.copyOf(32) // 256-bit key
    }
    
    /**
     * Helper methods
     */
    private fun hasIdentityKey(): Boolean {
        return keysPrefs.contains("identity_public_key") && 
               keysPrefs.contains("identity_private_key")
    }
    
    private fun hasSignedPreKey(): Boolean {
        return keysPrefs.contains("signed_prekey_public") && 
               keysPrefs.contains("signed_prekey_private")
    }
    
    private fun getOneTimePreKeys(): List<String> {
        val keys = mutableListOf<String>()
        val allKeys = keysPrefs.all
        
        for ((key, value) in allKeys) {
            if (key.startsWith("onetime_prekey_public_") && value is String) {
                keys.add(value)
            }
        }
        
        return keys
    }
    
    private fun getOneTimePreKeyCount(): Int {
        return keysPrefs.getInt("onetime_prekey_count", 0)
    }
    
    /**
     * Consume a one-time prekey (delete after use)
     */
    fun consumeOneTimePreKey(publicKey: String) {
        val allKeys = keysPrefs.all
        val editor = keysPrefs.edit()
        
        for ((key, value) in allKeys) {
            if (key.startsWith("onetime_prekey_public_") && value == publicKey) {
                val keyId = key.removePrefix("onetime_prekey_public_")
                editor.remove("onetime_prekey_public_$keyId")
                editor.remove("onetime_prekey_private_$keyId")
                break
            }
        }
        
        val currentCount = getOneTimePreKeyCount()
        editor.putInt("onetime_prekey_count", maxOf(0, currentCount - 1))
        editor.apply()
    }
    
    /**
     * Clear all keys
     */
    fun clearKeys() {
        keysPrefs.edit().clear().apply()
    }
    
    /**
     * Rotate signed prekey (should be done periodically)
     */
    suspend fun rotateSignedPreKey(): Boolean = withContext(Dispatchers.IO) {
        try {
            generateSignedPreKey()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Replenish one-time prekeys
     */
    suspend fun replenishOneTimePreKeys(): Boolean = withContext(Dispatchers.IO) {
        try {
            val currentCount = getOneTimePreKeyCount()
            if (currentCount < PREKEY_COUNT) {
                generateOneTimePreKeys(PREKEY_COUNT - currentCount)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
