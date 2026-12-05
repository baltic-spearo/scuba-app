<div align="center">

# 🤿 Scuba Dive Log App

### A Kotlin Console Application for Scuba Diver and Dive Management

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-7F52FF?logo=kotlin&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.9.0-02303A?logo=gradle&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit%205-145%20Tests-25A162?logo=junit5&logoColor=white)
![Version](https://img.shields.io/badge/Version-V4.0.0-blue)
[![CI](https://github.com/baltic-spearo/scuba-app/actions/workflows/build-test-report.yml/badge.svg)](https://github.com/baltic-spearo/scuba-app/actions/workflows/build-test-report.yml)
[![Advanced Gradle Tools](https://github.com/baltic-spearo/scuba-app/actions/workflows/advanced-gradle.yml/badge.svg)](https://github.com/baltic-spearo/scuba-app/actions/workflows/advanced-gradle.yml)

Developed for the **Software Development Tools** module at  
**South East Technological University (SETU)**.

</div>

---

## About the Project

**Scuba Dive Log** is a Kotlin console application developed as part of the Software Development Tools module at South East Technological University (SETU).

The application allows users to manage scuba divers, logged dives and many-to-many relationships between divers and dives. It supports data persistence, searching and filtering, domain-specific reports, input validation and automated testing.

The project demonstrates iterative software development through version control, structured application design, build automation, continuous integration and documented releases.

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
- Archive logged dives without deleting their records
- Automatically generate unique dive IDs
- Record location, date, depth, duration, water temperature, visibility, dive type and notes

### Relationship Management

- Assign multiple divers to a dive and associate a diver with multiple dives
- Remove divers from dives
- Update existing relationships
- Display divers assigned to a specific dive
- Display dives assigned to a specific diver
- Prevent duplicate relationships and validate diver and dive IDs
- Automatically remove associated relationships when deleting divers or dives

### Search and Filtering

**Divers**

- Search by full or partial name, ignoring case
- Filter by certification, ignoring case
- Filter by minimum previous dive count

**Logged Dives**

- Search by full or partial location, ignoring case
- Filter by minimum depth, including the specified boundary
- Filter by dive type, ignoring case
- Filter by active or archived status

Dive location, depth and type searches include both active and archived dives. The status filter displays the selected category separately.

### Diver Statistics

- View the total number of registered divers
- Count divers by certification
- Count experienced divers with 100 or more previous dives

### Dive Analytics

- View the total number of logged dives
- Count active and archived dives
- Calculate average and maximum dive depth
- Calculate average dive duration and total underwater time
- Calculate average water temperature

### Data Persistence

- Save and load all data using JSON
- Export and import all data using XML
- Preserve diver and dive IDs and archived status when loading records
- Restore the ID counters after loading data
- Validate relationships and remove invalid or duplicate relationships when loading
- Handle missing and invalid files
- Preserve existing in-memory data when combined loading fails

### Input Validation and Console Navigation

- Validate diver names, dates, email addresses and certifications
- Prevent negative previous dive counts
- Validate dive dates, depths, durations, visibility and water temperatures
- Validate required text fields and handle invalid menu input
- Log application startup and exit

The main menu provides six organised submenus:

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
| **JDK 26** | Java runtime and compilation toolchain |
| **Gradle** | Build automation and dependency management |
| **JUnit 5** | Automated unit testing (145 tests) |
| **Jackson** | JSON and XML data persistence |
| **Kotlin Logging & SLF4J** | Application logging |
| **Dokka** | Generate HTML documentation from KDoc |
| **JaCoCo** | Automated code coverage reporting |
| **ktlint** | Kotlin code style checking and formatting |
| **Gradle Versions Plugin** | Dependency update reporting |
| **Gradle License Report** | Third-party dependency licence reporting |
| **GitHub Actions** | Continuous integration and report artifacts |
| **IntelliJ IDEA** | Development environment |
| **Git & GitHub** | Version control and project management |

---

## Getting Started

### Prerequisites

- JDK 26
- IntelliJ IDEA (recommended for development)
- Internet access for the initial Gradle dependency download

### Clone the Repository

```bash
git clone https://github.com/baltic-spearo/scuba-app.git
cd scuba-app
```

### Running in IntelliJ IDEA

1. Open the project in IntelliJ IDEA.
2. Select JDK 26 and allow Gradle to synchronise the dependencies.
3. Run `Main.kt` with the project root as the working directory.
4. Follow the instructions displayed in the console.

### Building and Running the Executable JAR

Run the following commands from the project root:

```bash
./gradlew clean build
java -jar build/libs/scuba-app-1.0.jar
```

The fat JAR includes the application dependencies. The Gradle artifact version remains `1.0`, while V4.0.0 identifies the project's fourth release.

On Windows, use `gradlew.bat` instead of `./gradlew`.

### Loading Demonstration Data

Sample records are included in the repository so the application can be explored without manually creating every record.

| File | Contents |
|---|---|
| `divers.json` | Diver records |
| `dives.json` | Logged dive records |
| `diverdives.json` | Diver-dive relationships |

To load them, run the application from the project root and select:

```text
6) Persistence
2) Load All Data
0) Back to Main Menu
```

You can then explore the diver records, logged dives, relationships, searches and reports.

The corresponding XML files can be loaded using the XML import option.

Saving or exporting data replaces the corresponding files, so use a separate copy if you want to preserve the original demonstration records.

---

## Application Preview

<div align="center">

| Main Menu | Relationship Management |
|---|---|
| <img src="images/scubalog.png" width="400" alt="Main application menu"> | <img src="images/relation.png" width="400" alt="Relationship management menu"> |

| Persistence | Reports and Analytics |
|---|---|
| <img src="images/persistance.png" width="400" alt="Persistence menu"> | <img src="images/report.png" width="400" alt="Reports menu"> |

| Search and Filter | Dive Analytics |
|---|---|
| <img src="images/filter.png" width="400" alt="Search and filter submenu"> | <img src="images/analytics.png" width="400" alt="Dive analytics output"> |

</div>

---

## Testing

The application includes **145 automated JUnit 5 tests**, organised into nested test classes for the relevant functionality.

### Automated Testing

| Test Class | Number of Tests |
|---|---:|
| `DiverServiceTest.kt` | 49 |
| `LoggedDiveServiceTest.kt` | 54 |
| `DiverDiveServiceTest.kt` | 26 |
| `CombinedPersistenceServiceTest.kt` | 16 |
| **Total** | **145** |

The tests cover:

- CRUD operations for divers, dives and relationships
- Finding records by ID, searching and filtering
- Case-insensitive and partial searches
- Minimum-depth boundary values
- Diver statistics and dive analytics
- Dive archiving and status filtering
- Invalid IDs and duplicate relationship prevention
- Removing associated relationships
- JSON and XML persistence
- Unique ID restoration after loading
- Preserving archived dive status
- Missing and invalid files
- Invalid and duplicate loaded relationships
- Preserving existing data when loading fails
- Empty collections and other edge cases

### Running the Tests

```bash
./gradlew test
```

The HTML test report is generated at:

`build/reports/tests/test/index.html`

<div align="center">
<img src="images/junit.png" alt="JUnit test results" width="800">
</div>

### Code Coverage

JaCoCo generates a coverage report after the tests run. It can also be generated explicitly:

```bash
./gradlew jacocoTestReport
```

The HTML report is available at:

`build/reports/jacoco/test/html/index.html`

The automated tests focus on independently testable service logic and persistence. The screenshot below shows coverage of the **service package**, rather than overall application coverage.

<div align="center">
<img src="images/jacoco.png" alt="JaCoCo service package coverage report" width="800">
</div>

### Manual Testing

Console navigation in `Main.kt` and interactive input validation in `UserInput.kt` have been tested manually.

Manual testing includes:

- Console menu navigation
- Invalid menu choices
- CRUD operations
- Invalid user input
- Relationship management
- Searching and filtering
- Reports and analytics
- JSON and XML persistence
- Application startup and exit

---

## Architecture and Project Structure

The application separates data models, business logic, persistence and console interaction into distinct components.

This keeps domain logic independent of console input and allows the service classes to be tested directly.

| File | Responsibility |
|---|---|
| `Main.kt` | Console menus and application flow |
| `model/Diver.kt` | Diver data model |
| `model/LoggedDive.kt` | Logged dive data model |
| `model/DiverDive.kt` | Many-to-many relationship model |
| `service/DiverService.kt` | Diver CRUD, searching, filtering and statistics |
| `service/LoggedDiveService.kt` | Dive CRUD, searching, filtering, archiving and analytics |
| `service/DiverDiveService.kt` | Relationship CRUD and validation |
| `service/CombinedPersistenceService.kt` | Combined JSON and XML persistence |
| `utils/UserInput.kt` | Reusable console input validation |
| `persistence/Serializer.kt` | Persistence interface |
| `persistence/JSONSerializer.kt` | JSON serialization and deserialization |
| `persistence/XMLSerializer.kt` | XML serialization and deserialization |
| `src/test/kotlin/service/` | Four automated JUnit test classes |

### Design and Developer Experience

- **Separation of responsibilities:** Models represent data, services implement business logic, serializers handle persistence, and the console handles user interaction.
- **DRY principles:** Reusable submenu navigation, display methods, input validation and persistence error handling reduce duplication.
- **Strategy pattern and dependency injection:** Services receive a `Serializer` implementation, allowing JSON and XML persistence without tightly coupling business logic to the file format.
- **Kotlin collection operations:** Lambdas, filtering, finding, counting and aggregation keep search and reporting logic concise.
- **Staged loading:** Combined persistence loads and validates records before replacing the current in-memory data.
- **Documentation:** KDoc comments document important classes, methods, parameters and return values.
- **Automated verification:** Gradle and GitHub Actions provide repeatable builds, testing, code style checks and documentation generation.

---

## Gradle Build Automation

The project includes the Gradle wrapper, so a separate Gradle installation is not required.

### Lab-Based Gradle Tasks

| Command | Purpose |
|---|---|
| `./gradlew clean build` | Clean, compile, test, check code style and package the application |
| `./gradlew test` | Execute JUnit tests |
| `./gradlew jacocoTestReport` | Generate code coverage reports |
| `./gradlew ktlintCheck` | Check Kotlin code style |
| `./gradlew ktlintFormat` | Automatically format supported Kotlin style violations |
| `./gradlew dokkaGenerateHtml` | Generate HTML API documentation from KDoc |
| `./gradlew jar` | Build the executable fat JAR |

The generated Dokka documentation is available at:

`build/dokka/html/index.html`

### Additional Gradle Tools (Beyond the Labs)

Three additional Gradle tools and tasks were implemented to extend the build automation beyond the laboratory requirements.

#### Gradle Versions Plugin

Identifies available dependency updates and generates a dependency update report without automatically modifying installed versions.

```bash
./gradlew dependencyUpdates
```

Report location:

`build/dependencyUpdates/report.txt`

#### Gradle License Report

Generates a report containing information about the licences of third-party dependencies used by the project.

```bash
./gradlew generateLicenseReport
```

Report location:

`build/reports/dependency-license/index.html`

Licence reporting improves visibility into third-party dependencies but is not a security vulnerability scan.

#### Custom Executable JAR Verification

A custom Gradle task verifies that the packaged application can start and terminate successfully.

```bash
./gradlew verifyExecutableJar
```

The task:

- Depends on the Gradle JAR task
- Uses Gradle's `JavaExec` task type
- Uses the packaged JAR as its classpath
- Automatically supplies `0` as console input
- Verifies successful application termination
- Fails if the application exits with a non-zero exit code

This provides an automated startup and exit smoke test of the packaged application.

### Running All Additional Gradle Tasks

```bash
./gradlew dependencyUpdates generateLicenseReport verifyExecutableJar
```

All three additional tasks are integrated into a separate GitHub Actions workflow.

---

## GitHub Actions

Two workflows automate build verification and reporting on pushes to `main`, pull requests targeting `main` and manual workflow dispatches.

### CI Workflow

[`build-test-report.yml`](.github/workflows/build-test-report.yml)

The main CI workflow consists of three jobs:

| Job | Responsibility |
|---|---|
| Build | Compile the application, run build checks excluding tests and archive the executable JAR |
| Test | Execute JUnit tests and archive test and JaCoCo coverage reports |
| Documentation | Generate and archive the Dokka documentation website |

<div align="center">
<img src="images/actions.png" alt="Successful CI workflow runs" width="800">
</div>

### Advanced Gradle Tools Workflow

[`advanced-gradle.yml`](.github/workflows/advanced-gradle.yml)

The additional workflow extends the laboratory CI configuration by automating:

- Dependency update reporting
- Third-party dependency licence reporting
- Executable JAR startup and exit verification
- Uploading additional reports as downloadable artifacts

<div align="center">
<img src="images/advancedgradle.png" alt="Successful Advanced Gradle Tools workflow runs" width="800">
</div>

### Workflow Artifacts

| Artifact | Description |
|---|---|
| Jar with Dependencies | Executable application containing its dependencies |
| Test report | HTML JUnit test results |
| Code Coverage report | JaCoCo HTML coverage report |
| KDoc Documentation Site | Generated Dokka documentation |
| Dependency Update Report | Available dependency updates |
| Dependency Licence Report | Third-party dependency licence information |

To access these artifacts:

1. Open the [GitHub Actions page](https://github.com/baltic-spearo/scuba-app/actions).
2. Select a successful workflow run.
3. Locate the Artifacts section.
4. Download the required artifact.

The live status badges at the top of this README display the current workflow status, while the screenshots document previous successful runs.

---

## Development & Version History

This project follows an iterative development approach using GitHub Issues, feature branches, meaningful commits and pull requests.

Each release represents a clearly defined development iteration.

### V1.0.0 — Diver Management

- Implemented CRUD operations for divers
- Added automatic unique diver IDs
- Introduced input validation
- Created the console menu and application logging

### V2.0.0 — Persistence, Search & Testing

- Added JSON and XML data persistence
- Improved diver update functionality
- Implemented diver searching and filtering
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

### V4.0.0 — Search, Testing & Build Automation

- Added dive location searching
- Added minimum depth, dive type and archived status filtering
- Extended the Search and Filter submenu
- Reused existing validation and display logic
- Expanded automated testing from 128 to 145 JUnit tests
- Added KDoc documentation and Dokka HTML documentation generation
- Integrated JaCoCo code coverage reporting
- Integrated ktlint code style checking and formatting
- Configured executable fat JAR generation
- Implemented GitHub Actions build, testing and documentation workflows
- Added Gradle Versions Plugin for dependency update reporting
- Added Gradle License Report for dependency licence reporting
- Implemented a custom automated executable JAR verification task
- Integrated additional Gradle tasks into a separate GitHub Actions workflow
- Included demonstration data
- Updated application screenshots and final documentation

### Development Links

- [GitHub Releases](https://github.com/baltic-spearo/scuba-app/releases)
- [GitHub Issues](https://github.com/baltic-spearo/scuba-app/issues?q=is%3Aissue)
- [Pull Requests](https://github.com/baltic-spearo/scuba-app/pulls?q=is%3Apr)
- [GitHub Actions](https://github.com/baltic-spearo/scuba-app/actions)

---

## Author

**Arijus**

Software Development student at **South East Technological University (SETU)**.

This project combines my interest in software development with my experience in scuba diving.

**GitHub:** [baltic-spearo](https://github.com/baltic-spearo)

---
