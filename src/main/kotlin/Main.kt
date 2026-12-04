import java.time.format.DateTimeFormatter
import io.github.oshai.kotlinlogging.KotlinLogging
import service.DiverService
import service.LoggedDiveService
import service.DiverDiveService
import model.Diver
import model.LoggedDive
import utils.readNextInt
import utils.readNextPositiveInt
import utils.readNextDate
import utils.readNextName
import utils.readNextEmail
import utils.readNextCertification
import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File
import utils.readNextRequiredText
import utils.readNextPositiveDouble
import utils.readNextWaterTemperature

private val logger = KotlinLogging.logger {}
val diverService = DiverService(JSONSerializer(File("divers.json")))
val xmlDiverService = DiverService(XMLSerializer(File("divers.xml")))
val loggedDiveService = LoggedDiveService(JSONSerializer(File("dives.json")))
val diverDiveService = DiverDiveService(diverService, loggedDiveService, JSONSerializer(File("diverdives.json")))
val xmlLoggedDiveService = LoggedDiveService(XMLSerializer(File("dives.xml")))
val xmlDiverDiveService = DiverDiveService(diverService, loggedDiveService, XMLSerializer(File("diverdives.xml")))
fun main(){
    logger.info { "Scuba Dive Log App Started" }
    runMenu()
}

fun mainMenu(): Int {
    println("""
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
    """.trimIndent())

    return readMenuOption(6)
}

fun runMenu (){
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

fun readMenuOption(maxOption: Int): Int {
    while (true) {
        val option = readNextInt("Enter menu choice: ")

        if (option in 0..maxOption) {
            return option
        }

        println("Invalid option. Choose 0-$maxOption.")
    }
}

fun diverMenu() {
    do {
        println("""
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
        """.trimIndent())

        val option = readMenuOption(5)

        when (option) {
            1 -> addDiver()
            2 -> displayDiver()
            3 -> updateDiver()
            4 -> deleteDiver()
            5 -> findDiverById()
        }
    } while (option != 0)
}

fun diveMenu() {
    do {
        println("""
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
        """.trimIndent())

        val option = readMenuOption(6)

        when (option) {
            1 -> addDive()
            2 -> displayDives()
            3 -> updateDive()
            4 -> deleteDive()
            5 -> findDiveById()
            6 -> archiveDive()
        }
    } while (option != 0)
}

fun relationshipMenu() {
    do {
        println("""
            ┌────────────────────────────────────┐
            │      RELATIONSHIP MANAGEMENT       │
            ├────────────────────────────────────┤
            │  1) Assign Diver to Dive           │
            │  2) Remove Diver from Dive         │
            │  3) Display Divers by Dive         │
            │  4) Display Dives by Diver         │
            ├────────────────────────────────────┤
            │  0) Back to Main Menu              │
            └────────────────────────────────────┘
        """.trimIndent())

        val option = readMenuOption(4)

        when (option) {
            1 -> assignDiverToDive()
            2 -> removeDiverFromDive()
            3 -> displayDiversByDive()
            4 -> displayDivesByDiver()
        }
    } while (option != 0)
}

fun searchMenu() {
    do {
        println("""
            ┌────────────────────────────────────┐
            │         SEARCH AND FILTER          │
            ├────────────────────────────────────┤
            │  1) Search Divers by Name          │
            │  2) Filter by Certification        │
            │  3) Filter by Previous Dives       │
            ├────────────────────────────────────┤
            │  0) Back to Main Menu              │
            └────────────────────────────────────┘
        """.trimIndent())

        val option = readMenuOption(3)

        when (option) {
            1 -> searchDiversByName()
            2 -> filterDiversByCertification()
            3 -> filterDiversByPreviousDives()
        }
    } while (option != 0)
}

fun reportsMenu() {
    do {
        println("""
            ┌────────────────────────────────────┐
            │       REPORTS AND ANALYTICS        │
            ├────────────────────────────────────┤
            │  1) Display Diver Statistics       │
            │  2) Display Dive Analytics         │
            ├────────────────────────────────────┤
            │  0) Back to Main Menu              │
            └────────────────────────────────────┘
        """.trimIndent())

        val option = readMenuOption(2)

        when (option) {
            1 -> displayDiverStatistics()
            2 -> displayDiveAnalytics()
        }
    } while (option != 0)
}

fun persistenceMenu() {
    do {
        println("""
            ┌────────────────────────────────────┐
            │            PERSISTENCE             │
            ├────────────────────────────────────┤
            │  1) Save Divers                    │
            │  2) Load Divers                    │
            │  3) Export Divers to XML           │
            │  4) Import Divers from XML         │
            │  5) Save Dives                     │
            │  6) Load Dives                     │
            │  7) Save Diver-Dive Relationships  │
            │  8) Load Diver-Dive Relationships  │
            │  9) Export Dives to XML            │
            │ 10) Import Dives from XML          │
            │ 11) Export Relationships to XML    │
            │ 12) Import Relationships from XML  │
            ├────────────────────────────────────┤
            │  0) Back to Main Menu              │
            └────────────────────────────────────┘
        """.trimIndent())

        val option = readMenuOption(12)

        when (option) {
            1 -> save()
            2 -> load()
            3 -> saveXML()
            4 -> loadXML()
            5 -> saveDives()
            6 -> loadDives()
            7 -> saveDiverDives()
            8 -> loadDiverDives()
            9 -> saveDivesXML()
            10 -> loadDivesXML()
            11 -> saveRelationshipsXML()
            12 -> loadRelationshipsXML()
        }
    } while (option != 0)
}

fun addDiver(){
    val diver = readDiverDetails(0)

    diverService.addDiver(diver)

    println("Diver added")
    println()
}

fun displayDiver(){
    displayResults(diverService.getDivers())
}

fun findDiverById(){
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

    println("""
        What would you like to update?
        1) Full Name
        2) Date of Birth
        3) Email
        4) Certification
        5) Previous Dives
        0) Cancel
    """.trimIndent())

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
    if (choice in 1..5) {
        if (diverService.updateDiver(id, updated)) {
            println("Diver updated successfully!")
        }
    }
}

fun printDiver(diver: Diver) {
    println("──────────────────────────────────")
    println("ID: ${diver.diverId}")
    println("Name: ${diver.fullName}")
    println("Date of Birth: ${diver.dob.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")
    println("Email: ${diver.email}")
    println("Certification: ${diver.certification}")
    println("Previous Dives: ${diver.previousDives}")
}

fun displayResults(divers: List<Diver>) {
    if (divers.isEmpty()) {
        println("No matching divers found.")
    } else {
        println("\n============ RESULTS ============")
        for (diver in divers) {
            printDiver(diver)
        }
        println("────────────────────────────────\n")
    }
}

fun readDiverDetails(id: Int): Diver {
    val fullName = readNextName("Name: ")
    val dob = readNextDate("Date Of Birth (DD/MM/YYYY): ")
    val email = readNextEmail("Email: ")
    val certification = readNextCertification("Certification: ")
    val previousDives = readNextPositiveInt("Previous Dives: ")

    return Diver(id, fullName, dob, email, certification, previousDives)
}

fun runPersistence(action: () -> Unit) {
    try {
        action()
        println("Operation completed successfully.")
    } catch (e: Exception) {
        System.err.println("Error during persistence operation: $e")
    }
}

fun save() {
    runPersistence {
        diverService.store()
    }
}

fun load() {
    runPersistence {
        diverService.load()
    }
}

fun saveXML() {
    runPersistence {
        xmlDiverService.replaceDivers(diverService.getDivers())
        xmlDiverService.store()
    }
}

fun loadXML() {
    runPersistence {
        xmlDiverService.load()
        diverService.replaceDivers(xmlDiverService.getDivers())
    }
}

fun searchDiversByName() {
    print("Enter Diver Name to Search: ")
    val name = readln().trim()

    val divers = diverService.searchDiversByName(name)

    displayResults(divers)
}

fun filterDiversByCertification() {
    print("Enter Certification to Filter: ")
    val certification = readln().trim()

    val divers = diverService.filterDiversByCertification(certification)

    displayResults(divers)
}

fun filterDiversByPreviousDives() {
    val minDives = readNextPositiveInt("Enter Minimum Previous Dives: ")

    val divers = diverService.filterDiversByPreviousDives(minDives)

    displayResults(divers)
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

fun readDiveDetails(id: Int): LoggedDive {
    val location = readNextRequiredText("Dive Location: ")
    val diveDate = readNextDate("Dive Date (DD/MM/YYYY): ")
    val maxDepth = readNextPositiveDouble("Maximum Depth (metres): ")
    val duration = readNextPositiveInt("Duration (minutes): " ,1)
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
        notes
    )
}

fun displayDives() {
    val dives = loggedDiveService.getDives()

    if (dives.isEmpty()) {
        println("No dives found.")
    } else {
        println("\n============ ALL DIVES ============")

        for (dive in dives) {
            printDive(dive)
        }

        println("────────────────────────────────\n")
    }
}

fun printDive(dive: LoggedDive) {
    println("──────────────────────────────────")
    println("ID: ${dive.diveId}")
    println("Location: ${dive.location}")
    println("Date: ${dive.diveDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")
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

    println("""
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
    """.trimIndent())

    val choice = readNextInt("Enter choice: ")

    when (choice) {
        1 -> updated.location = readNextRequiredText("New Location: ")
        2 -> updated.diveDate = readNextDate("New Dive Date (DD/MM/YYYY): ")
        3 -> updated.maxDepth = readNextPositiveDouble("New Maximum Depth (metres): ")
        4 -> updated.duration = readNextPositiveInt("New Duration (minutes): ", 1)
        5 -> updated.waterTemperature = readNextWaterTemperature("New Water Temperature (°C): ")
        6 -> updated.visibility = readNextPositiveInt("New Visibility (metres): ")
        7 -> updated.diveType = readNextRequiredText("New Dive Type: ")
        8 -> {
            print("New Notes (optional): ")
            updated.notes = readln().trim()
        }
        0 -> println("Update cancelled.")
        else -> println("Invalid option.")
    }

    if (choice in 1..8) {
        if (loggedDiveService.updateDive(id, updated)) {
            println("Dive updated successfully!")
        }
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

        for ((diverId) in relationships) {
            val diver = diverService.findDiverById(diverId)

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

        for ((_, diveId) in relationships) {
            val dive = loggedDiveService.findDiveById(diveId)

            if (dive != null) {
                printDive(dive)
            }
        }
    }
}

fun saveDives() {
    runPersistence {
        loggedDiveService.store()
    }
}

fun loadDives() {
    runPersistence {
        loggedDiveService.load()
    }
}

fun saveDiverDives() {
    runPersistence {
        diverDiveService.store()
    }
}

fun loadDiverDives() {
    runPersistence {
        diverDiveService.load()
    }
}

fun saveDivesXML() {
    runPersistence {
        xmlLoggedDiveService.replaceDives(loggedDiveService.getDives())
        xmlLoggedDiveService.store()
    }
}

fun loadDivesXML() {
    runPersistence {
        xmlLoggedDiveService.load()
        loggedDiveService.replaceDives(xmlLoggedDiveService.getDives())
    }
}

fun saveRelationshipsXML() {
    runPersistence {
        xmlDiverDiveService.replaceRelationships(
            diverDiveService.getRelationships()
        )
        xmlDiverDiveService.store()
    }
}

fun loadRelationshipsXML() {
    runPersistence {
        xmlDiverDiveService.load()
        diverDiveService.replaceRelationships(
            xmlDiverDiveService.getRelationships()
        )
    }
}