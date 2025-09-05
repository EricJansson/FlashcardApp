package se.umu.cs.erja0092.flashcardapp

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.util.Log
import kotlin.math.abs

class SensorListener(private val cardViewModel: CardViewModel) : SensorEventListener {

    private var lastXrot: Float = 0.0f
    private var lastYrot: Float = 0.0f
    private var lastZrot: Float = 0.0f

    private var lastXacc: Float = 0.0f
    private var lastYacc: Float = 0.0f
    private var lastZacc: Float = 0.0f
    private var isFlickDetected = false

    // Threshold for detecting quick changes in an acceleration fashion
    private val flickThresholdAcc = 6.0f
    private val returnThresholdAcc = 1.0f

    // Threshold for detecting quick changes in a rotation motion
    private val flickThresholdRotation = 4.0f
    private val returnThresholdRotation = 1.0f

    /**
     * This method delegates to specific handlers for accelerometer and gyroscope data.
     */
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            accelerometerChange(event)
        }
        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            rotationChange(event)
        }
    }

    /**
     * Called when the accuracy of the registered sensor changes.
     */
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        Log.d("sensor", "Accuracy change?")
    }

    /**
     * Handles changes in accelerometer data to detect quick flick movements.
     * If a flick is detected, it triggers the flipCard function in the CardViewModel.
     */
    private fun accelerometerChange(event: SensorEvent) {
        if (lastXacc == 0.0f && lastYacc == 0.0f && lastZacc == 0.0f) {
            lastXacc = event.values[0]
            lastYacc = event.values[1]
            lastZacc = event.values[2]
            return
        }
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        // Check if the change in values is greater than the threshold
        if (!isFlickDetected && (abs(x - lastXacc) > flickThresholdAcc ||
                    abs(y - lastYacc) > flickThresholdAcc ||
                    abs(z - lastZacc) > flickThresholdAcc)) {
            Log.d("flicker", "      Acceleration flick detected! >>>")
            isFlickDetected = true
            if ((abs(x - lastXacc) > flickThresholdAcc))
                Log.d("flicker", "X: ${String.format("%.2f", abs(x - lastXacc))}")
            if ((abs(y - lastYacc) > flickThresholdAcc))
                Log.d("flicker", "Y: ${String.format("%.2f", abs(y - lastYacc))}")
            if ((abs(z - lastZacc) > flickThresholdAcc))
                Log.d("flicker", "Z: ${String.format("%.2f", abs(z - lastZacc))}")
            Log.d("flicker", "<<<")
        }
        // Check if the values return close to the original values
        if (isFlickDetected && (abs(x - lastXacc) < returnThresholdAcc &&
                    abs(y - lastYacc) < returnThresholdAcc &&
                    abs(z - lastZacc) < returnThresholdAcc)) {
            isFlickDetected = false
            Log.d("flicker", "      Acceleration flick RETURNED >>>")
            if ((abs(x - lastXacc) < returnThresholdAcc))
                Log.d("flicker", "X: ${String.format("%.2f", abs(x - lastXacc))}")
            if ((abs(y - lastYacc) < returnThresholdAcc))
                Log.d("flicker", "Y: ${String.format("%.2f", abs(y - lastYacc))}")
            if ((abs(z - lastZacc) < returnThresholdAcc))
                Log.d("flicker", "Z: ${String.format("%.2f", abs(z - lastZacc))}")
            Log.d("flicker", "<<<")
            // This flips the card during the active lesson.
            cardViewModel.flipCard()
        }
        // Update the last values
        lastXacc = x
        lastYacc = y
        lastZacc = z
    }

    /**
     * Handles changes in gyroscope data to detect quick flick rotations.
     * If a rotation flick is detected, it triggers the flipCard function in the CardViewModel.
     */
    private fun rotationChange(event: SensorEvent) {
        if (lastXrot == 0.0f && lastYrot == 0.0f && lastZrot == 0.0f) {
            lastXrot = event.values[0]
            lastYrot = event.values[1]
            lastZrot = event.values[2]
            return
        }
        // Current rotation values
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        // Check if the change in rotation is greater than the threshold
        if (!isFlickDetected && (abs(x - lastXrot) > flickThresholdRotation ||
                    abs(y - lastYrot) > flickThresholdRotation ||
                    abs(z - lastZrot) > flickThresholdRotation)) {
            Log.d("flicker", "      Rotation flick detected! >>>")
            isFlickDetected = true
            Log.d("flicker", "X: ${abs(x - lastXrot)}")
            Log.d("flicker", "Y: ${abs(y - lastYrot)}")
            Log.d("flicker", "Z: ${abs(z - lastZrot)}")
            Log.d("flicker", "<<<")
        }
        // Check if the values return close to the original values
        if (isFlickDetected && (abs(x - lastXrot) < returnThresholdRotation &&
                    abs(y - lastYrot) < returnThresholdRotation &&
                    abs(z - lastZrot) < returnThresholdRotation)) {
            isFlickDetected = false
            Log.d("flicker", "      Rotation flick RETURNED >>>")
            Log.d("flicker", "X: ${abs(x - lastXrot)}")
            Log.d("flicker", "Y: ${abs(y - lastYrot)}")
            Log.d("flicker", "Z: ${abs(z - lastZrot)}")
            Log.d("flicker", "<<<")
            // This flips the card during the active lesson.
            cardViewModel.flipCard()
        }
        // Update the last known rotation values
        lastXrot = x
        lastYrot = y
        lastZrot = z
    }

}
