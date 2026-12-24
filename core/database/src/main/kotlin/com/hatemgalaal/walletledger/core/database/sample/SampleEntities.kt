package com.hatemgalaal.walletledger.core.database.sample

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Spec §10 table `sample`: masked text only. */
@Entity(
    tableName = "sample",
    indices = [Index("received_at_utc"), Index(value = ["source", "sender", "masked_body"])],
)
internal data class SampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** "SMS" or "NOTIFICATION". */
    val source: String,
    @ColumnInfo(name = "sender") val sender: String,
    @ColumnInfo(name = "masked_body") val maskedBody: String,
    /** UTC epoch milliseconds. */
    @ColumnInfo(name = "received_at_utc") val receivedAtUtc: Long,
)

/** Named counters, e.g. how many sensitive texts were blocked. Holds numbers only, never text. */
@Entity(tableName = "capture_counter")
internal data class CaptureCounterEntity(@PrimaryKey val name: String, val count: Long)
