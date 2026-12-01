package com.example.engine

import android.graphics.Bitmap
import android.graphics.Color
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

data class OnDeviceVisionReport(
    val overallVisualScore: Int,
    val faceCount: Int,
    val smileProbabilityPercent: Int?,
    val faceAreaPercent: Int,
    val detectedText: String,
    val textWordCount: Int,
    val textReadabilityLabel: String,
    val detectedSubjects: List<String>,
    val brightnessScore: Int,
    val contrastPunchScore: Int,
    val colorVibrancyScore: Int
)

/**
 * On-Device Neural Vision Engine powered by Google ML Kit (Face Emotion Detection,
 * Latin OCR Text Recognition, Object Image Labeling) + fast pixel contrast/vibrancy telemetry.
 * Runs 100% locally on the device GPU/CPU with zero cloud latency or internet required.
 */
object OnDeviceVisionEngine {

    private suspend fun <T> Task<T>.awaitOrNull(): T? = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }.addOnFailureListener {
            if (cont.isActive) cont.resume(null)
        }.addOnCanceledListener {
            if (cont.isActive) cont.resume(null)
        }
    }

    suspend fun analyzeThumbnail(bitmap: Bitmap): OnDeviceVisionReport = withContext(Dispatchers.Default) {
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        val totalPixels = (bitmap.width * bitmap.height).coerceAtLeast(1)

        // 1. On-Device Neural Face & Expression Detector
        val faceOptions = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
        val faceDetector = FaceDetection.getClient(faceOptions)
        val faces = runCatching { faceDetector.process(inputImage).awaitOrNull().orEmpty() }.getOrDefault(emptyList())
        runCatching { faceDetector.close() }

        val maxSmile = faces.mapNotNull { it.smilingProbability }
            .maxOrNull()
            ?.let { (it * 100f).roundToInt().coerceIn(0, 100) }

        val totalFaceArea = faces.sumOf { f ->
            (f.boundingBox.width().coerceAtLeast(0) * f.boundingBox.height().coerceAtLeast(0))
        }
        val faceAreaPercent = ((totalFaceArea * 100.0) / totalPixels).roundToInt().coerceIn(0, 100)

        // 2. On-Device Neural OCR Text Scanner
        val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val ocrResult = runCatching { textRecognizer.process(inputImage).awaitOrNull() }.getOrNull()
        runCatching { textRecognizer.close() }

        val cleanText = ocrResult?.text.orEmpty()
            .replace("\n", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val words = cleanText.split(" ").filter { it.isNotBlank() }
        val wordCount = words.size
        val readabilityLabel = when {
            wordCount == 0 -> "Clean visual (0 words)"
            wordCount in 1..4 -> "Ideal mobile punch ($wordCount words)"
            wordCount in 5..7 -> "Moderate ($wordCount words)"
            else -> "Crowded on mobile ($wordCount words)"
        }

        // 3. On-Device Neural Object & Scene Labeling
        val labeler = ImageLabeling.getClient(
            ImageLabelerOptions.Builder().setConfidenceThreshold(0.65f).build()
        )
        val labels = runCatching { labeler.process(inputImage).awaitOrNull().orEmpty() }.getOrDefault(emptyList())
        runCatching { labeler.close() }

        val topSubjects = labels.take(5).map { label ->
            "${label.text} (${(label.confidence * 100).roundToInt()}%)"
        }

        // 4. Fast Sub-Sampled Luminance, Contrast & Color Vibrancy Telemetry
        val pixelMetrics = computePixelTelemetry(bitmap)

        // Weighted Composite Visual CTR Readiness Score (0..100)
        var score = 56
        if (faces.isNotEmpty()) score += 12
        if (faceAreaPercent in 8..45) score += 6
        if ((maxSmile ?: 0) >= 65) score += 4
        score += when {
            wordCount in 1..4 -> 10
            wordCount == 0 -> 6
            wordCount in 5..7 -> 3
            else -> -6
        }
        score += ((pixelMetrics.contrastScore - 50) * 0.22).roundToInt()
        score += ((pixelMetrics.vibrancyScore - 40) * 0.16).roundToInt()

        OnDeviceVisionReport(
            overallVisualScore = score.coerceIn(25, 99),
            faceCount = faces.size,
            smileProbabilityPercent = maxSmile,
            faceAreaPercent = faceAreaPercent,
            detectedText = cleanText.take(90),
            textWordCount = wordCount,
            textReadabilityLabel = readabilityLabel,
            detectedSubjects = topSubjects,
            brightnessScore = pixelMetrics.brightnessScore,
            contrastPunchScore = pixelMetrics.contrastScore,
            colorVibrancyScore = pixelMetrics.vibrancyScore
        )
    }

    internal data class PixelTelemetry(
        val brightnessScore: Int,
        val contrastScore: Int,
        val vibrancyScore: Int
    )

    internal fun computePixelTelemetry(bitmap: Bitmap): PixelTelemetry {
        val stepX = (bitmap.width / 32).coerceAtLeast(1)
        val stepY = (bitmap.height / 32).coerceAtLeast(1)
        val lumValues = mutableListOf<Double>()
        var satSum = 0.0
        var count = 0
        val hsv = FloatArray(3)

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val c = bitmap.getPixel(x, y)
                val r = Color.red(c) / 255.0
                val g = Color.green(c) / 255.0
                val b = Color.blue(c) / 255.0
                lumValues += (0.2126 * r + 0.7152 * g + 0.0722 * b)
                Color.colorToHSV(c, hsv)
                satSum += hsv[1].toDouble()
                count++
                x += stepX
            }
            y += stepY
        }

        if (count == 0) return PixelTelemetry(50, 50, 50)
        val meanLum = lumValues.average()
        val variance = lumValues.sumOf { (it - meanLum) * (it - meanLum) } / count
        val stdDev = sqrt(variance)

        val brightness = (meanLum * 100.0).roundToInt().coerceIn(0, 100)
        val contrast = (stdDev * 290.0).roundToInt().coerceIn(0, 100)
        val vibrancy = ((satSum / count) * 125.0).roundToInt().coerceIn(0, 100)
        return PixelTelemetry(brightness, contrast, vibrancy)
    }
}
