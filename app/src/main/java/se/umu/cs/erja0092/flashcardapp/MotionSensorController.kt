package se.umu.cs.erja0092.flashcardapp

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.util.Log

object MotionSensorController {
    private var initialized = false
    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null
    private var accelerometer: Sensor? = null
    private lateinit var sensorListener: SensorListener

    /**
     * Initializes the sensor manager and the gyroscope/accelerometer.
     */
    fun initialize(context: Context, cardViewModel: CardViewModel) {
        Log.d("flick", "Flick motion detection initialized")
        initialized = true
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        sensorListener = SensorListener(cardViewModel)
    }

    /**
     * Function to START the motion sensing.
     */
    fun startMotionSensing() {
        if (gyroscope != null) {
            sensorManager.registerListener(sensorListener, gyroscope, SensorManager.SENSOR_DELAY_NORMAL)
        } else if (accelerometer != null) {
            sensorManager.registerListener(sensorListener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    /**
     * Function to STOP the motion sensing.
     */
    fun stopMotionSensing() {
        if (initialized)
            sensorManager.unregisterListener(sensorListener)
    }
}

