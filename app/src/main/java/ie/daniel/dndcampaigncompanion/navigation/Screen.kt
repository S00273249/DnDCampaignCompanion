package ie.daniel.dndcampaigncompanion.navigation

/**
 * Stores the route names used by the application's navigation system.
 *
 * Keeping route names in one place helps avoid spelling mistakes and
 * makes it easier to maintain navigation between screens.
 *
 * Routes containing IDs use placeholders such as {campaignId}.
 * These placeholders are used by the Navigation component to identify
 * arguments that must be supplied when navigating to a destination.
 */
object Screen {

    // Profile navigation routes.
    // These routes do not require an ID to identify a specific profile.
    const val PROFILE_SELECTION = "profile_selection"
    const val PROFILE_CREATION = "profile_creation"
    const val PROFILE_EDIT = "profile_edit/{profileId}"
    const val PROFILE_MANAGEMENT = "profile_management"
    const val NOTIFICATION_SETTINGS = "notification_settings"
    const val THEME_SETTINGS = "theme_settings"

    // Builds the profile edit route using the ID of the profile being edited.
    // The {profileId} placeholder in PROFILE_EDIT is replaced with the actual ID.
    // This allows the destination screen to know which profile to load.
    fun profileEdit(profileId: String): String {
        return "profile_edit/$profileId"
    }

    // Campaign navigation routes.
    // Routes containing campaignId identify a specific campaign.
    const val CAMPAIGNS = "campaigns"
    const val CAMPAIGN_CREATION = "campaign_creation"
    const val CAMPAIGN_DETAILS = "campaign_details/{campaignId}"
    const val CAMPAIGN_EDIT = "campaign_edit/{campaignId}"
    const val CAMPAIGN_MEMBER_MANAGEMENT = "campaign_member_management/{campaignId}"
    const val CAMPAIGN_CHARACTER_ASSIGNMENT = "campaign_character_assignment/{campaignId}"

    // Builds the campaign details route for a specific campaign.
    // The campaign ID is inserted into the route so the details screen
    // can retrieve and display the correct campaign.
    fun campaignDetails(campaignId: String): String {
        return "campaign_details/$campaignId"
    }

    // Builds the campaign edit route for a specific campaign.
    // Supplies the ID of the campaign that should be loaded for editing.
    fun campaignEdit(campaignId: String): String {
        return "campaign_edit/$campaignId"
    }

    // Builds the campaign member management route for a specific campaign.
    // This allows the destination screen to manage members of the selected campaign.
    fun campaignMemberManagement(campaignId: String): String {
        return "campaign_member_management/$campaignId"
    }

    // Builds the character assignment route for a specific campaign.
    // The campaign ID identifies which campaign the character should be assigned to.
    fun campaignCharacterAssignment(campaignId: String): String {
        return "campaign_character_assignment/$campaignId"
    }

    // Character navigation routes.
    // Character IDs identify individual character records.
    const val CHARACTERS = "characters"
    const val CHARACTER_CREATION = "character_creation"
    const val CHARACTER_DETAILS = "character_details/{characterId}"
    const val CHARACTER_EDIT = "character_edit/{characterId}"

    // Builds the character details route for a specific character.
    // The character ID allows the details screen to load the correct record.
    fun characterDetails(characterId: String): String {
        return "character_details/$characterId"
    }

    // Builds the character edit route for a specific character.
    // Supplies the ID of the character that should be loaded for editing.
    fun characterEdit(characterId: String): String {
        return "character_edit/$characterId"
    }

    // Session navigation routes.
    // Campaign IDs identify the campaign whose sessions are being displayed
    // or created, while session IDs identify individual session records.
    const val SESSIONS = "sessions/{campaignId}"
    const val SESSION_CREATION = "session_creation/{campaignId}"
    const val SESSION_DETAILS = "session_details/{sessionId}"
    const val ACTIVE_SESSION = "active_session/{sessionId}"

    // Builds the sessions route for a specific campaign.
    // Allows the sessions screen to load sessions belonging to that campaign.
    fun sessions(campaignId: String): String {
        return "sessions/$campaignId"
    }

    // Builds the session creation route for a specific campaign.
    // Supplies the campaign ID so the new session can be associated with it.
    fun sessionCreation(campaignId: String): String {
        return "session_creation/$campaignId"
    }

    // Builds the session details route for a specific session.
    // The session ID allows the destination screen to load the correct session.
    fun sessionDetails(sessionId: String): String {
        return "session_details/$sessionId"
    }

    // Builds the active session route for a specific session.
    // The ID identifies which session the user is entering or managing.
    fun activeSession(sessionId: String): String {
        return "active_session/$sessionId"
    }

    // Dice roller and campaign gallery routes.
    // These screens do not require a specific record ID in their route.
    const val DICE_ROLLER = "dice_roller"
    const val CAMPAIGN_GALLERY = "campaign_gallery"
}