package ie.daniel.dndcampaigncompanion.feature.settings.presentation

import ie.daniel.dndcampaigncompanion.data.local.ActiveProfileDataStore
import ie.daniel.dndcampaigncompanion.data.local.ThemePreference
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
class ThemeSettingsViewModelTest {

    // Use a test dispatcher so ViewModel coroutines can run during unit tests.
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        // Replace the real Main dispatcher with our test dispatcher.
        // This allows viewModelScope to work in a normal unit test.
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        // Restore the original Main dispatcher after each test.
        Dispatchers.resetMain()
    }

    @Test
    fun `starts with automatic theme preference`() = runTest {
        // Create a mock DataStore that returns AUTOMATIC as the saved preference.
        val dataStore = mock(ActiveProfileDataStore::class.java)
        `when`(dataStore.themePreference).thenReturn(
            flowOf(ThemePreference.AUTOMATIC)
        )

        // Create the ViewModel using the mock DataStore.
        val viewModel = ThemeSettingsViewModel(dataStore)

        // Check the initial theme preference exposed by the ViewModel.
        assertEquals(
            ThemePreference.AUTOMATIC,
            viewModel.themePreference.value
        )
    }

    @Test
    fun `selecting light mode saves light preference`() = runTest {
        // Create a mock DataStore so no real preferences are changed.
        val dataStore = mock(ActiveProfileDataStore::class.java)
        `when`(dataStore.themePreference).thenReturn(
            flowOf(ThemePreference.AUTOMATIC)
        )

        // Create the ViewModel and select light mode.
        val viewModel = ThemeSettingsViewModel(dataStore)
        viewModel.setThemePreference(ThemePreference.LIGHT)

        // Allow the ViewModel's launched coroutine to finish.
        advanceUntilIdle()

        // Verify that the DataStore was asked to save LIGHT.
        verify(dataStore).setThemePreference(ThemePreference.LIGHT)
    }

    @Test
    fun `selecting dark mode saves dark preference`() = runTest {
        // Create a mock DataStore so no real preferences are changed.
        val dataStore = mock(ActiveProfileDataStore::class.java)
        `when`(dataStore.themePreference).thenReturn(
            flowOf(ThemePreference.AUTOMATIC)
        )

        // Create the ViewModel and select dark mode.
        val viewModel = ThemeSettingsViewModel(dataStore)
        viewModel.setThemePreference(ThemePreference.DARK)

        // Allow the ViewModel's launched coroutine to finish.
        advanceUntilIdle()

        // Verify that the DataStore was asked to save DARK.
        verify(dataStore).setThemePreference(ThemePreference.DARK)
    }
}