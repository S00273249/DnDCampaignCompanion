package ie.daniel.dndcampaigncompanion.feature.encounter.presentation

import ie.daniel.dndcampaigncompanion.data.repository.DiceRollRepository
import ie.daniel.dndcampaigncompanion.data.repository.EncounterRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.Mockito.mock

class EncounterViewModelTest {

    // Creates the ViewModel with mocked repositories.
    // These tests do not access the real database.
    private fun createViewModel(): EncounterViewModel {
        val encounterRepository = mock(EncounterRepository::class.java)
        val diceRollRepository = mock(DiceRollRepository::class.java)

        return EncounterViewModel(
            encounterRepository,
            diceRollRepository
        )
    }

    @Test
    fun `starts with empty encounter state`() {
        val viewModel = createViewModel()

        // The tracker should start without encounters or combatants.
        assertEquals(emptyList<Any>(), viewModel.uiState.value.encounters)
        assertEquals(emptyList<Any>(), viewModel.uiState.value.combatants)
        assertNull(viewModel.uiState.value.activeEncounter)
        assertNull(viewModel.uiState.value.selectedCombatantId)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `loading session with blank campaign ID shows error`() {
        val viewModel = createViewModel()

        // A blank campaign ID is not a valid session context.
        viewModel.loadSession(
            campaignId = "",
            sessionId = "session1",
            dmUserId = "dm1"
        )

        // The ViewModel should report the missing required information.
        assertEquals(
            "A campaign, session and profile must be selected.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `loading session with blank session ID shows error`() {
        val viewModel = createViewModel()

        viewModel.loadSession(
            campaignId = "campaign1",
            sessionId = "",
            dmUserId = "dm1"
        )

        assertEquals(
            "A campaign, session and profile must be selected.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `loading session with blank DM profile shows error`() {
        val viewModel = createViewModel()

        viewModel.loadSession(
            campaignId = "campaign1",
            sessionId = "session1",
            dmUserId = ""
        )

        assertEquals(
            "A campaign, session and profile must be selected.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `clearing error removes error message`() {
        val viewModel = createViewModel()

        // Trigger a validation error first.
        viewModel.loadSession(
            campaignId = "",
            sessionId = "session1",
            dmUserId = "dm1"
        )

        // Clear the error as the UI would after dismissing it.
        viewModel.clearError()

        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `selecting unknown combatant does not change selection`() {
        val viewModel = createViewModel()

        // No combatants have been loaded, so this ID is not valid.
        viewModel.selectCombatant("unknown-combatant")

        // The ViewModel should not store an ID that isn't in its list.
        assertNull(viewModel.uiState.value.selectedCombatantId)
    }

    @Test
    fun `updating initiative without active encounter shows error`() {
        val viewModel = createViewModel()

        // No encounter has been loaded yet.
        viewModel.updateInitiative(
            combatantId = "combatant1",
            initiative = 15
        )

        assertEquals(
            "There is no active encounter.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `updating HP without active encounter shows error`() {
        val viewModel = createViewModel()

        viewModel.updateHitPoints(
            combatantId = "combatant1",
            currentHp = 10
        )

        assertEquals(
            "There is no active encounter.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `advancing turn without active encounter shows error`() {
        val viewModel = createViewModel()

        viewModel.advanceTurn()

        assertEquals(
            "There is no active encounter.",
            viewModel.uiState.value.errorMessage
        )
    }
}