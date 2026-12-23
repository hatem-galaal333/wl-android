package com.hatemgalaal.walletledger.core.parsing

/**
 * One implementation per provider template family (spec §6.3, §8), e.g. VfCashParser, HdbParser, NbeParser.
 * A new bank = a new class; existing parsers are never edited to support it (OCP). Implementations arrive in Phase 3.
 */
interface MessageParser {
    /** Stable id stored with every parsed message, e.g. "vf-cash". */
    val id: String

    /** Bumped whenever parsing rules change, so old messages can be re-processed. */
    val version: Int

    fun canHandle(sender: String, body: String): Boolean
}
