package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.local.SessionReminderPreferences
import ie.daniel.dndcampaigncompanion.data.repository.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationSettingsViewModelTest {

    // Controls the coroutines launched by the ViewModel during testing.
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        // Makes ViewModel coroutines use the test dispatcher.
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        // Restores the normal Main dispatcher after each test.
        Dispatchers.resetMain()
    }

    // Creates a ViewModel with mocked dependencies.
    // No real DataStore or database is used by these tests.
    private fun createViewModel(): NotificationSettingsViewModel {
        val dataStore = mock(ActiveProfileDataStore::class.java)
        val sessionRepository = mock(SessionRepository::class.java)

        // Provides default reminder preferences to the ViewModel.
        `when`(dataStore.sessionReminderPreferences)
            .thenReturn(flowOf(SessionReminderPreferences()))

        return NotificationSettingsViewModel(
            dataStore,
            sessionRepository
        )
    }

    @Test
    fun `starts with all reminder preferences enabled`() = runTest {
        // Creates the ViewModel using the default reminder settings.
        val viewModel = createViewModel()

        // Checks that all four reminders are enabled initially.
        assertEquals(true, viewModel.reminderPreferences.value.reminder24Hours)
        assertEquals(true, viewModel.reminderPreferences.value.reminder3Hours)
        assertEquals(true, viewModel.reminderPreferences.value.reminder1Hour)
        assertEquals(true, viewModel.reminderPreferences.value.reminder15Minutes)
    }

    @Test
    fun `changing 24 hour reminder saves preference and refreshes sessions`() = runTest {
        val dataStore = mock(ActiveProfileDataStore::class.java)
        val sessionRepository = mock(SessionRepository::class.java)

        `when`(dataStore.sessionReminderPreferences)
            .thenReturn(flowOf(SessionReminderPreferences()))

        val viewModel = NotificationSettingsViewModel(dataStore, sessionRepository)

        // Disables the 24-hour reminder.
        viewModel.setReminder24Hours(false)

        // Waits for the ViewModel's coroutine to finish.
        advanceUntilIdle()

        // Checks that the new setting was saved and sessions were rescheduled.
        verify(dataStore).setReminder24Hours(false)
        verify(sessionRepository).rescheduleAllPlannedSessionReminders()
    }

    @Test
    fun `changing 3 hour reminder saves preference and refreshes sessions`() = runTest {
        val dataStore = mock(ActiveProfileDataStore::class.java)
        val sessionRepository = mock(SessionRepository::class.java)

        `when`(dataStore.sessionReminderPreferences)
            .thenReturn(flowOf(SessionReminderPreferences()))

        val viewModel = NotificationSettingsViewModel(dataStore, sessionRepository)

        viewModel.setReminder3Hours(false)
        advanceUntilIdle()

        verify(dataStore).setReminder3Hours(false)
        verify(sessionRepository).rescheduleAllPlannedSessionReminders()
    }

    @Test
    fun `changing 1 hour reminder saves preference and refreshes sessions`() = runTest {
        val dataStore = mock(ActiveProfileDataStore::class.java)
        val sessionRepository = mock(SessionRepository::class.java)

        `when`(dataStore.sessionReminderPreferences)
            .thenReturn(flowOf(SessionReminderPreferences()))

        val viewModel = NotificationSettingsViewModel(dataStore, sessionRepository)

        viewModel.setReminder1Hour(false)
        advanceUntilIdle()

        verify(dataStore).setReminder1Hour(false)
        verify(sessionRepository).rescheduleAllPlannedSessionReminders()
    }

    @Test
    fun `changing 15 minute reminder saves preference and refreshes sessions`() = runTest {
        val dataStore = mock(ActiveProfileDataStore::class.java)
        val sessionRepository = mock(SessionRepository::class.java)

        `when`(dataStore.sessionReminderPreferences)
            .thenReturn(flowOf(SessionReminderPreferences()))

        val viewModel = NotificationSettingsViewModel(dataStore, sessionRepository)

        viewModel.setReminder15Minutes(false)
        advanceUntilIdle()

        verify(dataStore).setReminder15Minutes(false)
        verify(sessionRepository).rescheduleAllPlannedSessionReminders()
    }
}