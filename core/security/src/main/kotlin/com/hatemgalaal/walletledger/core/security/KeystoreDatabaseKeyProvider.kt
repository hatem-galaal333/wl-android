package com.hatemgalaal.walletledger.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Spec §12.2: a random 256-bit database key, wrapped (AES-256-GCM) by a key that never leaves the Android Keystore.
 * Only the wrapped key is stored, in `noBackupFilesDir`, so it is never part of any backup or device transfer.
 * Without the Keystore key (another phone, or the app was reinstalled) the database cannot be opened.
 */
@Singleton
class KeystoreDatabaseKeyProvider @Inject constructor(@param:ApplicationContext private val context: Context) :
    DatabaseKeyProvider {

    private val wrappedKeyFile: File get() = File(context.noBackupFilesDir, WRAPPED_KEY_FILE)

    @Synchronized
    override fun databaseKey(): ByteArray {
        val file = wrappedKeyFile
        if (file.exists()) return unwrap(file.readBytes())
        val key = ByteArray(KEY_BYTES).also(SecureRandom()::nextBytes)
        writeAtomically(file, wrap(key))
        return key
    }

    private fun wrap(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, wrappingKey())
        return cipher.iv + cipher.doFinal(plain)
    }

    private fun unwrap(stored: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val iv = stored.copyOfRange(0, IV_BYTES)
        cipher.init(Cipher.DECRYPT_MODE, wrappingKey(), GCMParameterSpec(TAG_BITS, iv))
        return cipher.doFinal(stored, IV_BYTES, stored.size - IV_BYTES)
    }

    private fun wrappingKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(KEY_BYTES * Byte.SIZE_BITS)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build(),
        )
        return generator.generateKey()
    }

    /** Write to a temp file, then rename: a crash never leaves a half-written key (standards §5). */
    private fun writeAtomically(target: File, bytes: ByteArray) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeBytes(bytes)
        check(temp.renameTo(target)) { "Could not store the database key" }
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "wl_database_wrapping_key"
        const val WRAPPED_KEY_FILE = "database.key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val KEY_BYTES = 32
        const val IV_BYTES = 12
        const val TAG_BITS = 128
    }
}
