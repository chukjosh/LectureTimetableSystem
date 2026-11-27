# Lecture Timetable & Venue Conflict Resolver

**CSC 303: Object-Oriented Programming in Java | Group 4**

A Java Swing desktop application for managing lecturers, courses, venues and lecture schedules. Before any lecture is saved, the application checks for lecturer clashes, venue clashes and venue capacity problems.

**OOP focus:** object associations, custom sorting with `Comparable` and `Comparator`, and collision detection.

---

## Table of contents

1. [Features](#features)
2. [Requirements](#requirements)
3. [Running the application](#running-the-application)
4. [Using the application](#using-the-application)
5. [Project structure](#project-structure)
6. [How the main ideas are implemented](#how-the-main-ideas-are-implemented)
7. [Data storage](#data-storage)
8. [Troubleshooting](#troubleshooting)
9. [Group members](#group-members)

---

## Features

| Area | What you can do |
|------|-----------------|
| Lecturers | Add, view, edit, delete and search lecturers |
| Courses | Add, view, edit, delete and search courses, each linked to a lecturer |
| Venues | Add, view, edit, delete and search venues with a seating capacity |
| Timetable | Schedule lectures, edit or delete them, sort them, and view a single day or a seven-day week |
| Conflict detection | Lecturer clashes, venue clashes (including partial overlaps) and venue capacity are checked before saving. Back-to-back sessions are allowed |
| Dashboard | Live totals for lecturers, courses, venues and schedules, plus a quick start guide |
| Sample data | One click fills every section with example records based on the department course allocation list. One click clears everything again |
| Interface | Consistent styling, responsive layout, searchable and sortable tables, forms that show errors without losing your input |
| Persistence | Everything is saved automatically to `data/timetable.ser` |

## Requirements

- JDK 17 or later (the JDK provides `javac` and `java`).
- A desktop environment that can run Swing.
- No Maven, Gradle or external libraries.

## Running the application

### Easiest: the packaged jar (no need to rerun the build)

`LectureTimetableSystem.jar` is included. Double-click it, or run:

```bash
java -jar LectureTimetableSystem.jar
```

Your data is saved in a `data` folder next to the jar, so it is found every time, wherever you start the program from. The jar is not tracked by Git (it is listed in `.gitignore`), so after cloning the repository build it first. To build a fresh jar, or after changing the code, run `build-jar.bat` (Windows) or `./build-jar.sh` (Linux/macOS).

### Run from source

#### Windows

1. Extract the project folder.
2. Double-click `run-gui.bat`.

Or from PowerShell in the project folder:

```powershell
./run-gui.bat
```

#### Linux and macOS

```bash
chmod +x run-gui.sh
./run-gui.sh
```

#### Compile and run manually

Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force -Path out
$sources = Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $sources
java -cp out com.lecturesystem.gui.SwingApplication
```

Linux and macOS:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
java -cp out com.lecturesystem.gui.SwingApplication
```

## Using the application

Follow this order the first time:

1. **Lecturers:** register at least one lecturer.
2. **Courses:** add courses and assign a lecturer to each.
3. **Venues:** add venues with their capacity.
4. **Timetable & Conflicts:** create lectures. If a clash or capacity problem exists, the form explains it and nothing is saved.

Tips:

- Press **Load sample data** in the sidebar (or on the Dashboard) to fill every section with example records, and **Clear all data** to remove everything. You can still add, edit and delete records one at a time.
- Double-click a row to edit it.
- Use the search box above each table to filter rows.
- On the Timetable page, use **Sort by**, **Daily view** and **Weekly view** to change what is shown, and **All lectures** to return to the full list.
- Choosing a course in the lecture form selects its lecturer automatically.
- Dates use `yyyy-mm-dd` and times use 24-hour `HH:mm`.

## Project structure

```text
LectureTimetableSystem/
├── README.md
├── LectureTimetableSystem.jar  # Ready-to-run packaged application
├── build-jar.bat               # Windows: build the jar
├── build-jar.sh                # Linux/macOS: build the jar
├── run-gui.bat                 # Windows: compile and run from source
├── run-gui.sh                  # Linux/macOS: compile and run from source
└── src/main/java/com/lecturesystem/
    ├── gui/                    # Swing interface
    │   ├── SwingApplication    # Entry point and main window
    │   ├── MainPanel           # Black sidebar, page area and status bar
    │   ├── DashboardPage       # Totals and quick start
    │   ├── ResourcePage        # Shared table page (search, toolbar, empty state)
    │   ├── LecturerPage        # Lecturer table and forms
    │   ├── CoursePage          # Course table and forms
    │   ├── VenuePage           # Venue table and forms
    │   ├── SchedulePage        # Timetable, sorting, daily and weekly views
    │   ├── FormDialog          # Reusable add/edit form
    │   ├── ActionButton        # Styled buttons
    │   ├── NavigationButton    # Sidebar buttons
    │   ├── Theme               # Colours, fonts and spacing in one place
    │   ├── WrapLayout          # Toolbar that wraps on narrow windows
    │   ├── ResponsiveGridLayout# Dashboard cards that reflow
    │   ├── UserMessages        # Error text and confirmation dialogs
    │   └── ApplicationContext  # What pages need from the main window
    ├── models/                 # Lecturer, Course, Venue, Schedule
    ├── repositories/           # DataStore (file persistence)
    └── services/               # TimetableService, ConflictResolver, ScheduleSorter, SampleData
```

## How the main ideas are implemented

- **Object associations:** a `Course` holds a `Lecturer`; a `Schedule` holds a `Course`, a `Lecturer` and a `Venue`.
- **`Comparable`:** `Schedule` implements `Comparable<Schedule>` to order by date, then start time, then ID.
- **`Comparator`:** `ScheduleSorter` provides ordering by course, venue and lecturer.
- **Collision detection:** `ConflictResolver` treats two lectures on the same date as overlapping when `newStart < existingEnd` and `newEnd > existingStart`. Equal end and start times are not a clash.
- **Capacity validation:** a course's student count must not exceed the venue capacity.
- **Layered design:** the GUI only talks to `TimetableService`; models hold their own validation rules.

## Data storage

Data is saved with Java serialization to `data/timetable.ser`. When you run the jar, the `data` folder sits next to the jar. When you run from source, it sits in the folder you launched from. Use **Clear all data** or delete this file to start fresh, and copy the `data` folder to back up your timetable.

Only load data files created by this application. Never deserialize files from untrusted sources.

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Double-clicking the jar does nothing | Install Java 17 or later, or run `java -jar LectureTimetableSystem.jar` in a terminal to see any message |
| "Compilation failed" | Install JDK 17 or later (not only a JRE) and make sure `javac` is on your PATH |
| "Could not start" with a data message | `data/timetable.ser` is damaged or from another version. Move or delete it and start again |
| Window looks cramped | Enlarge the window; the layout adapts and the minimum size is 820 x 520 |

## Group members

CSC 303 Group 4. The full list of names and matric numbers is in the project report.
