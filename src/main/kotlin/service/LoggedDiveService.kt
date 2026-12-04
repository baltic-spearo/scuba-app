package service

import model.LoggedDive
import persistence.Serializer

class LoggedDiveService (serializerType: Serializer) {
    private val serializer: Serializer = serializerType
    private var diveList = ArrayList<LoggedDive>()
    private var lastId = 0

    private fun getId(): Int = ++lastId

    fun addDive(dive: LoggedDive): Boolean {
        dive.diveId = getId()
        dive.isArchived = false
        return diveList.add(dive)
    }

    fun getDives(): List<LoggedDive> =  diveList

    fun findDiveById(id: Int)=
        diveList.find { it.diveId == id }

    fun deleteDive(id: Int) =
        diveList.removeIf { it.diveId == id }

    fun updateDive(id: Int, updatedDive: LoggedDive): Boolean {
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

    fun store() {
        serializer.write(diveList)
    }

    fun load() {
        val array = serializer.read(Array<LoggedDive>::class.java)
        replaceDives(array.toList())
    }

    fun replaceDives(dives: List<LoggedDive>) {
        diveList = ArrayList(dives.map { it.copy() })
        updateLastId()
    }

    fun numberOfDives() =  diveList.size

    fun numberOfActiveDives() =
        diveList.count { !it.isArchived }

    fun numberOfArchivedDives() =
        diveList.count { it.isArchived }

    fun archiveDive(id: Int): Boolean {
        val dive = findDiveById(id)

        if (dive != null && !dive.isArchived) {
            dive.isArchived = true
            return true
        }

        return false
    }

    private fun averageDiveValue(selector: (LoggedDive) -> Double) =
        if (diveList.isEmpty()) 0.0
        else diveList.map(selector).average()

    fun averageDiveDepth() =
        averageDiveValue { it.maxDepth }

    fun maximumDiveDepth() =
        diveList.maxOfOrNull { it.maxDepth } ?: 0.0

    fun averageDiveDuration() =
        averageDiveValue { it.duration.toDouble() }

    fun totalUnderwaterTime() =
        diveList.sumOf { it.duration }

    fun averageWaterTemperature() =
        averageDiveValue { it.waterTemperature }
}