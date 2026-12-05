import io.github.oshai.kotlinlogging.KotlinLogging
import model.Diver
import model.LoggedDive
import persistence.JSONSerializer
import persistence.XMLSerializer
import service.CombinedPersistenceService
import service.DiverDiveService
import service.DiverService
import service.LoggedDiveService
import utils.readNextCertification
import utils.readNextDate
import utils.readNextEmail
import utils.readNextInt
import utils.readNextName
import utils.readNextPositiveDouble
import utils.readNextPositiveInt
import utils.readNextRequiredText
import utils.readNextWaterTemperature
import java.io.File
import java.time.format.DateTimeFormatter

private val logger = KotlinLogging.logger {}
private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
val diverService = DiverService(JSONSerializer(File("divers.json")))
val loggedDiveService = LoggedDiveService(JSONSerializer(File("dives.json")))
val diverDiveService = DiverDiveService(diverService, loggedDiveService, JSONSerializer(File("diverdives.json")))
val jsonPersistence =
    CombinedPersistenceService(
        diverService,
        loggedDiveService,
        diverDiveService,
        JSONSerializer(File("divers.json")),
        JSONSerializer(File("dives.json")),
        JSONSerializer(File("diverdives.json")),
    )
val xmlPersistence =
    CombinedPersistenceService(
        diverService,
        loggedDiveService,
        diverDiveService,
        XMLSerializer(File("divers.xml")),
        XMLSerializer(File("dives.xml")),
        XMLSerializer(File("diverdives.xml")),
    )

/**
 * Entry point of the Scuba Dive Log application.
 * Starts the application and displays the main menu.
 */
fun main() {
    logger.info { "Scuba Dive Log App Started" }
    runMenu()
}

/**
 * Displays the main application menu.
 *
 * @return The selected menu option.
 */
fun mainMenu(): Int {
    println(
        """
        ┌────────────────────────────────────┐
        │           SCUBA DIVE LOG           │
        ├────────────────────────────────────┤
        │  1) Diver Management               │
        │  2) Dive Management                │
        │  3) Relationship Management        │
        │  4) Search and Filter              │
        │  5) Reports and Analytics          │
        │  6) Persistence                    │
        ├────────────────────────────────────┤
        │  0) Exit                           │
        └────────────────────────────────────┘
        """.trimIndent(),
    )

    return readMenuOption(6)
}

/**
 * Handles main menu navigation until the user exits the application.
 */
fun runMenu() {
    var input: Int

    do {
        input = mainMenu()

        when (input) {
            1 -> diverMenu()
            2 -> diveMenu()
            3 -> relationshipMenu()
            4 -> searchMenu()
            5 -> reportsMenu()
            6 -> persistenceMenu()
            0 -> logger.info { "Scuba Dive Log App Exiting" }
        }
    } while (input != 0)
}

/**
 * Reads and validates a menu option within the permitted range.
 *
 * @param maxOption The highest accepted menu option.
 * @return A valid menu option between zero and maxOption.
 */
fun readMenuOption(maxOption: Int): Int {
    while (true) {
        val option = readNextInt("Enter menu choice: ")

        if (option in 0..maxOption) {
            return option
        }

        println("Invalid option. Choose 0-$maxOption.")
    }
}

/**
 * Displays a reusable submenu and executes the selected action
 * until the user chooses to return to the main menu.
 *
 * @param menu The submenu text to display.
 * @param maxOption The highest accepted menu option.
 * @param action The function executed for the selected option.
 */
private fun runSubMenu(
    menu: String,
    maxOption: Int,
    action: (Int) -> Unit,
) {
    do {
        println(menu)
        val option = readMenuOption(maxOption)

        if (option != 0) {
            action(option)
        }
    } while (option != 0)
}

fun diverMenu() {
    runSubMenu(
        """
        ┌────────────────────────────────────┐
        │          DIVER MANAGEMENT          │
        ├────────────────────────────────────┤
        │  1) Add Diver                      │
        │  2) Display All Divers             │
        │  3) Update Diver                   │
        │  4) Delete Diver                   │
        │  5) Find Diver by ID               │
        ├────────────────────────────────────┤
        │  0) Back to Main Menu              │
        └────────────────────────────────────┘
        """.trimIndent(),
        5,
    ) { option ->
        when (option) {
            1 -> addDiver()
            2 -> displayDiver()
            3 -> updateDiver()
            4 -> deleteDiver()
            5 -> findDiverById()
        }
    }
}

fun diveMenu() {
    runSubMenu(
        """
        ┌────────────────────────────────────┐
        │          DIVE MANAGEMENT           │
        ├────────────────────────────────────┤
        │  1) Add Dive                       │
        │  2) Display All Dives              │
        │  3) Update Dive                    │
        │  4) Delete Dive                    │
        │  5) Find Dive by ID                │
        │  6) Archive Dive                   │
        ├────────────────────────────────────┤
        │  0) Back to Main Menu              │
        └────────────────────────────────────┘
        """.trimIndent(),
        6,
    ) { option ->
        when (option) {
            1 -> addDive()
            2 -> displayDives()
            3 -> updateDive()
            4 -> deleteDive()
            5 -> findDiveById()
            6 -> archiveDive()
        }
    }
}

fun relationshipMenu() {
    runSubMenu(
        """
        ┌────────────────────────────────────┐
        │      RELATIONSHIP MANAGEMENT       │
        ├────────────────────────────────────┤
        │  1) Assign Diver to Dive           │
        │  2) Remove Diver from Dive         │
        │  3) Display Divers by Dive         │
        │  4) Display Dives by Diver         │
        │  5) Update Relationship            │
        ├────────────────────────────────────┤
        │  0) Back to Main Menu              │
        └────────────────────────────────────┘
        """.trimIndent(),
        5,
    ) { option ->
        when (option) {
            1 -> assignDiverToDive()
            2 -> removeDiverFromDive()
            3 -> displayDiversByDive()
            4 -> displayDivesByDiver()
            5 -> updateRelationship()
        }
    }
}

fun searchMenu() {
    runSubMenu(
        """
        ┌────────────────────────────────────┐
        │         SEARCH AND FILTER          │
        ├────────────────────────────────────┤
        │  1) Search Divers by Name          │
        │  2) Filter by Certification        │
        │  3) Filter by Previous Dives       │
        │  4) Search Dives by Location       │
        │  5) Filter Dives by Depth          │
        │  6) Filter Dives by Type           │
        │  7) Filter Dives by Status         │
        ├────────────────────────────────────┤
        │  0) Back to Main Menu              │
        └────────────────────────────────────┘
        """.trimIndent(),
        7,
    ) { option ->
        when (option) {
            1 -> searchDiversByName()
            2 -> filterDiversByCertification()
            3 -> filterDiversByPreviousDives()
            4 -> searchDivesByLocation()
            5 -> filterDivesByDepth()
            6 -> filterDivesByType()
            7 -> filterDivesByStatus()
        }
    }
}

fun reportsMenu() {
    runSubMenu(
        """
        ┌────────────────────────────────────┐
        │       REPORTS AND ANALYTICS        │
        ├────────────────────────────────────┤
        │  1) Display Diver Statistics       │
        │  2) Display Dive Analytics         │
        ├────────────────────────────────────┤
        │  0) Back to Main Menu              │
        └────────────────────────────────────┘
        """.trimIndent(),
        2,
    ) { option ->
        when (option) {
            1 -> displayDiverStatistics()
            2 -> displayDiveAnalytics()
        }
    }
}

fun persistenceMenu() {
    runSubMenu(
        """
        ┌────────────────────────────────────┐
        │            PERSISTENCE             │
        ├────────────────────────────────────┤
        │  1) Save All Data                  │
        │  2) Load All Data                  │
        │  3) Export All Data to XML         │
        │  4) Import All Data from XML       │
        ├────────────────────────────────────┤
        │  0) Back to Main Menu              │
        └────────────────────────────────────┘
        """.trimIndent(),
        4,
    ) { option ->
        when (option) {
            1 -> runPersistence { jsonPersistence.saveAll() }
            2 -> runPersistence { jsonPersistence.loadAll() }
            3 -> runPersistence { xmlPersistence.saveAll() }
            4 -> runPersistence { xmlPersistence.loadAll() }
        }
    }
}

fun addDiver() {
    val diver = readDiverDetails(0)

    diverService.addDiver(diver)

    println("Diver added")
    println()
}

fun displayDiver() = displayResults(diverService.getDivers())

fun findDiverById() {
    val id = readNextInt("Enter Diver ID: ")
    val diver = diverService.findDiverById(id)

    if (diver != null) {
        printDiver(diver)
    } else {
        println("Diver not found.")
    }
    println()
}

fun deleteDiver() {
    val id = readNextInt("Enter Diver ID to Delete: ")

    if (diverService.deleteDiver(id)) {
        diverDiveService.removeRelationshipsByDiver(id)
        println("Deleted")
    } else {
        println(" ID Not found")
    }
}

fun updateDiver() {
    val id = readNextInt("Enter Diver ID to Update: ")
    val diver = diverService.findDiverById(id)

    if (diver == null) {
        println("Diver not found.")
        return
    }
    val updated = diver.copy()

    println(
        """
        What would you like to update?
        1) Full Name
        2) Date of Birth
        3) Email
        4) Certification
        5) Previous Dives
        0) Cancel
        """.trimIndent(),
    )

    val choice = readNextInt("Enter choice: ")
    when (choice) {
        1 -> updated.fullName = readNextName("New Name: ")
        2 -> updated.dob = readNextDate("New Date of Birth (DD/MM/YYYY): ")
        3 -> updated.email = readNextEmail("New Email: ")
        4 -> updated.certification = readNextCertification("New Certification: ")
        5 -> updated.previousDives = readNextPositiveInt("New Previous Dives: ")
        0 -> println("Update cancelled.")
        else -> println("Invalid option.")
    }
    if (choice in 1..5 && diverService.updateDiver(id, updated)) {
        println("Diver updated successfully!")
    }
}

fun printDiver(diver: Diver) {
    println("──────────────────────────────────")
    println("ID: ${diver.diverId}")
    println("Name: ${diver.fullName}")
    println("Date of Birth: ${diver.dob.format(dateFormatter)}")
    println("Email: ${diver.email}")
    println("Certification: ${diver.certification}")
    println("Previous Dives: ${diver.previousDives}")
}

fun displayResults(divers: List<Diver>) {
    if (divers.isEmpty()) {
        println("No matching divers found.")
    } else {
        println("\n============ RESULTS ============")
        divers.forEach {
            printDiver(it)
        }
        println("────────────────────────────────\n")
    }
}

/**
 * Reads and validates diver details from the console.
 *
 * @param id The initial identifier of the diver.
 * @return A [Diver] containing the entered details.
 */
fun readDiverDetails(id: Int): Diver {
    val fullName = readNextName("Name: ")
    val dob = readNextDate("Date Of Birth (DD/MM/YYYY): ")
    val email = readNextEmail("Email: ")
    val certification = readNextCertification("Certification: ")
    val previousDives = readNextPositiveInt("Previous Dives: ")

    return Diver(id, fullName, dob, email, certification, previousDives)
}

/**
 * Executes a persistence operation and handles any exceptions.
 *
 * @param action The persistence operation to execute.
 */
fun runPersistence(action: () -> Unit) {
    try {
        action()
        println("Operation completed successfully.")
    } catch (e: Exception) {
        System.err.println("Error during persistence operation: $e")
    }
}

fun searchDiversByName() {
    print("Enter Diver Name to Search: ")
    val name = readln().trim()

    displayResults(diverService.searchDiversByName(name))
}

fun filterDiversByCertification() {
    print("Enter Certification to Filter: ")
    val certification = readln().trim()

    displayResults(diverService.filterDiversByCertification(certification))
}

fun filterDiversByPreviousDives() {
    val minDives = readNextPositiveInt("Enter Minimum Previous Dives: ")

    displayResults(diverService.filterDiversByPreviousDives(minDives))
}

fun searchDivesByLocation() {
    val location = readNextRequiredText("Enter Dive Location: ")

    displayDiveResults(loggedDiveService.searchDivesByLocation(location))
}

fun filterDivesByDepth() {
    val depth = readNextPositiveDouble("Enter Minimum Depth (metres): ")

    displayDiveResults(loggedDiveService.filterDivesByDepth(depth))
}

fun filterDivesByType() {
    val diveType = readNextRequiredText("Enter Dive Type: ")

    displayDiveResults(loggedDiveService.filterDivesByType(diveType))
}

fun filterDivesByStatus() {
    println("1) Active Dives")
    println("2) Archived Dives")
    println("0) Back")

    when (readMenuOption(2)) {
        1 -> displayDiveResults(loggedDiveService.filterDivesByStatus(false))
        2 -> displayDiveResults(loggedDiveService.filterDivesByStatus(true))
    }
}

fun displayDiverStatistics() {
    println("\n============ DIVER STATISTICS ============")

    println("Total Divers: ${diverService.numberOfDivers()}")

    val certification = readNextCertification("Enter Certification: ")
    println("Divers with $certification: ${diverService.numberOfDiversByCertification(certification)}")

    println("Experienced Divers (100+ dives): ${diverService.numberOfExperiencedDivers()}")

    println("==========================================\n")
}

fun addDive() {
    val dive = readDiveDetails(0)

    loggedDiveService.addDive(dive)

    println("Dive added")
    println()
}

/**
 * Reads and validates logged dive details from the console.
 *
 * @param id The initial identifier of the dive.
 * @return A [LoggedDive] containing the entered details.
 */
fun readDiveDetails(id: Int): LoggedDive {
    val location = readNextRequiredText("Dive Location: ")
    val diveDate = readNextDate("Dive Date (DD/MM/YYYY): ")
    val maxDepth = readNextPositiveDouble("Maximum Depth (metres): ")
    val duration = readNextPositiveInt("Duration (minutes): ", 1)
    val waterTemperature = readNextWaterTemperature("Water Temperature (°C): ")
    val visibility = readNextPositiveInt("Visibility (metres): ")
    val diveType = readNextRequiredText("Dive Type: ")

    print("Notes (optional): ")
    val notes = readln().trim()

    return LoggedDive(
        id,
        location,
        diveDate,
        maxDepth,
        duration,
        waterTemperature,
        visibility,
        diveType,
        notes,
    )
}

fun displayDives() {
    displayDiveResults(loggedDiveService.getDives(), "ALL DIVES")
}

fun displayDiveResults(
    dives: List<LoggedDive>,
    title: String = "RESULTS",
) {
    if (dives.isEmpty()) {
        println("No dives found.")
    } else {
        println("\n============ $title ============")

        dives.forEach {
            printDive(it)
        }

        println("────────────────────────────────\n")
    }
}

fun printDive(dive: LoggedDive) {
    println("──────────────────────────────────")
    println("ID: ${dive.diveId}")
    println("Location: ${dive.location}")
    println("Date: ${dive.diveDate.format(dateFormatter)}")
    println("Maximum Depth: ${dive.maxDepth} m")
    println("Duration: ${dive.duration} minutes")
    println("Water Temperature: ${dive.waterTemperature} °C")
    println("Visibility: ${dive.visibility} m")
    println("Dive Type: ${dive.diveType}")
    println("Notes: ${dive.notes}")
    println("Archived: ${dive.isArchived}")
}

fun findDiveById() {
    val id = readNextInt("Enter Dive ID: ")
    val dive = loggedDiveService.findDiveById(id)

    if (dive != null) {
        printDive(dive)
    } else {
        println("Dive not found.")
    }
    println()
}

fun deleteDive() {
    val id = readNextInt("Enter Dive ID to Delete: ")

    if (loggedDiveService.deleteDive(id)) {
        diverDiveService.removeRelationshipsByDive(id)
        println("Dive deleted successfully.")
    } else {
        println("Dive not found.")
    }
    println()
}

fun archiveDive() {
    val id = readNextInt("Enter Dive ID to Archive: ")

    if (loggedDiveService.archiveDive(id)) {
        println("Dive archived successfully.")
    } else {
        println("Dive not found or already archived.")
    }

    println()
}

fun displayDiveAnalytics() {
    println("\n============ DIVE ANALYTICS ============")

    println("Total Dives: ${loggedDiveService.numberOfDives()}")
    println("Active Dives: ${loggedDiveService.numberOfActiveDives()}")
    println("Archived Dives: ${loggedDiveService.numberOfArchivedDives()}")

    println("Average Depth: ${loggedDiveService.averageDiveDepth()} m")
    println("Maximum Depth: ${loggedDiveService.maximumDiveDepth()} m")
    println("Average Duration: ${loggedDiveService.averageDiveDuration()} minutes")
    println("Total Underwater Time: ${loggedDiveService.totalUnderwaterTime()} minutes")
    println("Average Water Temperature: ${loggedDiveService.averageWaterTemperature()} °C")

    println("========================================\n")
}

fun updateDive() {
    val id = readNextInt("Enter Dive ID to Update: ")
    val dive = loggedDiveService.findDiveById(id)

    if (dive == null) {
        println("Dive not found.")
        return
    }

    val updated = dive.copy()

    println(
        """
        What would you like to update?
        1) Location
        2) Dive Date
        3) Maximum Depth
        4) Duration
        5) Water Temperature
        6) Visibility
        7) Dive Type
        8) Notes
        0) Cancel
        """.trimIndent(),
    )

    val choice = readNextInt("Enter choice: ")

    when (choice) {
        1 -> {
            updated.location = readNextRequiredText("New Location: ")
        }

        2 -> {
            updated.diveDate = readNextDate("New Dive Date (DD/MM/YYYY): ")
        }

        3 -> {
            updated.maxDepth = readNextPositiveDouble("New Maximum Depth (metres): ")
        }

        4 -> {
            updated.duration = readNextPositiveInt("New Duration (minutes): ", 1)
        }

        5 -> {
            updated.waterTemperature = readNextWaterTemperature("New Water Temperature (°C): ")
        }

        6 -> {
            updated.visibility = readNextPositiveInt("New Visibility (metres): ")
        }

        7 -> {
            updated.diveType = readNextRequiredText("New Dive Type: ")
        }

        8 -> {
            print("New Notes (optional): ")
            updated.notes = readln().trim()
        }

        0 -> {
            println("Update cancelled.")
        }

        else -> {
            println("Invalid option.")
        }
    }
    if (choice in 1..8 && loggedDiveService.updateDive(id, updated)) {
        println("Dive updated successfully!")
    }
}

fun assignDiverToDive() {
    val diverId = readNextInt("Enter Diver ID: ")
    val diveId = readNextInt("Enter Dive ID: ")

    if (diverService.findDiverById(diverId) == null) {
        println("Diver not found.")
        return
    }

    if (loggedDiveService.findDiveById(diveId) == null) {
        println("Dive not found.")
        return
    }

    if (diverDiveService.addDiverToDive(diverId, diveId)) {
        println("Diver assigned to dive successfully.")
    } else {
        println("Diver is already assigned to this dive.")
    }
}

fun removeDiverFromDive() {
    val diverId = readNextInt("Enter Diver ID: ")
    val diveId = readNextInt("Enter Dive ID: ")

    if (diverDiveService.removeDiverFromDive(diverId, diveId)) {
        println("Diver removed from dive successfully.")
    } else {
        println("Diver is not assigned to this dive.")
    }
}

fun updateRelationship() {
    val diverId = readNextInt("Enter Current Diver ID: ")
    val diveId = readNextInt("Enter Current Dive ID: ")

    val newDiverId = readNextInt("Enter New Diver ID: ")
    val newDiveId = readNextInt("Enter New Dive ID: ")

    if (diverDiveService.updateRelationship(diverId, diveId, newDiverId, newDiveId)) {
        println("Relationship updated successfully.")
    } else {
        println("Relationship not found, invalid IDs or duplicate relationship.")
    }
}

fun displayDiversByDive() {
    val diveId = readNextInt("Enter Dive ID: ")

    if (loggedDiveService.findDiveById(diveId) == null) {
        println("Dive not found.")
        return
    }

    val relationships = diverDiveService.getDiversByDive(diveId)

    if (relationships.isEmpty()) {
        println("No divers assigned to this dive.")
    } else {
        println("\n============ DIVERS BY DIVE ============")

        relationships.forEach {
            val diver = diverService.findDiverById(it.diverId)

            if (diver != null) {
                printDiver(diver)
            }
        }
    }
}

fun displayDivesByDiver() {
    val diverId = readNextInt("Enter Diver ID: ")

    if (diverService.findDiverById(diverId) == null) {
        println("Diver not found.")
        return
    }

    val relationships = diverDiveService.getDivesByDiver(diverId)

    if (relationships.isEmpty()) {
        println("No dives assigned to this diver.")
    } else {
        println("\n============ DIVES BY DIVER ============")

        relationships.forEach {
            val dive = loggedDiveService.findDiveById(it.diveId)

            if (dive != null) {
                printDive(dive)
            }
        }
    }
}
