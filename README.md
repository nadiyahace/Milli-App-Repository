# Mili — Smart Campus Water & Sanitation
Link: https://case-of-the-day.vercel.app/
**Group Lotus | WIA2007 Mobile Application Development | Universiti Malaya**

Mili is an Android application designed to help the Universiti Malaya community locate campus water and restroom facilities, report maintenance issues, and support better campus water and sanitation management.

The project supports **United Nations Sustainable Development Goal 6 (SDG 6): Clean Water and Sanitation**, particularly targets 6.1, 6.2, 6.4, and 6.b.

## Overview

Finding a working water dispenser or a clean restroom on campus can be inconvenient when facility conditions are not clearly communicated. Reporting maintenance issues can also involve additional steps and delays.

Mili aims to make these processes more accessible through a mobile platform that connects students, campus facilities, and maintenance personnel.

## Features

### 1. Facility Locator
- Explore water dispensers and restroom facilities around Universiti Malaya.
- View facility information and reported conditions.
- Find relevant campus facilities more conveniently.

### 2. Community Reporting
- Submit reports about campus facility problems.
- Select issue tags and provide additional descriptions.
- Include facility type and specific location information.
- Track submitted reports and their status.
- View report updates and notifications.

### 3. WaterQuest
- Encourage community participation in campus water conservation.
- Earn points through eligible activities.
- Explore water-saving missions and faculty leaderboard information.

### 4. Facility Reviews
- Submit feedback about campus facilities.
- View facility reviews and personal review history.
- Support community-based facility information sharing.

### 5. Technician and Maintenance Workflow
- Provide maintenance personnel with access to relevant reports.
- Review reported facility issues.
- Update report statuses.
- Send status updates through the notification system.

## AI-Powered Features

### 1. AI Maintenance Email Generator
Uses Google's Gemini models through Firebase AI to generate formal maintenance email drafts based on submitted reports.

The generated draft can incorporate:
- Faculty and facility information.
- Specific facility location.
- Selected issue tags.
- Student-provided descriptions.
- Reporter information.

The implementation includes primary and fallback model handling for certain temporary errors and timeouts.

### 2. AI Campus Information Search
Uses Gemini with Google Maps grounding to retrieve relevant information about Universiti Malaya faculties, buildings, and campus landmarks.

The implementation is configured to focus on the Universiti Malaya Kuala Lumpur campus.

### 3. AI Smart Recommendations and Insights
AI-related recommendations and insights are part of the project's intended direction. Their availability and implementation may depend on the current application build and data configuration.

## Technology Stack

| Category | Technology |
|---|---|
| Language | Kotlin |
| UI Framework | Jetpack Compose |
| UI Components | Material 3 |
| Architecture | ViewModel-based application structure |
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

Mili separates its application responsibilities into UI, data, and application logic components.

- **UI Layer:** Compose screens for authentication, home, maps, activities, reports, profile, notifications, and technician workflows.
- **ViewModel Layer:** Manages application state and coordinates UI interactions with repositories.
- **Repository Layer:** Handles data operations, report management, user information, notifications, and facility-related data.
- **AI Layer:** Provides Gemini-powered maintenance email generation and campus information search.
- **Backend Layer:** Firebase Authentication and Cloud Firestore support authenticated users and cloud-based application data.

## Getting Started

### Prerequisites

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- Firebase project configuration
- A compatible Android device or emulator

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/nadiyahace/Milli-App-Repository.git
   ```

2. Open the project in Android Studio.

3. Configure the Firebase project for the application.

4. Set up the required local configuration files and secrets according to the project's configuration.

5. Sync the Gradle project.

6. Build and run the application on an Android device or emulator.

### Configuration Notes

The project uses Firebase services and the Secrets Gradle Plugin.

Before running the application:
- Configure the appropriate Firebase Android configuration file.
- Provide the required local environment and secrets configuration.
- Ensure Firebase Authentication, Cloud Firestore, and Firebase AI are configured for the project.
- Do not commit private credentials, API keys, or secret configuration files to the repository.

## Project Structure

```text
Milli-App-Repository/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/
│           │   ├── core/
│           │   ├── data/
│           │   │   ├── ai/
│           │   │   └── model/
│           │   ├── ui/
│           │   │   ├── activities/
│           │   │   ├── auth/
│           │   │   ├── components/
│           │   │   ├── home/
│           │   │   ├── maps/
│           │   │   ├── notifications/
│           │   │   ├── profile/
│           │   │   ├── report/
│           │   │   ├── technician/
│           │   │   ├── theme/
│           │   │   └── viewmodel/
│           │   └── MainActivity.kt
│           │
│           └── AndroidManifest.xml
│
├── gradle/
│   └── libs.versions.toml
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Project Status

Mili is developed as an academic mobile application project for WIA2007 Mobile Application Development at Universiti Malaya.

Some features may use demonstration data or local preview sessions. Availability of Firebase and AI-powered functionality depends on the configured project services and runtime environment.

## Sustainable Development Goals

Mili contributes to:

- **SDG 6.1:** Supporting access to safe and affordable drinking water.
- **SDG 6.2:** Supporting sanitation and hygiene.
- **SDG 6.4:** Encouraging water-use efficiency.
- **SDG 6.b:** Promoting local community participation in water and sanitation management.

## Team Lotus

Developed by Group Lotus for WIA2007 Mobile Application Development, Universiti Malaya.

| Member | Role |
|---|---|
| Ahdys | Project Manager & Stakeholder Liaison |
| Nadiyah | UI/UX Designer & Frontend Developer |
| Rara | Lead Backend & Database Developer |
| Carissa | AI Integration Specialist & Developer |
| Keisha | QA / Testing Lead & Video Producer |

## Acknowledgements

This project was developed as part of the WIA2007 Mobile Application Development course at Universiti Malaya.
