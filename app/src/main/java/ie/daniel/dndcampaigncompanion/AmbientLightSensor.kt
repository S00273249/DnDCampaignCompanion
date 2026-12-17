package ie.daniel.dndcampaigncompanion

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * Monitors the surrounding ambient light level using the device's light sensor.
 *
 * The sensor reports illumination in lux.
 * Lower readings indicate darker surroundings, while higher readings
 * indicate brighter surroundings.
 *
 * This class determines whether the application should use its light
 * or dark theme when the user's theme preference is Automatic.
 */
class AmbientLightSensor(
    context: Context
) {

    companion object {
        // Lux threshold below which the dark theme is selected.
        const val DARK_THEME_THRESHOLD_LUX = 10f

        // Lux threshold above which the light theme is selected.
        const val LIGHT_THEME_THRESHOLD_LUX = 80f
    }

    // Android system service responsible for managing device sensors.
    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // Retrieves the device's ambient light sensor, if available.
    private val lightSensor =
        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    // Remembers the current theme decision to prevent unnecessary switching.
    private var isDarkTheme = true

    // Receives ambient light readings from the Android sensor system.
    private var sensorListener: SensorEventListener? = null

    /**
     * Indicates whether the device has an ambient light sensor.
     *
     * Some devices may not contain this hardware.
     */
    val isAvailable: Boolean
        get() = lightSensor != null

    /**
     * Begins monitoring ambient light.
     *
     * The supplied callback receives the updated theme decision
     * whenever the surrounding lighting crosses a threshold.
     */
    fun start(
        onThemeChanged: (Boolean) -> Unit
    ) {
        // Avoid registering a listener if the device has no light sensor.
        val sensor = lightSensor ?: return

        // Avoid registering multiple listeners simultaneously.
        stop()

        sensorListener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent?) {
                // Ignore events that do not contain a valid light reading.
                if (event == null || event.values.isEmpty()) {
                    return
                }

                // The first sensor value represents ambient illumination in lux.
                val lux = event.values[0]

                // Determine whether the theme should change based on the reading.
                when {
                    // Switch to dark mode when the environment becomes sufficiently dark.
                    lux < DARK_THEME_THRESHOLD_LUX -> {
                        if (!isDarkTheme) {
                            isDarkTheme = true
                            onThemeChanged(true)
                        }
                    }

                    // Switch to light mode when the environment becomes sufficiently bright.
                    lux > LIGHT_THEME_THRESHOLD_LUX -> {
                        if (isDarkTheme) {
                            isDarkTheme = false
                            onThemeChanged(false)
                        }
                    }

                    // Between the thresholds, keep the current theme.
                    // This prevents rapid switching when lighting fluctuates.
                    else -> Unit
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
                // No special accuracy handling is required for theme selection.
            }
        }

        // Register the listener to receive ambient light readings.
        sensorManager.registerListener(
            sensorListener,
            sensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )
    }

    /**
     * Stops monitoring ambient light.
     *
     * This should be called when Automatic mode is no longer active
     * or when the application moves into the background.
     */
    fun stop() {
        sensorListener?.let { listener ->
            sensorManager.unregisterListener(listener)
        }

        sensorListener = null
    }
}