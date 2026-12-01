package com.example.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.core.content.FileProvider
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import java.io.File

data class VideoClipExportRequest(
    val sourceUri: Uri,
    val startMs: Long,
    val endMs: Long,
    val verticalShorts9x16: Boolean = false,
    val muteAudio: Boolean = false
)

/**
 * Hardware-accelerated on-device video clipping & 9:16 Shorts export engine powered by
 * Google Media3 Transformer (the same native Android video engine used by YouTube).
 */
object VideoClipExportEngine {

    @OptIn(UnstableApi::class)
    fun exportClipMp4(
        context: Context,
        request: VideoClipExportRequest,
        onProgress: (Int) -> Unit,
        onSuccess: (File) -> Unit,
        onError: (String) -> Unit
    ): () -> Unit {
        val mainHandler = Handler(Looper.getMainLooper())
        val outDir = File(context.cacheDir, "clips").apply { mkdirs() }
        // Clean up clips older than 24h to keep cache tidy
        runCatching {
            val cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
            outDir.listFiles()?.forEach { f ->
                if (f.lastModified() < cutoff) f.delete()
            }
        }
        val outFile = File(outDir, "ZEDCraft_Clip_${System.currentTimeMillis()}.mp4")

        val safeStart = request.startMs.coerceAtLeast(0L)
        val safeEnd = request.endMs.coerceAtLeast(safeStart + 1000L)

        val clipping = MediaItem.ClippingConfiguration.Builder()
            .setStartPositionMs(safeStart)
            .setEndPositionMs(safeEnd)
            .build()

        val mediaItem = MediaItem.Builder()
            .setUri(request.sourceUri)
            .setClippingConfiguration(clipping)
            .build()

        val videoEffects = mutableListOf<Effect>()
        if (request.verticalShorts9x16) {
            videoEffects += Presentation.createForAspectRatio(
                9f / 16f,
                Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
            )
        }

        val editedItem = EditedMediaItem.Builder(mediaItem)
            .setRemoveAudio(request.muteAudio)
            .setEffects(Effects(emptyList(), videoEffects))
            .build()

        var finished = false
        val progressHolder = ProgressHolder()
        var transformerRef: Transformer? = null

        val pollRunnable = object : Runnable {
            override fun run() {
                if (finished) return
                val t = transformerRef ?: return
                val state = t.getProgress(progressHolder)
                if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                    onProgress(progressHolder.progress.coerceIn(0, 99))
                }
                mainHandler.postDelayed(this, 200L)
            }
        }

        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    finished = true
                    mainHandler.removeCallbacks(pollRunnable)
                    onProgress(100)
                    onSuccess(outFile)
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    finished = true
                    mainHandler.removeCallbacks(pollRunnable)
                    runCatching { outFile.delete() }
                    onError(exportException.localizedMessage ?: "Hardware video export failed on this clip.")
                }
            })
            .build()

        transformerRef = transformer

        mainHandler.post {
            runCatching {
                transformer.start(editedItem, outFile.absolutePath)
                mainHandler.postDelayed(pollRunnable, 200L)
            }.onFailure { err ->
                finished = true
                onError(err.localizedMessage ?: "Could not start video export engine.")
            }
        }

        return {
            mainHandler.post {
                if (!finished) {
                    finished = true
                    mainHandler.removeCallbacks(pollRunnable)
                    runCatching { transformer.cancel() }
                    runCatching { outFile.delete() }
                }
            }
        }
    }

    fun buildShareMp4Intent(context: Context, mp4File: File): Intent {
        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, mp4File)
        return Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
