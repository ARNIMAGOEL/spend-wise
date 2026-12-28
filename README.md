# SpendWise – Personal Expense Tracker

SpendWise is an Android application designed to help users manage their personal finances by tracking expenses, setting budgets, and monitoring spending habits through an intuitive interface.

## 📥 Download SpendWise

**[⬇️ Download SpendWise v1.0.0](https://github.com/ARNIMAGOEL/spend-wise/releases/tag/v1.0.0)**

Download the APK from GitHub Releases, install it on your Android device, and explore the application.


## Features

- **User Authentication:** Register and log in using Firebase Authentication.
- **Expense Management:** Add, edit, and manage transactions.
- **Budget Management:** Set budgets and monitor spending.
- **Analytics:** View expense summaries and category-wise spending.
- **Local Database:** Store transaction and budget data using Room.
- **Cloud Integration:** Firebase integration for user data and authentication.
- **Currency Conversion:** Retrieve currency exchange information using Retrofit and REST APIs.
- **Notifications:** Receive budget-related notifications.
- **Background Tasks:** Schedule background operations using WorkManager.
- **User Preferences:** Store application preferences using DataStore.

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | UI development |
| MVVM | Application architecture |
| Room | Local database |
| Firebase Authentication | User authentication |
| Cloud Firestore | Cloud data integration |
| Retrofit | REST API communication |
| WorkManager | Background task scheduling |
| DataStore | Persistent preferences |
| Coroutines & Flow | Asynchronous programming |

## Architecture

The application follows the MVVM (Model-View-ViewModel) architecture with a repository layer.

- **UI Layer:** Jetpack Compose screens.
- **ViewModel Layer:** Manages UI state and business logic.
- **Repository Layer:** Handles data operations and abstracts data sources.
- **Data Layer:** Handles local database, Firebase, API communication and preferences.

## Project Structure

```text
com.example.spendwise
│
├── data
│   ├── local
│   ├── notification
│   ├── preferences
│   ├── remote
│   ├── repository
│   ├── viewmodel
│   └── worker
│
├── navigation
│
└── ui
    ├── analytics
    ├── auth
    ├── budget
    ├── home
    ├── settings
    ├── theme
    └── transactions
```

## 📸 Screenshots

### Login Screen
<img src="https://raw.githubusercontent.com/ARNIMAGOEL/spend-wise/main/screenshots/login.jpeg" width="300">

### Home Screen
<img src="https://raw.githubusercontent.com/ARNIMAGOEL/spend-wise/main/screenshots/home.jpeg" width="300">

### Transactions
<img src="https://raw.githubusercontent.com/ARNIMAGOEL/spend-wise/main/screenshots/transactions.jpeg" width="300">

### Budget Management
<img src="https://raw.githubusercontent.com/ARNIMAGOEL/spend-wise/main/screenshots/budgets.jpeg" width="300">

### Analytics
<img src="https://raw.githubusercontent.com/ARNIMAGOEL/spend-wise/main/screenshots/analytics.jpeg" width="300">



1. Clone the repository:

```bash
git clone https://github.com/ARNIMAGOEL/spend-wise.git
```

2. Open the project in Android Studio.

3. Configure Firebase:
   - Create a Firebase project.
   - Register the Android application.
   - Download the `google-services.json` configuration file.
   - Place it inside the `app/` directory.

4. Configure any required API credentials.

5. Sync Gradle and run the application on an Android device or emulator.

## Future Improvements

- Improve automated test coverage.
- Enhance financial insights and reporting.
- Add further usability improvements.

## Author

Developed as a personal Android development project using Kotlin and modern Android technologies.
