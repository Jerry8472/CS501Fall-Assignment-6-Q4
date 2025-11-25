package com.example.assignment6q4

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.assignment6q4.ui.theme.Assignment6Q4Theme
import kotlin.math.max
import kotlin.math.min

data class RectWall(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    fun isColliding(x: Float, y: Float, r: Float): Boolean {
        return x + r > left &&
                x - r < right &&
                y + r > top &&
                y - r < bottom
    }
}
class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null

    private val gyroXState = mutableStateOf(0f)
    private val gyroYState = mutableStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        gyroscope?.let { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }

        setContent {
            Assignment6Q4Theme {
                GameScreen(gyroX = gyroXState.value, gyroY = gyroYState.value)
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_GYROSCOPE) {
            gyroXState.value = event.values[0]
            gyroYState.value = event.values[1]
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }
}


@Composable
fun GameScreen(gyroX: Float, gyroY: Float) {
    var ballX by remember { mutableStateOf(100f) }
    var ballY by remember { mutableStateOf(100f) }
    val ballRadius = 35f

    val speed = 15f

    val walls = remember {
        listOf(
            RectWall(0f, 0f, 300f, 50f),
            RectWall(400f, 0f, 800f, 50f),
            RectWall(0f, 0f, 50f, 1400f),
            RectWall(750f, 0f, 800f, 1400f),
            RectWall(50f, 200f, 600f, 250f),
            RectWall(200f, 250f, 250f, 600f),
            RectWall(250f, 550f, 700f, 600f),
            RectWall(100f, 750f, 600f, 800f),
            RectWall(300f, 900f, 350f, 1100f),
            RectWall(500f, 950f, 550f, 1150f),
            RectWall(0f, 1200f, 250f, 1250f),
            RectWall(400f, 1200f, 800f, 1250f)
        )
    }

    LaunchedEffect(gyroX, gyroY) {
        while (true) {
            kotlinx.coroutines.delay(16)

            val newX = ballX - gyroY * speed
            val newY = ballY + gyroX * speed

            var canMoveX = true
            var canMoveY = true

            walls.forEach { wall ->
                if (wall.isColliding(newX, ballY, ballRadius)) {
                    canMoveX = false
                }
                if (wall.isColliding(ballX, newY, ballRadius)) {
                    canMoveY = false
                }
            }

            if (canMoveX) {
                ballX = max(ballRadius, min(newX, 800f - ballRadius))
            }
            if (canMoveY) {
                ballY = max(ballRadius, min(newY, 1400f - ballRadius))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E2E)),
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            walls.forEach { wall ->
                drawRect(
                    color = Color.Red,
                    topLeft = Offset(wall.left, wall.top),
                    size = androidx.compose.ui.geometry.Size(
                        wall.right - wall.left,
                        wall.bottom - wall.top
                    )
                )
            }

            drawCircle(
                color = Color.Cyan,
                radius = ballRadius,
                center = Offset(ballX, ballY)
            )
        }
    }
}