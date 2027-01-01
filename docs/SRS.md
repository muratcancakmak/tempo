# Tempo: Software Requirements Specification (SRS), V1

*2026-12-08*

## Scope

V1 is a mobile-friendly web app in which a single user logs workouts, adds races and tracks progress.

Out of scope: personal plans, social features, nutrition, live GPS tracking and automatic transfer from a watch.

## Workout Log

| ID | Requirement |
|---|---|
| FR-1 | The user can create an account with email and password, sign in and sign out. |
| FR-2 | The user can add a running, walking, cycling, swimming or strength workout. |
| FR-3 | Every record requires date and duration; note, average heart rate and perceived effort (1-10) are optional. |
| FR-4 | Distance is required for running, walking, cycling and swimming; pace or speed is calculated automatically. Walking also shows step count (entered manually or read from the file). |
| FR-5 | For strength workouts, exercise, sets, reps and weight can be entered. |
| FR-6 | Workouts can be imported from GPX, TCX or FIT files. |
| FR-7 | The user is warned if the same workout is uploaded a second time. |
| FR-8 | Records can be listed, filtered by type and date, edited and deleted. |
| FR-14 | Sport-specific values can be entered optionally or read from a file: cadence for running, cadence and average power for cycling, pool length, number of lengths and stroke count for swimming. |
| FR-15 | The user can enter an FTP value with its measurement date and view the FTP history. |

## Race Calendar and Analysis

| ID | Requirement |
|---|---|
| FR-9 | The user can add a race with name, date, sport and distance, and can edit and delete it. |
| FR-10 | Days remaining until the upcoming race are shown; adding a race is not required. |
| FR-11 | Weekly and monthly total duration and distance are shown per sport. |
| FR-12 | Change in pace or speed over time is shown as a chart. |
| FR-13 | Change in lifted weight is shown for a selected strength exercise. |
| FR-16 | Training days per week and the streak of consecutive weeks are shown. |
| FR-17 | The percentage change in weekly load (duration and distance) from the previous week is shown. |
| FR-18 | Personal records are shown: longest distance and highest weight per exercise. |
| FR-19 | For strength workouts, total volume (sets, reps and weight) and estimated one-rep max are shown. |
| FR-20 | Change in average heart rate at the same pace over time is shown. |
| FR-21 | Sport-specific analyses are shown when data exists: cadence for running; cadence, power and the ratio of average power to FTP for cycling; SWOLF for swimming. Without data, the related chart is not shown. |
| FR-22 | For workouts with a perceived effort value, effort can be compared with duration and heart rate. |

## Non-Functional Requirements

| ID | Requirement |
|---|---|
| NFR-1 | The interface works on phone and computer screens. |
| NFR-2 | Pages load within 3 seconds on a normal connection. |
| NFR-3 | Passwords are stored hashed and the connection uses HTTPS. |
| NFR-4 | Each user can access only their own data. |
| NFR-5 | The data model allows new devices and data sources to be added. |
| NFR-6 | The interface is in Turkish at first; English can be added later. |
