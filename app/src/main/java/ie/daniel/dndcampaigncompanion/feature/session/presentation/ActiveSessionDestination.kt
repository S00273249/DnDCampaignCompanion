package ie.daniel.dndcampaigncompanion.feature.session.presentation

/**
 * Defines the destinations available within an active session.
 *
 * The available destinations depend on whether the selected profile
 * belongs to a player or the Dungeon Master.
 *
 * Each destination has a display label and an emoji icon that can be
 * used by the session navigation UI.
 */
enum class ActiveSessionDestination(
    val label: String,
    val icon: String
) {
    // Player destinations
    CHARACTER("Character", "👤"),
    JOURNAL("Journal", "📝"),
    DICE("Dice", "🎲"),
    GALLERY("Camera & Gallery", "🖼️"),

    // Dungeon Master destinations
    SESSION("Session", "🗺️"),
    PARTY("Party", "👥"),
    NOTES("Notes", "📝"),
    TOOLS("Encounters", "🎲")
}