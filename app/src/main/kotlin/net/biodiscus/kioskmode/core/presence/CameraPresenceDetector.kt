package net.biodiscus.kioskmode.core.presence

import android.content.Context
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executors
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private val ANALYSIS_RESOLUTION = Size(640, 480)
private val ANALYSIS_INTERVAL = 500.milliseconds

internal class CameraPresenceDetector @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PresenceDetector {

    override fun faceSightings(): Flow<Unit> = callbackFlow {
        val cameraProvider = ProcessCameraProvider.awaitInstance(context)
        val faceDetector = buildFaceDetector()
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val imageAnalysis = buildImageAnalysis()
        val frameThrottle = FrameThrottle(ANALYSIS_INTERVAL)
        imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
            if (frameThrottle.shouldAnalyze(imageProxy.imageInfo.timestamp)) {
                detectFace(imageProxy, faceDetector, this)
            } else {
                imageProxy.close()
            }
        }
        cameraProvider.bindToLifecycle(
            ProcessLifecycleOwner.get(),
            CameraSelector.DEFAULT_FRONT_CAMERA,
            imageAnalysis,
        )

        awaitClose {
            cameraProvider.unbind(imageAnalysis)
            imageAnalysis.clearAnalyzer()
            faceDetector.close()
            analysisExecutor.shutdown()
        }
    }

    private fun buildFaceDetector(): FaceDetector {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .build()
        return FaceDetection.getClient(options)
    }

    private fun buildImageAnalysis(): ImageAnalysis {
        val resolutionStrategy = ResolutionStrategy(
            ANALYSIS_RESOLUTION,
            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
        )
        val resolutionSelector = ResolutionSelector.Builder().setResolutionStrategy(resolutionStrategy).build()
        return ImageAnalysis.Builder()
            .setResolutionSelector(resolutionSelector)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }

    @OptIn(ExperimentalGetImage::class)
    private fun detectFace(imageProxy: ImageProxy, faceDetector: FaceDetector, sightings: ProducerScope<Unit>) {
        val mediaImage = checkNotNull(imageProxy.image) { "The camera frame has no image" }
        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        val detection = faceDetector.process(inputImage)
        detection.addOnSuccessListener { faces -> if (faces.isNotEmpty()) sightings.trySend(Unit) }
        detection.addOnFailureListener { error ->
            sightings.close(IllegalStateException("Face detection failed", error))
        }
        detection.addOnCompleteListener { imageProxy.close() }
    }
}
