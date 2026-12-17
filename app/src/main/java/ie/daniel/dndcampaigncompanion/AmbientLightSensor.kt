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
 *
 * It reports theme changes through a callback rather than directly
 * modifying the application's UI or theme.
 */
class AmbientLightSensor(
    context: Context
) {

    companion object {
        // Lux threshold below which the dark theme is selected.
        // This value represents a very dark environment.
        const val DARK_THEME_THRESHOLD_LUX = 10f

        // Lux threshold above which the light theme is selected.
        // This higher threshold creates a gap between the two decisions,
        // helping prevent constant switching when lighting fluctuates.
        const val LIGHT_THEME_THRESHOLD_LUX = 80f
    }

    // Android system service responsible for managing device sensors.
    //
    // SensorManager provides access to available sensors and allows
    // the application to register listeners for sensor readings.
    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // Retrieves the device's ambient light sensor, if available.
    //
    // TYPE_LIGHT identifies a sensor that measures surrounding illumination.
    // The result is nullable because not every device contains this hardware.
    private val lightSensor =
        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    // Remembers the current theme decision to prevent unnecessary switching.
    //
    // The initial value is dark mode. When a reading crosses a threshold,
    // the value is updated and the callback is notified.
    private var isDarkTheme = true

    // Receives ambient light readings from the Android sensor system.
    //
    // Keeping a reference to the listener allows it to be unregistered
    // later, preventing unnecessary sensor monitoring.
    private var sensorListener: SensorEventListener? = null

    /**
     * Indicates whether the device has an ambient light sensor.
     *
     * Some devices may not contain this hardware.
     *
     * This property allows the application to check sensor availability
     * before attempting to use automatic theme switching.
     */
    val isAvailable: Boolean
        get() = lightSensor != null

    /**
     * Begins monitoring ambient light.
     *
     * The supplied callback receives the updated theme decision
     * whenever the surrounding lighting crosses a threshold.
     *
     * A Boolean value of true represents dark mode,
     * while false represents light mode.
     */
    fun start(
        onThemeChanged: (Boolean) -> Unit
    ) {

        // Avoid registering a listener if the device has no light sensor.
        // The application can continue functioning using its normal theme.
        val sensor = lightSensor ?: return

        // Stop any existing monitoring first.
        // This avoids registering multiple listeners and receiving
        // duplicate sensor events if start() is called more than once.
        stop()

        // Create a listener that receives updates from the light sensor.
        //
        // SensorEventListener is an Android interface with callbacks
        // for sensor value changes and sensor accuracy changes.
        sensorListener = object : SensorEventListener {

            /**
             * Called by Android whenever the sensor reports a new reading.
             *
             * This method evaluates the current light level and decides
             * whether the application should change its theme.
             */
            override fun onSensorChanged(event: SensorEvent?) {

                // Ignore events that do not contain a valid light reading.
                // This prevents attempting to access a missing sensor value.
                if (event == null || event.values.isEmpty()) {
                    return
                }

                // The first sensor value represents ambient illumination in lux.
                // Lux is the measurement used to compare the environment
                // against the dark and light theme thresholds.
                val lux = event.values[0]

                // Determine whether the theme should change based on the reading.
                //
                // The when expression checks the light level against the
                // configured thresholds and performs the matching action.
                when {

                    // Switch to dark mode when the environment becomes
                    // sufficiently dark.
                    //
                    // Only notify the application if the current decision
                    // is light mode. This avoids repeatedly sending the
                    // same theme value for every sensor event.
                    lux < DARK_THEME_THRESHOLD_LUX -> {
                        if (!isDarkTheme) {
                            isDarkTheme = true
                            onThemeChanged(true)
                        }
                    }

                    // Switch to light mode when the environment becomes
                    // sufficiently bright.
                    //
                    // Only notify the application if the current decision
                    // is dark mode, preventing unnecessary theme updates.
                    lux > LIGHT_THEME_THRESHOLD_LUX -> {
                        if (isDarkTheme) {
                            isDarkTheme = false
                            onThemeChanged(false)
                        }
                    }

                    // Between the thresholds, keep the current theme.
                    //
                    // This creates hysteresis:
                    // the sensor must reach a different threshold before
                    // the theme changes back in the opposite direction.
                    //
                    // For example, after switching to dark mode at low lux,
                    // the environment must become brighter than 80 lux
                    // before switching back to light mode.
                    else -> Unit
                }
            }

            /**
             * Called when Android reports a change in sensor accuracy.
             *
             * No special accuracy handling is required for theme selection,
             * so this callback is intentionally left empty.
             */
            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
                // No special accuracy handling is required for theme selection.
            }
        }

        // Register the listener to receive ambient light readings.
        //
        // SENSOR_DELAY_NORMAL requests a normal update frequency,
        // suitable for monitoring environmental lighting without
        // requesting unnecessarily frequent sensor events.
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
     *
     * Unregistering the listener prevents unnecessary sensor activity
     * and helps reduce battery usage.
     */
    fun stop() {

        // Only unregister if a listener currently exists.
        //
        // The safe-call operator prevents a null reference from being used.
        sensorListener?.let { listener ->
            sensorManager.unregisterListener(listener)
        }

        // Clear the stored listener reference.
        // This indicates that monitoring is no longer active
        // and allows a new listener to be created by start().
        sensorListener = null
    }
}