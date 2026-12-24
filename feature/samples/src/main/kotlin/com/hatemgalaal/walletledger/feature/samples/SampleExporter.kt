package com.hatemgalaal.walletledger.feature.samples

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.hatemgalaal.walletledger.core.domain.sample.Sample
import com.hatemgalaal.walletledger.core.domain.sample.SampleJson
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Writes the masked samples as JSON Lines (ADR-013) into the app cache and returns a share-only link to it.
 * Each export replaces the previous file, so at most one copy lies in the cache.
 */
internal class SampleExporter @Inject constructor(@param:ApplicationContext private val context: Context) {
    suspend fun export(samples: List<Sample>, today: LocalDate): Uri = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, FOLDER).apply { mkdirs() }
        folder.listFiles()?.forEach { it.delete() }
        val file = File(folder, "samples-$today.jsonl")
        val temp = File(folder, "${file.name}.tmp")
        temp.bufferedWriter(Charsets.UTF_8).use { out ->
            samples.forEach { out.write(SampleJson.line(it)).also { out.write("\n") } }
        }
        check(temp.renameTo(file)) { "export rename failed" }
        FileProvider.getUriForFile(context, "${context.packageName}$AUTHORITY_SUFFIX", file)
    }

    private companion object {
        const val FOLDER = "exports"
        const val AUTHORITY_SUFFIX = ".sampleexport"
    }
}
