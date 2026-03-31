package com.example.assignment4_q1

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import android.hardware.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var tiltX by mutableStateOf(0f)
    private var tiltY by mutableStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        setContent {
            BallMazeGame(tiltX, tiltY)
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            tiltX = it.values[0]
            tiltY = it.values[1]
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
fun BallMazeGame(tiltX: Float, tiltY: Float) {

    var ballX by remember { mutableStateOf(150f) }
    var ballY by remember { mutableStateOf(150f) }

    var velocityX by remember { mutableStateOf(0f) }
    var velocityY by remember { mutableStateOf(0f) }

    val radius = 30f
    val speed = 0.6f
    val friction = 0.92f

    Canvas(modifier = Modifier.fillMaxSize()) {

        val w = size.width
        val h = size.height
        val t = 40f

        val walls = listOf(
            Rect(0f, 0f, w, t),
            Rect(0f, 0f, t, h),
            Rect(0f, h - t, w, h),
            Rect(w - t, 0f, w, h),


            Rect(0f, 0.15f * h, 0.8f * w, 0.18f * h),

            Rect(0.2f * w, 0.30f * h, w, 0.33f * h),

            Rect(0f, 0.45f * h, 0.8f * w, 0.48f * h),

            Rect(0.2f * w, 0.60f * h, w, 0.63f * h),

            Rect(0f, 0.75f * h, 0.8f * w, 0.78f * h),


        )

        val goal = Rect(
            w - 200f,
            h - 200f,
            w - 80f,
            h - 80f
        )

        velocityX += -tiltX * speed
        velocityY += tiltY * speed

        velocityX *= friction
        velocityY *= friction

        val prevX = ballX
        val prevY = ballY

        ballX += velocityX
        ballY += velocityY

        for (wall in walls) {
            if (circleCollidesWithRect(ballX, ballY, radius, wall)) {
                ballX = prevX
                ballY = prevY
                velocityX = 0f
                velocityY = 0f
            }
        }

        ballX = ballX.coerceIn(radius, w - radius)
        ballY = ballY.coerceIn(radius, h - radius)


        walls.forEach {
            drawRect(
                color = Color.DarkGray,
                topLeft = Offset(it.left, it.top),
                size = androidx.compose.ui.geometry.Size(it.width, it.height)
            )
        }
        drawCircle(
            color = Color.Red,
            radius = radius,
            center = Offset(ballX, ballY)
        )
    }
}


fun circleCollidesWithRect(cx: Float, cy: Float, radius: Float, rect: Rect): Boolean {
    val closestX = cx.coerceIn(rect.left, rect.right)
    val closestY = cy.coerceIn(rect.top, rect.bottom)

    val dx = cx - closestX
    val dy = cy - closestY

    return (dx * dx + dy * dy) < (radius * radius)
}