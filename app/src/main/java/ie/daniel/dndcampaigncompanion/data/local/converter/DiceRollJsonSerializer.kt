package ie.daniel.dndcampaigncompanion.data.local.converter

import ie.daniel.dndcampaigncompanion.feature.dice.domain.RollResult
import org.json.JSONArray
import org.json.JSONObject

/**
 * Converts dice roll information into JSON for database storage.
 *
 * Dice selections and individual results are stored separately
 * so they can be retrieved and displayed in roll history.
 *
 * This object handles serialization only. It converts the existing
 * Kotlin data into JSON strings without modifying the original result.
 */
object DiceRollJsonSerializer {

    /**
     * Converts the selected dice types and quantities into JSON.
     *
     * Each selection records the dice type, quantity and number of sides.
     * The resulting JSON array is stored as a String in the database.
     */
    fun serializeDiceSelections(result: RollResult): String {
        // Creates a JSON array to hold each dice selection.
        val selections = JSONArray()

        // Iterates through the dice configuration used for the roll.
        // Each selection represents a dice type and its chosen quantity.
        result.configuration.diceSelections.forEach { selection ->

            // Creates a JSON object describing this particular selection.
            // apply allows multiple properties to be added to the same object.
            val dice = JSONObject().apply {
                // Stores the enum name rather than the Kotlin enum object.
                put("diceType", selection.diceType.name)

                // Stores how many dice of this type were rolled.
                put("quantity", selection.quantity)

                // Stores the number of sides on this dice type.
                // This allows the selection details to be reconstructed later.
                put("sides", selection.diceType.sides)
            }

            // Adds this dice selection to the overall JSON array.
            selections.put(dice)
        }

        // Converts the completed JSON array into a String
        // suitable for storing in a database column.
        return selections.toString()
    }

    /**
     * Converts the individual dice results into JSON.
     *
     * Each entry records the dice type and the value rolled by
     * an individual die, preserving the breakdown of the roll.
     */
    fun serializeIndividualResults(result: RollResult): String {
        // Creates a JSON array to hold the results of individual dice.
        val individualResults = JSONArray()

        // Iterates through every individual die result in the roll.
        result.individualResults.forEach { dieResult ->

            // Creates a JSON object containing this die's result.
            val die = JSONObject().apply {
                // Stores the dice type as its enum name.
                put("diceType", dieResult.diceType.name)

                // Stores the number rolled on this individual die.
                put("value", dieResult.value)
            }

            // Adds this individual result to the overall JSON array.
            individualResults.put(die)
        }

        // Converts the completed JSON array into a String
        // so the individual results can be persisted in the database.
        return individualResults.toString()
    }
}