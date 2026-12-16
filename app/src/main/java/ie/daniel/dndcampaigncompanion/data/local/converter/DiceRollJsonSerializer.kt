package ie.daniel.dndcampaigncompanion.data.local.converter

import ie.daniel.dndcampaigncompanion.feature.dice.domain.RollResult
import org.json.JSONArray
import org.json.JSONObject

/**
 * Converts dice roll information into JSON for database storage.
 *
 * Dice selections and individual results are stored separately
 * so they can be retrieved and displayed in roll history.
 */
object DiceRollJsonSerializer {

    /**
     * Converts the selected dice types and quantities into JSON.
     */
    fun serializeDiceSelections(result: RollResult): String {
        val selections = JSONArray()

        result.configuration.diceSelections.forEach { selection ->
            val dice = JSONObject().apply {
                put("diceType", selection.diceType.name)
                put("quantity", selection.quantity)
                put("sides", selection.diceType.sides)
            }

            selections.put(dice)
        }

        return selections.toString()
    }

    /**
     * Converts the individual dice results into JSON.
     */
    fun serializeIndividualResults(result: RollResult): String {
        val individualResults = JSONArray()

        result.individualResults.forEach { dieResult ->
            val die = JSONObject().apply {
                put("diceType", dieResult.diceType.name)
                put("value", dieResult.value)
            }

            individualResults.put(die)
        }

        return individualResults.toString()
    }
}
