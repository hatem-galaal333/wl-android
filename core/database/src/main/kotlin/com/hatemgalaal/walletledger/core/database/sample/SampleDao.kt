package com.hatemgalaal.walletledger.core.database.sample

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class SampleDao {
    @Query("SELECT * FROM sample ORDER BY received_at_utc DESC, id DESC LIMIT :limit")
    abstract fun observeLatest(limit: Int): Flow<List<SampleEntity>>

    @Query("SELECT * FROM sample ORDER BY received_at_utc, id")
    abstract suspend fun all(): List<SampleEntity>

    @Query("SELECT COUNT(*) FROM sample WHERE source = :source")
    abstract fun observeCount(source: String): Flow<Int>

    @Query("SELECT count FROM capture_counter WHERE name = :name")
    abstract fun observeCounter(name: String): Flow<Long?>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM sample WHERE source = :source AND sender = :sender " +
            "AND masked_body = :body AND received_at_utc >= :since)",
    )
    abstract suspend fun existsSince(source: String, sender: String, body: String, since: Long): Boolean

    @Insert
    abstract suspend fun insert(sample: SampleEntity): Long

    @Query("DELETE FROM sample WHERE received_at_utc < :before")
    abstract suspend fun deleteOlderThan(before: Long)

    @Query(
        "DELETE FROM sample WHERE id NOT IN (SELECT id FROM sample ORDER BY received_at_utc DESC, id DESC LIMIT :keep)",
    )
    abstract suspend fun keepNewest(keep: Int)

    @Query("DELETE FROM sample")
    abstract suspend fun deleteAllSamples()

    @Query("DELETE FROM capture_counter")
    abstract suspend fun deleteAllCounters()

    @Query("INSERT OR IGNORE INTO capture_counter(name, count) VALUES(:name, 0)")
    abstract suspend fun ensureCounter(name: String)

    @Query("UPDATE capture_counter SET count = count + 1 WHERE name = :name")
    abstract suspend fun incrementCounter(name: String)

    /** Dedupe + insert + limits in one transaction (all or nothing). */
    @Transaction
    open suspend fun addWithLimits(
        sample: SampleEntity,
        dedupeSince: Long,
        oldestAllowed: Long,
        maxRows: Int,
    ): Boolean {
        if (existsSince(sample.source, sample.sender, sample.maskedBody, dedupeSince)) return false
        insert(sample)
        deleteOlderThan(oldestAllowed)
        keepNewest(maxRows)
        return true
    }

    @Transaction
    open suspend fun increment(name: String) {
        ensureCounter(name)
        incrementCounter(name)
    }

    @Transaction
    open suspend fun deleteEverything() {
        deleteAllSamples()
        deleteAllCounters()
    }
}
