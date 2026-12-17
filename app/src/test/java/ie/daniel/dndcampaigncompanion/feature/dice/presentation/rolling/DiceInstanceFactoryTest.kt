package ie.daniel.dndcampaigncompanion.feature.dice.presentation.rolling

import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceRoller
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceSelection
import ie.daniel.dndcampaigncompanion.feature.dice.domain.DiceType
import ie.daniel.dndcampaigncompanion.feature.dice.domain.RollConfiguration
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiceInstanceFactoryTest {

    // Use a fixed random seed so the dice rolls are repeatable during testing.
    private val diceRoller = DiceRoller(Random(42))

    @Test
    fun `creates one instance for every individual die`() {
        // Select two D6 dice and one D20, giving us three dice in total.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 2),
                DiceSelection(DiceType.D20, 1)
            )
        )

        // Roll the selected dice to generate their individual results.
        val result = diceRoller.roll(configuration)

        // Convert the roll results into individual instances for the 3D scene.
        val instances = DiceInstanceFactory.createInstances(result)

        // There should be one visual instance for each of the three dice.
        assertEquals(3, instances.size)
    }

    @Test
    fun `preserves the dice types and individual results`() {
        // Select two D6 dice and one D20.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 2),
                DiceSelection(DiceType.D20, 1)
            )
        )

        // Generate a result containing the dice types and rolled values.
        val result = diceRoller.roll(configuration)

        // Create the visual dice instances from the roll result.
        val instances = DiceInstanceFactory.createInstances(result)

        // Check that every instance keeps the correct type of die.
        assertEquals(
            result.individualResults.map { it.diceType },
            instances.map { it.diceType }
        )

        // Check that every instance keeps its original rolled value.
        assertEquals(
            result.individualResults.map { it.value },
            instances.map { it.result }
        )
    }

    @Test
    fun `assigns a unique id to every die`() {
        // Select four D8 dice.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D8, 4)
            )
        )

        // Roll the dice and create their visual instances.
        val result = diceRoller.roll(configuration)
        val instances = DiceInstanceFactory.createInstances(result)

        // Each die should receive its own ID, starting at zero.
        assertEquals(
            listOf(0, 1, 2, 3),
            instances.map { it.id }
        )
    }

    @Test
    fun `centres a single die at the origin`() {
        // Select one D20 so the scene only needs to position one die.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D20, 1)
            )
        )

        // Roll the die and create its visual instance.
        val result = diceRoller.roll(configuration)
        val instance = DiceInstanceFactory.createInstances(result).single()

        // The origin is the centre point of the 3D coordinate system.
        // A single die should be positioned at (0, 0, 0).
        assertEquals(0f, instance.position.x, 0.001f)
        assertEquals(0f, instance.position.y, 0.001f)
        assertEquals(0f, instance.position.z, 0.001f)
    }

    @Test
    fun `assigns separate positions to multiple dice`() {
        // Select three D6 dice.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 3)
            )
        )

        // Roll the dice and create their visual instances.
        val result = diceRoller.roll(configuration)
        val instances = DiceInstanceFactory.createInstances(result)

        // Confirm that three separate instances were created.
        assertEquals(3, instances.size)

        // Check that the dice do not all share the same horizontal position.
        assertTrue(
            instances.map { it.position.x }.distinct().size > 1
        )

        // Check that the dice do not all share the same vertical position.
        assertTrue(
            instances.map { it.position.y }.distinct().size > 1
        )
    }

    @Test
    fun `each die instance has a result within its dice type range`() {
        // Select a D6, a D8 and a D20 to test different dice ranges.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 1),
                DiceSelection(DiceType.D8, 1),
                DiceSelection(DiceType.D20, 1)
            )
        )

        // Roll the selected dice and create their visual instances.
        val result = diceRoller.roll(configuration)
        val instances = DiceInstanceFactory.createInstances(result)

        // Check that every die has a result between 1 and its maximum value.
        instances.forEach { instance ->
            assertTrue(instance.result >= 1)
            assertTrue(instance.result <= instance.diceType.sides)
        }
    }
}