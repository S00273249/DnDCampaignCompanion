package ie.daniel.dndcampaigncompanion.feature.dice.domain

import org.junit.Assert
import org.junit.Test

class DiceRollerTest {

    // Create a DiceRoller that we can use to test the dice rolling logic.
    private val diceRoller = DiceRoller()

    @Test
    fun `roll generates correct number of dice`() {
        // Select two D6 dice and one D8, giving us three dice in total.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 2),
                DiceSelection(DiceType.D8, 1)
            )
        )

        // Roll the selected dice.
        val result = diceRoller.roll(configuration)

        // Check that the result contains exactly three individual dice.
        Assert.assertEquals(3, result.individualResults.size)
    }

    @Test
    fun `roll generates results within valid dice ranges`() {
        // Select one of every available dice type.
        val configuration = RollConfiguration(
            diceSelections = DiceType.entries.map {
                DiceSelection(it, 1)
            }
        )

        // Roll all the selected dice.
        val result = diceRoller.roll(configuration)

        // Check each result is at least 1 and no higher than that die's maximum.
        result.individualResults.forEach { die ->
            Assert.assertTrue(
                "Invalid result for ${die.diceType}",
                die.value in 1..die.diceType.sides
            )
        }
    }

    @Test
    fun `roll contains correct quantities of each dice type`() {
        // Select three D6 dice and two D20 dice.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 3),
                DiceSelection(DiceType.D20, 2)
            )
        )

        // Roll the selected dice.
        val result = diceRoller.roll(configuration)

        // Count how many D6 dice appear in the results.
        Assert.assertEquals(
            3,
            result.individualResults.count { it.diceType == DiceType.D6 }
        )

        // Count how many D20 dice appear in the results.
        Assert.assertEquals(
            2,
            result.individualResults.count { it.diceType == DiceType.D20 }
        )
    }

    @Test
    fun `roll applies positive modifier`() {
        // Select two D6 dice and add a modifier of 5.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 2)
            ),
            modifier = 5
        )

        // Roll the dice and calculate the final result.
        val result = diceRoller.roll(configuration)

        // Check that the modifier is recorded correctly.
        Assert.assertEquals(5, result.modifier)

        // The final total should equal the subtotal plus the modifier.
        Assert.assertEquals(result.subtotal + 5, result.total)
    }

    @Test
    fun `roll applies negative modifier`() {
        // Select one D20 and subtract 3 from the result.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D20, 1)
            ),
            modifier = -3
        )

        // Roll the die and calculate the final result.
        val result = diceRoller.roll(configuration)

        // Check that the negative modifier is recorded correctly.
        Assert.assertEquals(-3, result.modifier)

        // The final total should equal the subtotal minus 3.
        Assert.assertEquals(result.subtotal - 3, result.total)
    }

    @Test
    fun `roll records its configuration`() {
        // Create a configuration with two D8 dice and a modifier of 4.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D8, 2)
            ),
            modifier = 4
        )

        // Roll the dice using this configuration.
        val result = diceRoller.roll(configuration)

        // Check that the result remembers the configuration used to create it.
        Assert.assertEquals(configuration, result.configuration)
    }

    @Test
    fun `roll calculates subtotal from individual dice results`() {
        // Select three D6 dice and two D20 dice.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 3),
                DiceSelection(DiceType.D20, 2)
            )
        )

        // Roll the selected dice.
        val result = diceRoller.roll(configuration)

        // Calculate what the subtotal should be by adding every individual result.
        val expectedSubtotal = result.individualResults.sumOf { it.value }

        // Check that the DiceRoller calculated the same subtotal.
        Assert.assertEquals(
            expectedSubtotal,
            result.subtotal
        )
    }

    @Test
    fun `roll with zero modifier leaves subtotal unchanged`() {
        // Select two D8 dice without adding or subtracting anything.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D8, 2)
            ),
            modifier = 0
        )

        // Roll the dice.
        val result = diceRoller.roll(configuration)

        // Check that the modifier is zero.
        Assert.assertEquals(0, result.modifier)

        // With no modifier, the total should equal the subtotal.
        Assert.assertEquals(result.subtotal, result.total)
    }

    @Test
    fun `rolling a single die produces one valid result`() {
        // Select exactly one D6 dice.
        val configuration = RollConfiguration(
            diceSelections = listOf(
                DiceSelection(DiceType.D6, 1)
            )
        )

        // Roll the single selected die.
        val result = diceRoller.roll(configuration)

        // There should only be one individual result.
        Assert.assertEquals(1, result.individualResults.size)

        // Check that the result belongs to a D6.
        Assert.assertEquals(
            DiceType.D6,
            result.individualResults.single().diceType
        )

        // A D6 can only produce a result between 1 and 6.
        Assert.assertTrue(
            result.individualResults.single().value in 1..6
        )

        // The subtotal should equal the value of the single die.
        Assert.assertEquals(
            result.individualResults.single().value,
            result.subtotal
        )

        // With no modifier, the total should equal the subtotal.
        Assert.assertEquals(
            result.subtotal,
            result.total
        )
    }
}