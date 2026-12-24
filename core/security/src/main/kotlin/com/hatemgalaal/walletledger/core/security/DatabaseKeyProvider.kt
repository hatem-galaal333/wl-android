package com.hatemgalaal.walletledger.core.security

/** Supplies the key that encrypts the local database (spec §12.2). */
fun interface DatabaseKeyProvider {
    /** 32 random bytes, the same on every call for this installation. The caller must wipe its copy after use. */
    fun databaseKey(): ByteArray
}
