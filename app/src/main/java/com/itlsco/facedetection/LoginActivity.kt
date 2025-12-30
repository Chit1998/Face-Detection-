package com.itlsco.facedetection

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.itlsco.facedetection.utils.FaceData
import com.itlsco.facedetection.utils.FaceGraphic
import com.itlsco.facedetection.utils.FaceStorage
import com.itlsco.facedetection.utils.FaceStorage.isFaceMatched
import com.itlsco.facedetection.utils.GraphicOverlay
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

class LoginActivity : AppCompatActivity() {
    private lateinit var detector: FaceDetector
    private lateinit var graphicOverlay: GraphicOverlay

    private var eyeClosed = false
    private var loginDone = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        graphicOverlay = findViewById(R.id.graphicOverlay)

        detector = FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build()
        )

        startCamera()
    }

    private fun processFace(face: Face) {

        if (loginDone) return

        val saved = FaceStorage.getFace(this) ?: return

        val live = FaceData(
            face.boundingBox.width().toFloat(),
            face.boundingBox.height().toFloat()
        )

        graphicOverlay.clear()

        if (isFaceMatched(saved, live)) {

            graphicOverlay.add(FaceGraphic(face, true))

            val left = face.leftEyeOpenProbability ?: 1f
            val right = face.rightEyeOpenProbability ?: 1f

            // eye close
            if (!eyeClosed && left < 0.3f && right < 0.3f) {
                eyeClosed = true
            }

            // eye open again → blink success
            if (eyeClosed && left > 0.7f && right > 0.7f) {
                loginDone = true
                Toast.makeText(this, "LOGIN SUCCESS 🎉", Toast.LENGTH_LONG).show()
            }

        } else {
            eyeClosed = false
        }
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {

        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(
                    findViewById<PreviewView>(R.id.previewView).surfaceProvider
                )
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            imageAnalyzer.setAnalyzer(
                Executors.newSingleThreadExecutor()
            ) { imageProxy ->

                val mediaImage = imageProxy.image
                if (mediaImage != null) {

                    val image = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )

                    detector.process(image)
                        .addOnSuccessListener { faces ->
                            if (faces.isNotEmpty()) {
                                processFace(faces[0]) // single face
                            }
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                } else {
                    imageProxy.close()
                }
            }

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                this,
                cameraSelector,
                preview,
                imageAnalyzer
            )

        }, ContextCompat.getMainExecutor(this))
    }
}