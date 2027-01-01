# Mili — Smart Campus Water & Sanitation

**Group Lotus | WIA2007 Mobile Application Development | Universiti Malaya**

Mili is an Android application that helps the Universiti Malaya community locate campus water and restroom facilities, report maintenance issues, and support better campus water and sanitation management.

The project supports **United Nations Sustainable Development Goal 6 (SDG 6): Clean Water and Sanitation**, particularly targets 6.1, 6.2, 6.4, and 6.b.

## Overview

Finding a working water dispenser or a clean restroom on campus can be inconvenient when facility conditions are not clearly communicated. Reporting maintenance issues can also involve extra steps and delays.

Mili makes these processes more accessible through a mobile platform that connects students, campus facilities, and maintenance administrators.

## Features

### 1. Facility Locator
- Explore water dispensers and restrooms around Universiti Malaya.
- View facility information and reported conditions.
- Find relevant campus facilities more conveniently.

### 2. Community Reporting
- Submit reports about campus facility problems.
- Select issue tags and add descriptions.
- Include the facility type and specific location.
- Track submitted reports and their status.
- View report updates and notifications.

### 3. WaterQuest
- Encourage community participation in water conservation.
- Earn points through eligible activities.
- Complete water-saving missions and view the faculty leaderboard.
- Claim eco rewards using WaterQuest points.

### 4. Facility Reviews
- Rate and review campus facilities.
- View facility reviews and personal review history.
- Support community-based information sharing.

### 5. Mili Admin Workflow
- View campus reports in the Mili Admin Inbox.
- Update report statuses: New, Under Review, Under Maintenance, and Done.
- Notify students when their report status changes.

### 6. Accounts and Sign-In
- Email and password sign-in with email verification.
- Students sign in with a @siswa.um.edu.my address.
- Mili Admins sign in with a @staff.um.edu.my or Gmail address.

## AI-Powered Features

### 1. AI Maintenance Email Generator
Uses Google's Gemini models through Firebase AI to draft formal maintenance emails from submitted reports, including:
- Faculty and facility information.
- Specific facility location.
- Selected issue tags.
- Student-provided description.
- Reporter information.

Includes primary and fallback model handling for certain temporary errors and timeouts.

### 2. AI Campus Information Search
Uses Gemini with Google Maps grounding to retrieve information about Universiti Malaya faculties, buildings, and landmarks, focused on the Kuala Lumpur campus.

### 3. AI Smart Recommendations
Suggests nearby working alternatives when a selected facility has a fault or an open report.

### 4. Predictive Insights for Mili Admin
Analyses open reports to highlight dispensers that may run out soon and frequently reported problems.

## Technology Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI Framework | Jetpack Compose |
| UI Components | Material 3 |
| Architecture | ViewModel-based structure |
| Navigation | Navigation Compose |
| Backend | Firebase |
| Authentication | Firebase Authentication |
| Database | Cloud Firestore |
| AI Integration | Firebase AI / Gemini |
| Asynchronous Operations | Kotlin Coroutines and Flow |
| Serialization | Kotlinx Serialization |
| Build System | Gradle with Kotlin DSL |
| Version Control | Git and GitHub |

## Application Architecture

- **UI Layer:** Compose screens for authentication, home, maps, activities, reports, profile, notifications, and Mili Admin workflows.
- **ViewModel Layer:** Manages application state and coordinates UI interactions with repositories.
- **Repository Layer:** Handles reports, user information, notifications, and facility data.
- **AI Layer:** Powers email generation, campus search, recommendations, and predictive insights.
- **Backend Layer:** Firebase Authentication and Cloud Firestore.

## Getting Started

### Prerequisites

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- A Firebase project
- An Android device or emulator (Android 7.0 or later)

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/nadiyahace/Milli-App-Repository.git
   ```

2. Open the project in Android Studio.
3. Complete the configuration below.
4. Sync the Gradle project.
5. Build and run on an Android device or emulator.

### Configuration

- Copy `app/google-services.json.example` to `app/google-services.json` and fill in your Firebase project values.
- Provide the required local environment and secrets configuration.
- Enable Firebase Authentication, Cloud Firestore, and Firebase AI.
- Publish the rules in `firestore.rules` to your Firebase project.
- Do not commit private credentials, API keys, or secret files.

## Project Structure

```text
Milli-App-Repository/
├── app/
│   └── src/main/
│       ├── java/com/example/
│       │   ├── core/
│       │   ├── data/
│       │   │   ├── ai/
│       │   │   └── model/
│       │   ├── ui/
│       │   │   ├── activities/
│       │   │   ├── auth/
│       │   │   ├── components/
│       │   │   ├── home/
│       │   │   ├── maps/
│       │   │   ├── notifications/
│       │   │   ├── profile/
│       │   │   ├── report/
│       │   │   ├── splash/
│       │   │   ├── technician/
│       │   │   ├── theme/
│       │   │   └── viewmodel/
│       │   └── MainActivity.kt
│       └── AndroidManifest.xml
├── gradle/
├── firestore.rules
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Project Status

Mili is an academic project for WIA2007 Mobile Application Development at Universiti Malaya.

Some features may use demonstration data or local preview sessions. Firebase and AI features depend on the configured services and runtime environment.

## Sustainable Development Goals

- **SDG 6.1:** Supporting access to safe and affordable drinking water.
- **SDG 6.2:** Supporting sanitation and hygiene.
- **SDG 6.4:** Encouraging water-use efficiency.
- **SDG 6.b:** Promoting community participation in water and sanitation management.

## Team Lotus

| Member | Role |
|---|---|
| Ahdys | Project Manager & Stakeholder Liaison |
| Nadiyah | UI/UX Designer & Frontend Developer |
| Rara | Lead Backend & Database Developer |
| Carissa | AI Integration & Backend Developer |
| Keisha | QA / Testing Lead & Video Producer |

## Acknowledgements

This project was developed as part of the WIA2007 Mobile Application Development course at Universiti Malaya.
