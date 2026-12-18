
# D&D Campaign Companion

An Android application designed to support tabletop Dungeons & Dragons campaigns by bringing character management, campaign organisation, dice rolling, session tools, encounter tracking, notes, and photography together in one portable application.

The application is designed to make campaigns easier to manage and play on the move, reducing the need to carry physical dice, paper character sheets, notebooks, and separate campaign resources.

**Repository:** [DnD Campaign Companion](https://github.com/S00273249/DnDCampaignCompanion)

**Interactive Prototype:** [Figma Click-Through Prototype](https://www.figma.com/proto/S5w2UNt7AeytPe460m73ku/D-D-Campaign-Companion-%E2%80%93-Wireframes---Prototype?node-id=4023-3630&p=f&viewport=526%2C376%2C0.07&t=dcKuLGx5cr5LX1Wr-1&scaling=min-zoom&content-scaling=fixed&page-id=4023%3A1148)

**Full Wireframes and Design:** [Figma Design File](https://www.figma.com/design/S5w2UNt7AeytPe460m73ku/D-D-Campaign-Companion-%E2%80%93-Wireframes---Prototype?node-id=1-2&t=uaOxFfOBd1MBvPHs-1)

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
  - [Profiles and Campaign Management](#profiles-and-campaign-management)
  - [Character Management](#character-management)
  - [Campaign Sessions](#campaign-sessions)
  - [Active Session Workspace](#active-session-workspace)
  - [Dice Roller](#dice-roller)
  - [Journal and Dungeon Master Notes](#journal-and-dungeon-master-notes)
  - [Encounter Tracker](#encounter-tracker)
  - [Camera and Campaign Gallery](#camera-and-campaign-gallery)
  - [Session Reminders](#session-reminders)
  - [Theme Preferences](#theme-preferences)
- [User Roles](#user-roles)
- [Technology Stack](#technology-stack)
- [Application Architecture](#application-architecture)
- [Project Structure](#project-structure)
- [Design and User Experience](#design-and-user-experience)
- [Installation and Setup](#installation-and-setup)
- [Permissions and Device Features](#permissions-and-device-features)
- [Testing](#testing)
- [Privacy and Data Storage](#privacy-and-data-storage)
- [Future Development](#future-development)
- [Author](#author)

---

## Overview

D&D Campaign Companion is a local-first Android application developed to support the organisation and gameplay of tabletop Dungeons & Dragons campaigns.

A campaign involves a variety of information that players and the Dungeon Master (DM) repeatedly need to access. This includes character statistics, inventory, spells, campaign details, session records, notes, dice results, encounter information, and photographs.

The application consolidates these resources into a single mobile interface, providing a portable alternative to managing campaign information through separate applications, paper records, and physical accessories.

The application supports both players and Dungeon Masters through role-specific workspaces and campaign membership. A shared-device workflow allows participants to use a single device, with the selected profile, campaign, and membership role determining the information and functionality available.

The application is designed to operate locally without requiring an online service or account system.

### Project Objectives

- Provide a portable companion for tabletop Dungeons & Dragons campaigns.
- Consolidate campaign information and common gameplay tools into one application.
- Support both players and Dungeon Masters through role-specific functionality.
- Provide structured management of profiles, campaigns, characters, and sessions.
- Implement local persistence so campaign information remains available between application launches.
- Incorporate device sensors to provide interactive gameplay and automatic theme adaptation.
- Provide a responsive interface that supports both portrait and landscape orientations.
- Develop a maintainable Android application using modern Kotlin and Jetpack Compose architecture.

---

## Features

### Profiles and Campaign Management

The application supports multiple local user profiles and campaigns.

Users can:

- Create profiles.
- View and select existing profiles.
- Edit profile information.
- Delete profiles.
- Create and manage campaigns.
- View campaign details.
- Manage campaign membership and roles.
- Assign characters to campaign members.
- Access campaign-specific sessions and resources.

Profiles allow different participants to use the application independently, while campaign memberships determine their participation and permissions within a campaign.

### Character Management

The application provides character records for storing and accessing player character information.

Character functionality includes:

- Create and manage character records.
- View character details and character sheets.
- Assign characters to campaign members.
- Manage character statistics and attributes.
- Track character level and hit points.
- Manage gold and inventory.
- Maintain spells and abilities.
- Access campaign-specific character information.

Characters can be accessed through the character management screens and the appropriate Active Session workspace.

### Campaign Sessions

Campaign sessions provide a structured way to organise individual game meetings.

Users can:

- Create campaign sessions.
- View scheduled sessions.
- Inspect session details.
- Start or enter an active session.
- Manage session information.
- Mark sessions as completed.

Sessions are associated with campaigns, allowing campaign activities and session records to remain organised.

### Active Session Workspace

The Active Session feature provides an in-session interface designed to make commonly used campaign tools accessible during gameplay.

The available workspace is determined by the selected campaign membership role.

#### Player Workspace

Players can access:

- Their assigned character sheet.
- Character statistics, inventory, spells, and abilities.
- Personal campaign journal.
- Dice roller.
- Personal dice roll history.
- Campaign photographs and gallery.

The player workspace provides convenient access to character information and gameplay tools without requiring participants to leave the active session context.

#### Dungeon Master Workspace

Dungeon Masters have access to additional campaign management and session control functionality.

The DM workspace includes:

- Session management and completion controls.
- Campaign party and player roster.
- Access to player character information.
- Private DM session notes.
- Encounter tracking and combat management.
- Campaign photographs and gallery.
- Encounter-specific dice rolling.

The DM can access player character information while retaining the additional management tools required to run the session.

### Dice Roller

The application includes an interactive dice roller designed for common tabletop gameplay requirements.

Features include:

- Select different dice types.
- Configure the number of dice to roll.
- Apply roll modifiers.
- Perform dice rolls.
- View roll results.
- Maintain personal dice roll history.
- Roll dice through an accelerometer-based shake gesture.
- Use animated and visually rendered 3D dice.

The dice roller is accessible independently and through the Active Session workspace.

#### Shake-to-Roll

The accelerometer allows users to initiate dice rolls through physical movement of the device.

The feature provides an alternative to manually pressing the roll button and adds a more interactive experience to the dice rolling functionality.

#### 3D Dice Visualisation

The dice roller includes custom 3D dice visuals and animations to enhance the presentation of individual rolls.

The visual design incorporates a dark fantasy aesthetic with layered backgrounds, warm gold accents, and custom dice rendering.

### Journal and Dungeon Master Notes

The application provides separate note-taking functionality for players and Dungeon Masters.

#### Player Journal

Players can:

- Create personal session notes.
- View saved notes.
- Edit existing notes.
- Delete notes.

The journal allows players to maintain their own campaign records and recollections.

#### DM Notes

Dungeon Masters can maintain private session notes.

DM note functionality includes:

- Create notes.
- View saved notes.
- Edit existing notes.
- Delete notes.

The separation between player journals and DM notes allows the Dungeon Master to maintain private campaign information independently of player records.

### Encounter Tracker

The Encounter Tracker provides tools for managing combat encounters during a campaign session.

Dungeon Masters can:

- Create encounters.
- Add player characters as combatants.
- Add enemies and other combatants.
- Manage combatant information.
- Track initiative.
- Advance combat turns.
- Roll dice for selected combatants.
- Access the encounter-specific dice roller.
- View encounter details.
- Review encounter history.

The encounter dice roller integrates with the selected combatant, providing contextual dice rolling from within the encounter management workflow.

### Camera and Campaign Gallery

The application includes camera and gallery functionality for recording campaign-related photographs.

Users can:

- Capture photographs using the device camera.
- Import existing photographs.
- View campaign photographs.
- Access photograph details.
- Manage stored photo records.
- Delete permitted photographs.

The gallery provides a central location for campaign images, allowing participants to capture and revisit visual information from their sessions.

### Session Reminders

The application includes scheduled session reminders using Android WorkManager.

Reminder intervals include:

- 24 hours before a session.
- 3 hours before a session.
- 1 hour before a session.
- 15 minutes before a session.

Users can configure reminder preferences through the application settings.

The reminder system schedules notifications for upcoming sessions and validates session information when reminder work executes.

### Theme Preferences

The application supports three appearance preferences:

- **Light** — A light fantasy-inspired interface.
- **Dark** — A dark fantasy-inspired interface.
- **Automatic** — Automatically selects the appearance based on ambient lighting conditions.

The theme system provides a consistent application-wide styling approach, including shared colours and themed interface components.

#### Ambient Light Sensor

When Automatic theme preference is enabled, the application uses the device ambient light sensor to determine the surrounding lighting conditions.

The sensor allows the application to switch between light and dark themes automatically.

Manual Light and Dark preferences remain available when users want to control the appearance themselves.

---

## User Roles

The application supports two primary campaign membership roles.

| Role | Description |
|---|---|
| Player | Accesses assigned character information, personal notes, dice tools, roll history, and campaign photographs. |
| Dungeon Master | Manages campaign sessions, party information, private notes, encounters, combatants, initiative, and additional session tools. |

The selected profile and campaign membership determine the available Active Session workspace.

This role-based approach allows the application to support different gameplay responsibilities while maintaining a shared campaign environment.

---

## Technology Stack

The application is developed using native Android technologies.

| Technology | Purpose |
|---|---|
| Kotlin | Primary application programming language. |
| Jetpack Compose | Declarative Android user interface development. |
| Material 3 | UI components, typography, and theming foundation. |
| Android Jetpack Navigation Compose | Application screen navigation. |
| Room | Local SQLite database persistence. |
| Android ViewModel | UI state management and separation of presentation logic. |
| Kotlin Coroutines | Asynchronous operations and background processing. |
| Kotlin Flow and StateFlow | Reactive data and UI state observation. |
| WorkManager | Scheduled session reminder processing. |
| DataStore | Persistent application preferences, including theme settings. |
| CameraX | Camera functionality and photo capture. |
| Android Sensor APIs | Accelerometer-based dice rolling and ambient light detection. |
| Gradle Kotlin DSL | Project configuration and build management. |

---

## Application Architecture

The application follows a layered architecture that separates presentation, application logic, and local data persistence.

The primary architectural components are:

### UI Layer

The UI layer is implemented using Jetpack Compose.

It is responsible for:

- Displaying application screens.
- Collecting user input.
- Rendering application state.
- Providing navigation controls.
- Observing ViewModel state.
- Displaying loading, success, and error states.

Composable screens are organised by application feature to keep the interface code structured and maintainable.

### ViewModel Layer

ViewModels manage presentation logic and UI state.

They are responsible for:

- Processing user actions.
- Coordinating data operations.
- Exposing observable UI state.
- Managing asynchronous tasks.
- Connecting the UI to repository functionality.

The use of ViewModels separates screen presentation from data management and application logic.

### Repository Layer

Repositories provide an abstraction between ViewModels and the data layer.

They are responsible for:

- Providing access to application data.
- Coordinating database operations.
- Separating data access from presentation logic.
- Supporting maintainable and testable application functionality.

### Data Access Object Layer

Room DAOs define database access operations.

They provide methods for:

- Creating records.
- Reading stored information.
- Updating records.
- Deleting records.
- Observing changes in local database data.

### Room Database

Room provides the application's local persistence layer.

Stored data includes campaign-related records such as profiles, campaigns, characters, sessions, notes, dice history, encounters, combatants, and other associated information.

The database allows application information to remain available across application launches without requiring an online service.

### Architecture Overview

```text
+-------------------------------+
|        Jetpack Compose       |
|             UI                |
+-------------------------------+
                |
                v
+-------------------------------+
|           ViewModels          |
|      UI State and Logic       |
+-------------------------------+
                |
                v
+-------------------------------+
|          Repositories          |
|       Data Coordination        |
+-------------------------------+
                |
                v
+-------------------------------+
|          Room DAOs             |
|       Database Access          |
+-------------------------------+
                |
                v
+-------------------------------+
|         Room Database          |
|      Local SQLite Storage      |
+-------------------------------+
```

---

## Project Structure

The project is organised by application feature, with presentation, data, and supporting components separated where appropriate.

The primary application package is:

```text
ie.daniel.dndcampaigncompanion
```

The application is structured around feature-based packages, including:

```text
ie.daniel.dndcampaigncompanion
|
+-- core
|   +-- Shared application functionality
|
+-- data
|   +-- Database and persistence components
|   +-- Room entities and DAOs
|   +-- Repository implementations
|
+-- feature
|   +-- profile
|   +-- campaign
|   +-- character
|   +-- session
|   +-- active session
|   +-- dice roller
|   +-- journal
|   +-- encounters
|   +-- camera and gallery
|   +-- settings
|
+-- ui
|   +-- components
|   +-- theme
|
+-- MainActivity
```

Individual feature packages contain the components required to implement their functionality, including screens, ViewModels, data models, and supporting logic.

The structure allows features to be developed and maintained independently while sharing common application components.

---

## Design and User Experience

The application was designed with a fantasy-inspired visual identity appropriate to its Dungeons & Dragons setting.

The interface incorporates:

- A consistent application-wide theme system.
- Dark and light appearance options.
- Custom fantasy-inspired background artwork.
- Shared colour and typography definitions.
- Role-specific Active Session workspaces.
- Navigation designed around campaign management and in-session use.
- Portrait and landscape responsive layouts.
- Themed headers and navigation components.
- Custom dice visuals and animations.

The Dice Roller provides the primary visual reference for the application's dark appearance, using deep burgundy, charcoal, warm gold accents, and layered visual elements.

The light theme provides an alternative appearance while maintaining consistency across the application.

### Design Documentation

The original wireframes and interactive prototype are available in Figma.

- [Interactive Click-Through Prototype](https://www.figma.com/proto/S5w2UNt7AeytPe460m73ku/D-D-Campaign-Companion-%E2%80%93-Wireframes---Prototype?node-id=4023-3630&p=f&viewport=526%2C376%2C0.07&t=dcKuLGx5cr5LX1Wr-1&scaling=min-zoom&content-scaling=fixed&page-id=4023%3A1148)
- [Full Wireframes and Design File](https://www.figma.com/design/S5w2UNt7AeytPe460m73ku/D-D-Campaign-Companion-%E2%80%93-Wireframes---Prototype?node-id=1-2&t=uaOxFfOBd1MBvPHs-1)

The prototype demonstrates the planned navigation and screen interactions, while the full design file contains the wireframes used during application planning and development.

---

## Installation and Setup

### Requirements

To build and run the application, the following are required:

- Android Studio.
- Android SDK and Android build tools compatible with the project configuration.
- Kotlin and Gradle support through the Android Studio project.
- An Android device or emulator.
- A device running Android 8.0 (API 26) or later.

A physical Android device is recommended for testing the accelerometer, ambient light sensor, camera functionality, and other hardware-dependent features.

### Clone the Repository

Clone the project from GitHub:

```bash
git clone https://github.com/S00273249/DnDCampaignCompanion.git
```

Navigate into the project directory:

```bash
cd DnDCampaignCompanion
```

### Open the Project

1. Launch Android Studio.
2. Select **Open**.
3. Navigate to the cloned `DnDCampaignCompanion` directory.
4. Open the project.
5. Allow Android Studio to synchronise the Gradle configuration and download the required dependencies.

### Build the Application

Once Gradle synchronisation has completed:

1. Select the application configuration.
2. Connect an Android device or start an emulator.
3. Build the project.
4. Run the application.

---

### Using the Application

The following steps provide a walkthrough of the application’s main functionality, from initial setup to testing the features available during an active session.

#### 1. Initial Setup

1. Launch the application.
2. Create a user profile to act as the Dungeon Master (DM).
3. Create additional profiles for the players participating in the campaign.
4. Switch to each player profile and create a player character for that profile.
5. Switch back to the DM profile.
6. Create a new campaign.
7. Add the player profiles to the campaign.
8. Switch to each player profile and assign the appropriate character to the campaign.

#### 2. Create a Campaign Session

1. Switch to the DM profile.
2. Navigate to the campaign and create a new session.
3. Set the session details and schedule it for a suitable time.
4. Save the session.

#### 3. Test Session Reminders and Theme Preferences

1. Navigate to the theme preferences screen.
2. Grant the required permissions when prompted.
3. Select **Automatic** theme mode to test the ambient light sensor and automatic theme switching.
4. Navigate to the notification preferences screen.
5. Grant notification permissions if prompted.
6. Schedule a session close to one of the available reminder intervals (24 hours, 3 hours, 1 hour, or 15 minutes) to test session reminder functionality using WorkManager.

#### 4. Start and Explore an Active Session

1. Switch to the DM profile.
2. Navigate to the scheduled campaign session and start it.
3. Enter the Active Session workspace.
4. Use the profile switcher to switch between the DM and player profiles.
5. Explore the Active Session workspace from both perspectives.
6. Visit each available tab and test its functionality, including session information, notes, dice rolling, and encounter management.

#### 5. Test Photo Capture and Import

1. Navigate to the gallery screen.
2. Grant camera and gallery permissions when prompted.
3. Test capturing a photo using the device camera.
4. Test importing an existing image from the device gallery.
5. Verify that the images are available within the application.

## Permissions and Device Features

The application uses Android permissions and device APIs to support its functionality.

| Permission / Device Feature | Purpose |
|---|---|
| Camera | Capture campaign photographs. |
| Photo access | Import and manage campaign photographs where required by the Android version and selected photo access method. |
| Notifications | Deliver scheduled campaign session reminders. |
| Accelerometer | Detect shake gestures to initiate dice rolls. |
| Ambient Light Sensor | Automatically adapt the application theme when Automatic appearance is selected. |

Notification permissions must be granted on Android versions that require runtime notification permission.

The ambient light sensor and accelerometer depend on device hardware availability.

---

## Testing

Testing was carried out throughout development to verify application functionality, data operations, and feature behaviour.

The project includes unit testing for selected application components and logic.

Testing areas include:

- Dice roller functionality.
- Dice instance creation and configuration.
- Dice roll ViewModel behaviour.
- Character-related operations.
- Encounter management.
- Theme switching.
- Session reminder functionality.
- Application state and data handling.

The application was also built and tested locally during development to verify integration between features and resolve compilation issues.

Tests can be executed through Android Studio or the Gradle wrapper.

```bash
./gradlew test
```

On Windows:

```bash
gradlew.bat test
```

Android instrumentation tests can be executed on a configured emulator or physical device where supported by the project test configuration.

---

## Privacy and Data Storage

D&D Campaign Companion is designed as a local-first application.

Campaign information is stored locally using Room rather than relying on an external online service.

The application does not require an online account or remote campaign synchronisation to use its core functionality.

Local storage supports:

- Profile records.
- Campaign information.
- Character records.
- Campaign membership.
- Session information.
- Player and DM notes.
- Dice roll history.
- Encounter information.
- Campaign-related records.

Photos and application preferences are managed through the relevant Android storage and preference mechanisms.

The local-first approach allows campaign information to remain accessible on the device without requiring an internet connection for core application functionality.

---

## Future Development

The application has reached its planned development completion stage for the current project.

Potential future enhancements could include:

- Campaign synchronisation between multiple devices.
- Online campaign collaboration.
- Additional character sheet customisation.
- Expanded encounter and combat functionality.
- Further accessibility and interface improvements.
- Additional gameplay tools and campaign utilities.
- Improved styling and responsiveness.

These are possible future extensions rather than requirements for the current completed application.

---

## Author

**Daniel McNamee**

Software Development Student  
Atlantic Technological University

GitHub: [S00273249](https://github.com/S00273249)

Project Repository: [DnD Campaign Companion](https://github.com/S00273249/DnDCampaignCompanion)

---

## Disclaimer

Dungeons & Dragons is a tabletop role-playing game published by Wizards of the Coast.

D&D Campaign Companion is an independent educational software project developed to support tabletop gameplay.

It is not an official Dungeons & Dragons application and is not affiliated with or endorsed by Wizards of the Coast.

Character information, campaign records, dice tools, and other functionality are intended to assist players and Dungeon Masters during their own campaigns.
