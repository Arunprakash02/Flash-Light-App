package com.fca.kotlinflashlight

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var cameraManager: CameraManager
    private lateinit var cameraId: String
    private var isFlashOn = false

    private lateinit var tvQuote: TextView
    private lateinit var ivBulb: ImageView
    private lateinit var btnLight: Button

    private val quotes = listOf(
        "Darkness cannot drive out darkness, only light can do that.",
        "It always seems impossible until it's done.",
        "Turn your face to the sun and the shadows fall behind you.",
        "Even the smallest light shines in the darkest place.",
        "Hope is being able to see the light despite the dark."
    )
    private var quoteIndex = 0

    // Ask for CAMERA permission when the app opens
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(
                    this,
                    "Camera permission is needed to control the flashlight",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvQuote = findViewById(R.id.tvQuote)
        ivBulb = findViewById(R.id.ivBulb)
        btnLight = findViewById(R.id.btnLight)

        cameraManager = getSystemService(CAMERA_SERVICE) as CameraManager
        cameraId = cameraManager.cameraIdList[0]

        checkCameraPermission()

        btnLight.setOnClickListener {
            toggleFlashlight()
            showNextQuoteWithBoom()
        }
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun toggleFlashlight() {
        try {
            isFlashOn = !isFlashOn
            cameraManager.setTorchMode(cameraId, isFlashOn)
            btnLight.text = if (isFlashOn) "Off" else "Light"
            bulbBoomAnimation()
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to toggle flashlight: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // "Boom" pulse effect on the bulb icon when toggled
    private fun bulbBoomAnimation() {
        ivBulb.animate()
            .scaleX(1.4f).scaleY(1.4f)
            .setDuration(150)
            .setInterpolator(OvershootInterpolator())
            .withEndAction {
                ivBulb.animate()
                    .scaleX(1f).scaleY(1f)
                    .setDuration(150)
                    .start()
            }
            .start()
    }

    // "Boom out then boom in" effect on the quote text, cycling quotes
    private fun showNextQuoteWithBoom() {
        tvQuote.animate()
            .scaleX(0f).scaleY(0f)
            .alpha(0f)
            .setDuration(200)
            .withEndAction {
                quoteIndex = (quoteIndex + 1) % quotes.size
                tvQuote.text = quotes[quoteIndex]

                tvQuote.animate()
                    .scaleX(1f).scaleY(1f)
                    .alpha(1f)
                    .setDuration(300)
                    .setInterpolator(OvershootInterpolator())
                    .start()
            }
            .start()
    }
}