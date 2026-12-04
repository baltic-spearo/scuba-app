
<div align="center">

# 🤿 Scuba Dive Log App

### A Kotlin Console Application for Scuba Diver and Dive Management

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-7F52FF?logo=kotlin&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Build%20Tool-02303A?logo=gradle&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit%205-128%20Tests%20Passing-25A162?logo=junit5&logoColor=white)
![Version](https://img.shields.io/badge/Version-V3.0.0-blue)

Developed for the **Software Development Tools** module at  
**South East Technological University (SETU)**.

</div>

---

## About the Project

**Scuba Dive Log** is a Kotlin console application developed as part of the Software Development Tools module at South East Technological University (SETU).

The application allows users to manage scuba divers, logged dives and relationships between divers and dives.

The project currently supports:

- CRUD operations for divers, dives and relationships
- Many-to-many relationships between divers and dives
- Combined JSON and XML data persistence
- Searching and filtering diver records
- Diver statistics and dive analytics
- Dive archiving
- Organised console submenus
- Input validation and error handling
- Automated testing using JUnit 5

The project demonstrates an iterative software development approach, incorporating version control, automated testing, data persistence and structured application design.

---

## Features

### Diver Management

- Add and display registered divers
- Find divers by their unique ID
- Update individual diver details
- Delete existing divers
- Automatically generate unique diver IDs

### Dive Management

- Add and display logged dives
- Find dives by their unique ID
- Update individual dive details
- Delete existing dives
- Archive logged dives
- Automatically generate unique dive IDs
- Record dive location, date, depth, duration, water temperature, visibility, dive type and notes

### Relationship Management

- Assign divers to dives
- Remove divers from dives
- Update existing relationships
- Display divers assigned to a specific dive
- Display dives assigned to a specific diver
- Prevent duplicate relationships
- Validate diver and dive IDs
- Automatically remove associated relationships when deleting divers or dives

### Search and Filtering

- Search divers by full or partial name
- Perform case-insensitive searches
- Filter divers by certification
- Filter divers by minimum previous dive count

### Diver Statistics

- View the total number of registered divers
- Count divers by certification
- Identify experienced divers with 100 or more previous dives

### Dive Analytics

- View the total number of logged dives
- Count active and archived dives
- Calculate average dive depth
- Display maximum dive depth
- Calculate average dive duration
- Calculate total underwater time
- Calculate average water temperature

### Data Persistence

- Save and load all data using JSON
- Export and import all data using XML
- Preserve diver and dive IDs when loading saved records
- Automatically calculate the next available IDs after loading
- Preserve archived dive status
- Validate relationships when loading data
- Remove invalid and duplicate relationships from loaded data
- Handle missing and invalid files
- Preserve existing in-memory data when loading fails

### Input Validation

- Validate diver names, dates of birth, emails and certifications
- Prevent negative previous dive counts
- Validate dive dates, depths, durations and water temperatures
- Validate required text fields
- Handle invalid menu choices and user input
- Log application startup and exit

### Console Navigation

The application provides six organised submenus:

- Diver Management
- Dive Management
- Relationship Management
- Search and Filter
- Reports and Analytics
- Persistence

---

## Technologies Used

| Technology | Purpose |
|---|---|
| **Kotlin** | Main programming language |
| **Gradle** | Build automation and dependency management |
| **JUnit 5** | Automated unit testing (128 passing tests) |
| **Jackson** | JSON and XML data persistence |
| **Kotlin Logging & SLF4J** | Application logging |
| **IntelliJ IDEA** | Development environment |
| **Git & GitHub** | Version control and project management |

---

## Getting Started

### Prerequisites

- IntelliJ IDEA
- JDK 26

### Running the Application

1. Clone or download this repository.
2. Open the project in IntelliJ IDEA.
3. Allow Gradle to synchronise the dependencies.
4. Run `Main.kt`.
5. Follow the instructions displayed in the console.

---


## Application Preview

The application provides organised console menus for managing divers, logged dives, relationships, persistence and reports.

<div align="center">

| Main Menu | Relationship Management |
|---|---|
| <img src="images/scubalog.png" width="400"> | <img src="images/relation.png" width="400"> |

| Persistence | Reports and Analytics |
|---|---|
| <img src="images/persistance.png" width="400"> | <img src="images/report.png" width="400"> |

</div>

---


## Testing

The application includes **128 automated JUnit 5 tests**.

### Automated Testing

| Test Class | Number of Tests |
|---|---:|
| `DiverServiceTest.kt` | 49 |
| `LoggedDiveServiceTest.kt` | 37 |
| `DiverDiveServiceTest.kt` | 26 |
| `CombinedPersistenceServiceTest.kt` | 16 |
| **Total** | **128** |

The tests cover:

- Adding, retrieving, updating and deleting divers and dives
- Finding records by unique ID
- Searching and filtering divers
- Diver statistics and dive analytics
- Dive archiving
- Creating, retrieving, updating and deleting relationships
- Invalid IDs and duplicate relationship prevention
- Removing associated relationships
- JSON and XML persistence
- Combined saving and loading of all data
- Maintaining unique IDs after loading
- Preserving archived dive status
- Missing and invalid files
- Preserving existing data when loading fails
- Empty collections and boundary values

**Test Results: 128 passed, 0 failed.**

### Running the Tests

Run the following command from the project directory:

```bash
./gradlew test
```

### Manual Testing

The console menus, CRUD operations, input validation and persistence operations have also been manually tested.

---

## Project Structure

The application separates data models, business logic, persistence and user interaction into different components.

| File | Responsibility |
|---|---|
| `Main.kt` | Console menus and application flow |
| `Diver.kt` | Diver data model |
| `LoggedDive.kt` | Logged dive data model |
| `DiverDive.kt` | Diver-dive relationship model |
| `DiverService.kt` | Diver CRUD, searching, filtering and statistics |
| `LoggedDiveService.kt` | Dive CRUD, archiving and analytics |
| `DiverDiveService.kt` | Relationship CRUD and validation |
| `CombinedPersistenceService.kt` | Combined JSON and XML persistence |
| `UserInput.kt` | User input validation |
| `Serializer.kt` | Persistence interface |
| `JSONSerializer.kt` | JSON saving and loading |
| `XMLSerializer.kt` | XML importing and exporting |
| `DiverServiceTest.kt` | Automated diver service tests |
| `LoggedDiveServiceTest.kt` | Automated dive service tests |
| `DiverDiveServiceTest.kt` | Automated relationship service tests |
| `CombinedPersistenceServiceTest.kt` | Automated combined persistence tests |

---

## Development & Version History

This project follows an iterative development approach using GitHub Issues, feature branches, meaningful commits and Pull Requests.

### V1.0.0 — Diver Management

- Implemented CRUD operations for divers
- Added automatic unique diver IDs
- Introduced input validation
- Created the console menu and application logging

### V2.0.0 — Persistence, Search & Testing

- Added JSON and XML data persistence
- Improved diver update functionality
- Implemented searching and filtering
- Added diver statistics
- Created 49 automated JUnit tests

### V3.0.0 — Dive and Relationship Management

- Introduced the LoggedDive and DiverDive models
- Implemented CRUD operations for logged dives
- Implemented many-to-many relationships
- Added relationship CRUD and validation
- Added automatic removal of associated relationships
- Implemented dive archiving
- Added dive reporting and analytics
- Organised the console into submenus
- Implemented combined JSON and XML persistence
- Reduced the persistence submenu from 12 options to 4
- Improved persistence error handling
- Expanded automated testing from 49 to 128 JUnit tests

---

## Author

**Arijus**

Software Development student at **South East Technological University (SETU)**.

This project combines my interest in software development with my experience in scuba diving.

**GitHub:** [baltic-spearo](https://github.com/baltic-spearo)

---
