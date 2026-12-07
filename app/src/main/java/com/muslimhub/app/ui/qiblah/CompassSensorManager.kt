package com.muslimhub.app.ui.qiblah

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CompassReading(
    val azimuthDegrees: Float = 0f,
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
    val hasSensor: Boolean = true
)

class CompassSensorManager(
    private val context: Context,
    latitude: Double,
    longitude: Double,
    private val onReadingChanged: (CompassReading) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val declination: Float = GeomagneticField(
        latitude.toFloat(),
        longitude.toFloat(),
        0f,
        System.currentTimeMillis()
    ).declination

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasMagnet = false

    private var smoothedSin = 0f
    private var smoothedCos = 1f
    private var hasInitial = false
    private var lastAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

    fun start() {
        if (magnetSensor == null) {
            onReadingChanged(CompassReading(azimuthDegrees = 0f, hasSensor = false))
            return
        }
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null) {
            sensorManager.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(this, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            onReadingChanged(CompassReading(azimuthDegrees = 0f, hasSensor = false))
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_ROTATION_VECTOR || sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
            lastAccuracy = accuracy
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rotMatrix = FloatArray(9)
        var hasMatrix = false

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                hasMatrix = true
            }
            Sensor.TYPE_ACCELEROMETER -> {
                lowPassVec(event.values, gravity, hasGravity)
                hasGravity = true
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                lowPassVec(event.values, geomagnetic, hasMagnet)
                hasMagnet = true
            }
        }

        if (!hasMatrix && hasGravity && hasMagnet) {
            val inclination = FloatArray(9)
            hasMatrix = SensorManager.getRotationMatrix(rotMatrix, inclination, gravity, geomagnetic)
        }

        if (!hasMatrix) return

        val rotation = getDisplayRotation(context)
        val isVertical = abs(rotMatrix[8]) < 0.25f
        val (axisX, axisY) = axisPairForRotation(rotation, isVertical)

        val remapped = FloatArray(9)
        SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remapped)

        val orientation = FloatArray(3)
        SensorManager.getOrientation(remapped, orientation)
        val magneticAzimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()

        val trueAzimuth = normalizeAngle(magneticAzimuthDeg + declination)
        val rad = Math.toRadians(trueAzimuth.toDouble())
        val s = sin(rad).toFloat()
        val c = cos(rad).toFloat()

        val alpha = 0.18f
        if (!hasInitial) {
            smoothedSin = s
            smoothedCos = c
            hasInitial = true
        } else {
            smoothedSin += alpha * (s - smoothedSin)
            smoothedCos += alpha * (c - smoothedCos)
        }

        val smoothedDeg = normalizeAngle(
            Math.toDegrees(atan2(smoothedSin.toDouble(), smoothedCos.toDouble())).toFloat()
        )
        onReadingChanged(CompassReading(azimuthDegrees = smoothedDeg, accuracy = lastAccuracy, hasSensor = true))
    }

    private fun lowPassVec(input: FloatArray, output: FloatArray, initialized: Boolean) {
        if (!initialized) {
            System.arraycopy(input, 0, output, 0, 3)
            return
        }
        val alpha = 0.2f
        for (i in 0..2) {
            output[i] = output[i] + alpha * (input[i] - output[i])
        }
    }

    @Suppress("DEPRECATION")
    private fun getDisplayRotation(ctx: Context): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { ctx.display?.rotation }.getOrNull() ?: Surface.ROTATION_0
        } else {
            val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
        }
    }

    companion object {
        fun normalizeAngle(deg: Float): Float {
            val mod = deg % 360f
            return if (mod < 0f) mod + 360f else mod
        }

        /**
         * Returns shortest signed angular difference in [-180f, 180f) from [currentDeg] to [targetDeg].
         */
        fun shortestAngleDelta(currentDeg: Float, targetDeg: Float): Float {
            return ((targetDeg - currentDeg + 540f) % 360f + 360f) % 360f - 180f
        }

        fun axisPairForRotation(rotation: Int, isVertical: Boolean = false): Pair<Int, Int> {
            if (isVertical) {
                return when (rotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Z to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_Z
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Z to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Z
                }
            }
            return when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
        }
    }
}
