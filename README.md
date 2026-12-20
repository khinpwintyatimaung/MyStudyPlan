# MyStudyPlan — Course Planner (Android)

An Android app for planning study courses, built with **Kotlin** and **Jetpack Compose**. Users add courses with their duration, tracks and description; the courses are stored locally in an **SQLite** database and shown in a list that can be managed on the device.

## Features
- Add a course with name, duration, tracks and description
- Save courses to a local **SQLite** database (works offline)
- View all saved courses in a scrollable list
- Delete a course from the list and the database
- Empty-state message when no courses are saved
- Material 3 design with Jetpack Compose

## Tech Used
| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, Material Icons |
| Storage | SQLite via `SQLiteOpenHelper` |
| Build | Gradle (Kotlin DSL), Android Studio |

## How It Works
- `DBHandler.kt` extends `SQLiteOpenHelper`. It creates the courses table and provides `addNewCourse()`, `getAllCourses()` and `deleteCourse()`.
- `MainActivity.kt` contains the Compose UI: an input form (`AddDataToDatabase`), the course list (`CourseListView`) and a row for each course (`CourseRow`). The list updates after each add or delete.

## Project Structure
```
app/src/main/java/my/edu/aiu/app/mystudyplan/
├── MainActivity.kt   # Compose screens: form, course list, course rows
├── DBHandler.kt      # SQLite database helper (create, insert, read, delete)
└── ui/theme/         # Colours, typography and theme
```

## How to Run
1. Clone the repository:
   ```bash
   git clone https://github.com/khinpwintyatimaung/MyStudyPlan.git
   ```
2. Open the folder in **Android Studio** and let Gradle sync.
3. Run the app on an emulator or Android device.

## What I Learned
- Persisting data locally with SQLite in Android
- Building forms and lists with Jetpack Compose state
- Separating the data layer (database helper) from the UI

## Author
**Khin Pwint Yati Maung** — Computer Science student, Albukhary International University
