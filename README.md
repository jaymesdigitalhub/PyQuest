# PyQuest

### Learn Python. Practice Your Skills. Complete the Quest.

PyQuest is a gamified Python learning application designed to make
learning programming more interactive, engaging, and rewarding.

Built for Android, PyQuest brings structured learning, practical
exercises, knowledge assessments, and gamification together in one
learning experience.

Whether you're taking your first steps into programming or strengthening
your existing Python knowledge, PyQuest aims to help you learn
progressively and stay motivated.

------------------------------------------------------------------------

## Overview

Learning programming takes more than reading explanations. It requires
practice, consistency, and opportunities to test what you understand.

PyQuest is built around a simple idea:

**Make learning Python feel like completing a quest.**

The application combines a chapter-based learning experience with
exercises, assessments, experience points (XP), achievements, and
progress tracking.

## Features

### Structured Learning

-   A chapter-based Python learning curriculum.
-   Organized topics designed to support progressive learning.
-   A dedicated learning section for accessing chapters.

### Interactive Practice

-   Practical exercises to reinforce Python concepts.
-   Opportunities to apply what you've learned.
-   Practice sessions designed to support active learning.

### Knowledge Assessments

-   Short assessments to check understanding.
-   Randomized questions.
-   A passing requirement for assessment-based progression.
-   Assessment options for learners with existing knowledge.

### Gamification

-   Earn experience points (XP).
-   Track learning streaks.
-   Unlock achievements.
-   Monitor learning progress.
-   Review XP activity.

### Achievements

-   Unlock awards through learning activities.
-   View earned achievements.
-   Create shareable achievement cards.

### Personal Profile

-   View learning progress.
-   Track XP and achievements.
-   Review personal learning activity.

### User Interface

-   Custom Android interface.
-   Neumorphic-inspired visual elements.
-   Custom navigation experience.
-   Nunito typography.
-   JetBrains Mono typography for code-related elements.

### Local Data Persistence

-   Room database for structured local data.
-   DataStore for application preferences.
-   Local persistence for supported learning data and progress.

## Application Sections

PyQuest is organized around five primary sections:

  Section   Purpose
  --------- ------------------------------------
  Home      Learning overview and progress
  Learn     Access the Python curriculum
  Play      Practice and test Python knowledge
  Awards    View achievements and rewards
  Profile   View personal learning information

## Technology Stack

  Technology        Purpose
  ----------------- -------------------------------------
  Kotlin            Primary programming language
  Jetpack Compose   Native Android UI development
  Material 3        UI components and design foundation
  Room              Local database management
  DataStore         Local preferences and settings
  MVVM              Application architecture
  Gradle            Build automation
  GitHub Actions    Automated build workflow

## Architecture

PyQuest uses the Model-View-ViewModel (MVVM) architectural pattern to
separate user-interface responsibilities, application state, and data
management.

-   **Model:** Application data and data-management responsibilities.
-   **View:** User interface built with Jetpack Compose.
-   **ViewModel:** UI-related state and application logic.

## Getting Started

### Requirements

To work with the project, you may need:

-   Android Studio.
-   Android SDK.
-   Kotlin support.
-   Gradle.
-   Git.

### Clone the Repository

``` bash
git clone https://github.com/jaymesdigitalhub/PyQuest.git
```

Move into the project directory:

``` bash
cd PyQuest
```

Open the project in Android Studio and allow Gradle to synchronize the
project dependencies.

### Run the Application

1.  Open the project in Android Studio.
2.  Wait for Gradle synchronization to finish.
3.  Connect an Android device or start an emulator.
4.  Select the application run configuration.
5.  Run the application.

### Build a Debug APK

From the project root, run:

``` bash
./gradlew assembleDebug
```

If the build succeeds, the debug APK is usually generated at:

``` text
app/build/outputs/apk/debug/app-debug.apk
```

On Windows, use:

``` powershell
gradlew.bat assembleDebug
```

## Project Structure

The following is a typical overview of the repository layout. The exact
files and folders may differ as development continues.

``` text
PyQuest/
├── .github/
│   └── workflows/
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           ├── res/
│           └── AndroidManifest.xml
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
└── README.md
```

## Privacy and Data

PyQuest is designed with local data persistence for its core learning
experience. Room and DataStore are used for supported application data
and preferences.

Refer to the application's current implementation and repository
documentation for the exact data collected, stored, or transmitted. Do
not enter sensitive personal information into development builds.

## Development Status

PyQuest is under active development. Features, learning content, and
workflows may change as the application is tested and improved.

Development priorities include:

-   Improving the learning experience.
-   Refining the user interface.
-   Expanding and reviewing learning content.
-   Improving application stability.
-   Enhancing the gamification experience.

## Roadmap

Potential future improvements include:

-   More Python learning materials.
-   Additional practical programming challenges.
-   More achievements and rewards.
-   Improved learning analytics.
-   Accessibility improvements.
-   Further UI and performance refinements.

## Contributing

Suggestions, bug reports, and constructive feedback are welcome.

If you would like to contribute:

1.  Fork the repository.
2.  Create a feature branch.
3.  Make and test your changes.
4.  Commit your changes with a clear message.
5.  Open a pull request describing what you changed and why.

For major changes, open an issue first to discuss the proposal.

## License

No license has been specified in this repository yet. Until a license is
added, the source code remains subject to the rights of its copyright
holder. Please obtain permission before redistributing or reusing it.

## Author

**Jaymes**

-   GitHub: [@jaymesdigitalhub](https://github.com/jaymesdigitalhub)
-   Repository: [PyQuest](https://github.com/jaymesdigitalhub/PyQuest)

------------------------------------------------------------------------

```{=html}
<p align="center">
```
`<strong>`{=html}PyQuest`</strong>`{=html}`<br>`{=html} Learn. Practice.
Progress.
```{=html}
</p>
```
