# CodeAlpha Fitness Tracker

A modern Android fitness tracking application developed as **Task 3** of the **CodeAlpha App Development Internship**.

The app allows users to manually log daily fitness activities, track steps, workout duration, calories burned, review activity history, and monitor daily and weekly progress through a clean and user-friendly interface.

## Features

- Add daily fitness activities manually
- Track:
  - Steps
  - Calories burned
  - Workout duration
  - Exercise/activity type
  - Activity date
  - Optional notes
- Edit existing activities
- Delete activities with confirmation
- Filter activity history by:
  - All
  - Today
  - Last 7 Days
- Dashboard with daily fitness summary
- Weekly progress overview
- Weekly steps bar chart
- Goal progress bars
- Custom daily fitness goals
- Local data persistence using Room Database
- Daily workout reminder notifications
- Light and Dark Mode support
- Reset all saved activity data
- Clean Material Design interface

## Tech Stack

- **Language:** Java
- **UI:** XML Layouts
- **Architecture:** MVVM
- **Database:** Room Database
- **State Management:** ViewModel + LiveData
- **Navigation:** Android Navigation Component
- **Lists:** RecyclerView
- **Background Work:** WorkManager
- **Preferences:** SharedPreferences
- **Design:** Material Components

## App Structure

```text
com.codealpha.fitnesstracker
│
├── adapter
├── data
│   ├── dao
│   ├── database
│   ├── entity
│   └── repository
│
├── ui
│   └── dashboard
│       ├── activities
│       ├── components
│       ├── progress
│       └── settings
│
├── viewmodel
├── worker
└── MainActivity.java
```

## App Screens

### Dashboard

The dashboard displays the user's daily fitness summary, including:

- Steps completed
- Calories burned
- Workout duration
- Daily goal progress
- Recent activity

### Activities

The Activities screen allows users to:

- View all saved activities
- Add new activities
- Edit existing activities
- Delete activities
- Filter activities by:
  - All
  - Today
  - Last 7 Days

### Add / Edit Activity

Users can manually enter:

- Activity type
- Workout duration
- Calories burned
- Steps
- Activity date
- Optional notes

### Progress

The Progress screen displays:

- Weekly total steps
- Weekly calories burned
- Weekly workout duration
- Overall goal completion
- Progress bars
- 7-day steps bar chart

### Settings

Users can:

- Set custom daily step goals
- Set calorie goals
- Set workout duration goals
- Enable daily workout reminders
- Switch between Light and Dark Mode
- Reset all saved activity data

## How to Run

1. Clone the repository:

```bash
git clone https://github.com/ibrahim-codes1/CodeAlpha_FitnessTracker.git
```

2. Open the project in **Android Studio**.
3. Allow Gradle to sync.
4. Connect an Android device or start an emulator.
5. Click the **Run** button.

## CodeAlpha Task 3 Requirements

This project fulfills the requirements of **CodeAlpha Task 3: Fitness Tracker App**.

### Requirement 1

Track daily fitness activities such as:

- Steps
- Workouts
- Calories burned

**Implemented:** Yes

### Requirement 2

Allow users to manually log fitness data such as:

- Workout duration
- Exercise type
- Calories
- Steps

**Implemented:** Yes

### Requirement 3

Include a dashboard or summary screen showing daily and weekly progress.

**Implemented:** Yes

The application contains:

- Daily Dashboard
- Weekly Progress screen
- Goal completion indicators

### Requirement 4

Provide a simple, clean, and user-friendly UI with visual elements such as graphs or progress bars.

**Implemented:** Yes

The app includes:

- Material Design UI
- Progress bars
- Weekly bar chart
- Cards
- Bottom navigation
- Light/Dark Mode

### Requirement 5

Store fitness records locally or using Firebase.

**Implemented:** Yes

The application uses **Room Database** for local data storage.

## Additional Features

In addition to the required functionality, the application also includes:

- Edit Activity
- Delete Activity
- Activity filters
- Custom fitness goals
- Workout reminder notifications
- Dark Mode
- Reset activity data
- Persistent local storage

## Repository

**Repository Name:**

```text
CodeAlpha_FitnessTracker
```

GitHub:

```text
https://github.com/ibrahim-codes1/CodeAlpha_FitnessTracker
```

## Internship

This project was developed as part of the **CodeAlpha App Development Internship**.

## Author

**Ibrahim**

GitHub:

```text
https://github.com/ibrahim-codes1
```
