package service

import model.LoggedDive
import persistence.Serializer

/**
 * This class manages logged dives and provides functionality for adding,
 * updating, deleting, archiving and analysing dives.
 * It uses a [Serializer] to load and store dives persistently.
 *
 * @property serializer A serializer instance for reading and writing dives.
 * @constructor Initializes the LoggedDiveService with the specified [serializerType].
 */
class LoggedDiveService(
    serializerType: Serializer,
) {
    private val serializer: Serializer = serializerType
    private var diveList = ArrayList<LoggedDive>()
    private var lastId = 0

    private fun getId(): Int = ++lastId

    /**
     * Adds a new dive, assigns a unique ID and sets it as active.
     *
     * @param dive The [LoggedDive] to be added.
     * @return true if the dive was added, false otherwise.
     */
    fun addDive(dive: LoggedDive): Boolean {
        dive.diveId = getId()
        dive.isArchived = false
        return diveList.add(dive)
    }

    /**
     * Returns all logged dives.
     *
     * @return A list of all logged dives.
     */
    fun getDives(): List<LoggedDive> = diveList

    /**
     * Finds a dive using its unique ID.
     *
     * @param id The ID of the dive to find.
     * @return The matching [LoggedDive], or null if not found.
     */
    fun findDiveById(id: Int) = diveList.find { it.diveId == id }

    /**
     * Searches dives by location, ignoring case.
     *
     * @param location The full or partial location to search for.
     * @return A list of matching dives.
     */
    fun searchDivesByLocation(location: String) = diveList.filter { it.location.contains(location, ignoreCase = true) }

    /**
     * Filters dives by minimum depth.
     *
     * @param depth The minimum depth in metres.
     * @return Dives at or above the specified depth.
     */
    fun filterDivesByDepth(depth: Double) = diveList.filter { it.maxDepth >= depth }

    /**
     * Filters dives by dive type, ignoring case.
     *
     * @param diveType The type of dive to find.
     * @return A list of dives matching the specified type.
     */
    fun filterDivesByType(diveType: String) = diveList.filter { it.diveType.equals(diveType, ignoreCase = true) }

    /**
     * Filters dives by archived status.
     *
     * @param isArchived Whether to return archived or active dives.
     * @return A list of dives matching the specified status.
     */
    fun filterDivesByStatus(isArchived: Boolean) = diveList.filter { it.isArchived == isArchived }

    /**
     * Deletes a dive using its unique ID.
     *
     * @param id The ID of the dive to delete.
     * @return true if the dive was deleted, false otherwise.
     */
    fun deleteDive(id: Int) = diveList.removeIf { it.diveId == id }

    /**
     * Updates an existing dive while preserving its ID and archived status.
     *
     * @param id The ID of the dive to update.
     * @param updatedDive The dive containing the updated details.
     * @return true if the dive was updated, false otherwise.
     */
    fun updateDive(
        id: Int,
        updatedDive: LoggedDive,
    ): Boolean {
        val foundDive = findDiveById(id)

        if (foundDive != null) {
            foundDive.location = updatedDive.location
            foundDive.diveDate = updatedDive.diveDate
            foundDive.maxDepth = updatedDive.maxDepth
            foundDive.duration = updatedDive.duration
            foundDive.waterTemperature = updatedDive.waterTemperature
            foundDive.visibility = updatedDive.visibility
            foundDive.diveType = updatedDive.diveType
            foundDive.notes = updatedDive.notes
            return true
        }

        return false
    }

    private fun updateLastId() {
        lastId = diveList.maxOfOrNull { it.diveId } ?: 0
    }

    /**
     * Saves the current list of dives to persistent storage.
     */
    fun store() {
        serializer.write(diveList)
    }

    /**
     * Loads dives from persistent storage and restores the ID counter.
     */
    fun load() {
        val array = serializer.read(Array<LoggedDive>::class.java)
        replaceDives(array.toList())
    }

    /**
     * Replaces the current list with copies of the supplied dives
     * and updates the ID counter.
     *
     * @param dives The list of dives to replace the current records.
     */
    fun replaceDives(dives: List<LoggedDive>) {
        diveList = ArrayList(dives.map { it.copy() })
        updateLastId()
    }

    /**
     * Counts all logged dives.
     *
     * @return The total number of dives.
     */
    fun numberOfDives() = diveList.size

    /**
     * Counts all active dives.
     *
     * @return The number of dives that are not archived.
     */
    fun numberOfActiveDives() = diveList.count { !it.isArchived }

    /**
     * Counts all archived dives.
     *
     * @return The number of archived dives.
     */
    fun numberOfArchivedDives() = diveList.count { it.isArchived }

    /**
     * Archives an existing active dive.
     *
     * @param id The ID of the dive to archive.
     * @return true if archived, false if not found or already archived.
     */
    fun archiveDive(id: Int): Boolean {
        val dive = findDiveById(id)

        if (dive != null && !dive.isArchived) {
            dive.isArchived = true
            return true
        }

        return false
    }

    private fun averageDiveValue(selector: (LoggedDive) -> Double) =
        if (diveList.isEmpty()) {
            0.0
        } else {
            diveList.map(selector).average()
        }

    /**
     * Calculates the average depth across all logged dives.
     *
     * @return The average depth in metres, or 0.0 if no dives exist.
     */
    fun averageDiveDepth() = averageDiveValue { it.maxDepth }

    /**
     * Finds the maximum recorded dive depth.
     *
     * @return The maximum depth in metres, or 0.0 if no dives exist.
     */
    fun maximumDiveDepth() = diveList.maxOfOrNull { it.maxDepth } ?: 0.0

    /**
     * Calculates the average duration across all logged dives.
     *
     * @return The average duration in minutes, or 0.0 if no dives exist.
     */
    fun averageDiveDuration() = averageDiveValue { it.duration.toDouble() }

    /**
     * Calculates the combined duration of all logged dives.
     *
     * @return The total underwater time in minutes.
     */
    fun totalUnderwaterTime() = diveList.sumOf { it.duration }

    /**
     * Calculates the average water temperature across all logged dives.
     *
     * @return The average temperature in Celsius, or 0.0 if no dives exist.
     */
    fun averageWaterTemperature() = averageDiveValue { it.waterTemperature }
}
