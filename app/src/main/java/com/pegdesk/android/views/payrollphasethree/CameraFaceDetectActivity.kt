    package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.annotation.OptIn
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityCameraFaceDetectBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Locale

class CameraFaceDetectActivity : MyAppCompatActivity() {

    private var isProcessing = false
    private var isProcessingActive = true // Control flag for image processing
    private var imageCapture: ImageCapture? = null
    private var capturedImageUri: Uri? = null // Variable to store the captured image URI
    private lateinit var cameraProvider: ProcessCameraProvider // To control camera operations

    private val PERMISSION_REQUEST_CODE = 1001 // Define a request code

    private lateinit var binding: ActivityCameraFaceDetectBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCameraFaceDetectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val data = intent.getStringExtra("KEY_DATA")
        Log.d("camera", "Received data: $data")

        if (data.equals("clockin")){
            showSnackbarTop("Please Do Facial Recognition To Initiate Clock-In.")
        } else {

            showSnackbarTop("Face not inside guidelines. Please adjust your position.")
        }

        // Check if necessary permissions are granted
        if (checkPermissions()) {
            startCamera() // Start camera if permissions are granted
        } else {
            requestPermissions() // Request permissions if not granted
        }
    }

    override fun initObservers() {
        TODO("Not yet implemented")
    }

    override fun onErrorCalled(it: ErrorModel?) {
        TODO("Not yet implemented")
    }

    private fun checkPermissions(): Boolean {
        val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }

        return permissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissions() {
        val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }

        ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            // Check if all permissions are granted
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Log.d("CameraPermission", "All permissions granted, starting camera.")
                startCamera() // Start the camera since permissions are granted
            } else {
                Log.e("CameraPermission", "Permissions denied, cannot start camera.")
                // Optionally, show a message to the user explaining that permissions are required
            }
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener(Runnable {
            cameraProvider = cameraProviderFuture.get() // Initialize cameraProvider here

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.previewView.surfaceProvider) // Set preview surface
                }

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY) // Minimize latency for quick capture
                .build()

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST) // Analyze latest frame only
                .build()

            imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this), { imageProxy ->
                processImageProxy(imageProxy) // Process each frame
            })

            try {
                cameraProvider.unbindAll() // Unbind use cases before rebinding
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture, imageAnalysis
                ) // Bind use cases to lifecycle
            } catch (exc: Exception) {
                Log.e("CameraActivity", "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    @OptIn(ExperimentalGetImage::class)
    private fun processImageProxy(imageProxy: ImageProxy) {
        if (!isProcessingActive) {
            imageProxy.close() // Close proxy if not processing
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage != null && !isProcessing) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            Handler(Looper.getMainLooper()).postDelayed({
            detectFaces(image, imageProxy) // Detect faces in the image
            }, 2000)
        } else {
            imageProxy.close() // Close proxy if image is null or already processing
        }
    }

    private fun detectFaces(image: InputImage, imageProxy: ImageProxy) {
        val realTimeOpts = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST) // Use fast performance mode
            .enableTracking()
            .build()

        val detector = FaceDetection.getClient(realTimeOpts)

        detector.process(image)
            .addOnSuccessListener { faces ->
                if (faces.isNotEmpty()) {
                    val face = faces[0]
                    val faceBounds = face.boundingBox

                    Log.d("FaceDetection", "Detected face bounds: $faceBounds")

                    if (isFaceWithinOverlay(faceBounds, imageProxy.width, imageProxy.height)) {
                        Log.d("FaceDetection", "Face is within the overlay.")
                        if (!isProcessing) {
                            isProcessing = true
                            val bitmap = BitmapFactory.decodeResource(resources, R.drawable.mask_border_green)
                            binding.overlayView.setImageBitmap(bitmap)
                            pauseImageProcessing() // Pause processing when face is detected
                            binding.progressBar.visibility = View.VISIBLE
                            showSnackbarTop("Hold still! Image is being processed")
                            Handler(Looper.getMainLooper()).postDelayed({
                                showSnackbarTop("Hold still! Image is being processed")
                                binding.progressBar.visibility = View.GONE
                                binding.messageTextView.visibility = View.VISIBLE
                                captureImage() // Capture image after delay
                            }, 5000) // Show progress for 5 seconds
                        }
                    } else {
                        Log.d("FaceDetection", "Face is outside the overlay.")
                    }
                } else {
                    resetUI() // Reset UI if no faces are detected
                }
            }
            .addOnFailureListener { e ->
                Log.e("FaceDetection", "Face detection failed", e)
                resetUI() // Reset UI if detection fails
            }
            .addOnCompleteListener {
                imageProxy.close() // Close proxy after detection
            }
    }

    private fun resetUI() {
        binding.progressBar.visibility = View.GONE
        binding.messageTextView.visibility = View.GONE
        isProcessing = false
    }

    private fun isFaceWithinOverlay(faceBounds: Rect, imageWidth: Int, imageHeight: Int): Boolean {
        // Get the dimensions of the PreviewView
        val viewWidth = binding.previewView.width.toFloat()
        val viewHeight = binding.previewView.height.toFloat()

        // Calculate the scale factors
        val scaleX = viewWidth / imageWidth
        val scaleY = viewHeight / imageHeight

        // Map the face center from image coordinates to view coordinates
        val faceCenterX = faceBounds.centerX() * scaleX
        val faceCenterY = faceBounds.centerY() * scaleY

        // Define egg shape dimensions (you can adjust these values)
        val eggWidth = viewWidth * 0.5f
        val eggHeight = viewHeight * 0.7f
        val centerX = viewWidth / 2f
        val centerY = viewHeight / 2f

        // Check if the face center is within the egg shape
        val isInEggShape = (faceCenterX > centerX - eggWidth / 2 && faceCenterX < centerX + eggWidth / 2 &&
                faceCenterY > centerY - eggHeight / 2 && faceCenterY < centerY + eggHeight / 2)

        // Define square dimensions
        val squareSide = eggWidth
        val left = (viewWidth - squareSide) / 2
        val top = (viewHeight - squareSide) / 2

        // Check if the face center is within the square
        val isInSquare = (faceCenterX > left && faceCenterX < left + squareSide &&
                faceCenterY > top && faceCenterY < top + squareSide)

        // Log mapped face and overlay positions for debugging
        Log.d("FaceDetection", "Mapped face center: ($faceCenterX, $faceCenterY), Overlay center: ($centerX, $centerY)")

        return isInEggShape && isInSquare
    }

    private fun pauseImageProcessing() {
        isProcessingActive = false
        Log.d("ImageProcessing", "Image processing paused.")
    }

    private fun resumeImageProcessing() {
        isProcessingActive = true
        Log.d("ImageProcessing", "Image processing resumed.")
    }

    private fun captureImage() {
        val photoFile = createImageFile() // Create a file to store the captured image
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture?.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    // Convert ImageProxy to Bitmap
                    val bitmap = imageProxyToBitmap(imageProxy)

                    // Rotate the bitmap if necessary
                    val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                    val rotatedBitmap = rotateBitmap(bitmap, rotationDegrees)

                    // Save the rotated bitmap to a file
                    saveBitmapToFile(rotatedBitmap, photoFile)

                    capturedImageUri = Uri.fromFile(photoFile) // Store the image URI
                    Log.d("ImageCapture", "Image captured and saved to: $capturedImageUri")

                    Handler().postDelayed({
                        val resultIntent = Intent().apply {
                            putExtra("IMAGE_URI", capturedImageUri)
                        }
                        setResult(Activity.RESULT_OK, resultIntent)
                        finish()
                    }, 5000)

                    showBlackOverlay() // Show overlay after image capture
                    imageProxy.close() // Close the ImageProxy after processing
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e("ImageCapture", "Image capture failed", exception)
                    resumeImageProcessing() // Resume processing if capture fails
                }
            })
    }

    private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap {
        val buffer = imageProxy.planes[0].buffer
        val bytes = ByteArray(buffer.capacity())
        buffer.get(bytes)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    private fun rotateBitmap(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
        val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun saveBitmapToFile(bitmap: Bitmap, file: File) {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        }
    }

    private fun createImageFile(): File {
        // Create a timestamped image file
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
        val storageDir = getExternalFilesDir(null)
        return File.createTempFile("JPEG_${timestamp}_", ".jpg", storageDir)
    }

    private fun showBlackOverlay() {
        // Stop the camera and show the black overlay
        cameraProvider.unbindAll() // Stop the camera
        //blackOverlay.visibility = View.VISIBLE // Show black transparent overlay
    }
}
