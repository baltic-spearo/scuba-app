package service

import model.DiverDive
import persistence.Serializer

class DiverDiveService(
    private val diverService: DiverService,
    private val loggedDiveService: LoggedDiveService,
    private val serializer: Serializer
) {

    private var diverDiveList = ArrayList<DiverDive>()

    fun addDiverToDive(diverId: Int, diveId: Int): Boolean {
        if (diverService.findDiverById(diverId) == null) return false
        if (loggedDiveService.findDiveById(diveId) == null) return false

        if (diverDiveList.any {
                it.diverId == diverId && it.diveId == diveId
            }) return false

        return diverDiveList.add(DiverDive(diverId, diveId))
    }

    fun removeDiverFromDive(diverId: Int, diveId: Int): Boolean {
        return diverDiveList.removeIf {
            it.diverId == diverId && it.diveId == diveId
        }
    }

    fun updateRelationship(diverId: Int, diveId: Int, newDiverId: Int, newDiveId: Int): Boolean {
        val index = diverDiveList.indexOfFirst {
            it.diverId == diverId && it.diveId == diveId
        }

        if (index == -1) return false

        if (diverService.findDiverById(newDiverId) == null) return false
        if (loggedDiveService.findDiveById(newDiveId) == null) return false

        if (diverId == newDiverId && diveId == newDiveId) return true

        if (diverDiveList.any {
                it.diverId == newDiverId && it.diveId == newDiveId
            }) return false

        diverDiveList[index] = DiverDive(newDiverId, newDiveId)
        return true
    }

    fun removeRelationshipsByDiver(diverId: Int): Boolean {
        return diverDiveList.removeIf {
            it.diverId == diverId
        }
    }

    fun removeRelationshipsByDive(diveId: Int): Boolean {
        return diverDiveList.removeIf {
            it.diveId == diveId
        }
    }

    fun getDivesByDiver(diverId: Int): List<DiverDive> {
        return diverDiveList.filter { it.diverId == diverId }
    }

    fun getDiversByDive(diveId: Int): List<DiverDive> {
        return diverDiveList.filter { it.diveId == diveId }
    }

    fun store() {
        serializer.write(diverDiveList)
    }

    fun load() {
        val array = serializer.read(Array<DiverDive>::class.java)

        val validRelationships = array.filter {
            diverService.findDiverById(it.diverId) != null &&
                    loggedDiveService.findDiveById(it.diveId) != null
        }.distinctBy { it.diverId to it.diveId }

        diverDiveList = ArrayList(validRelationships)
    }

    fun replaceRelationships(relationships: List<DiverDive>) {
        diverDiveList = ArrayList()

        for ((diverId, diveId) in relationships) {
            addDiverToDive(diverId, diveId)
        }
    }

    fun getRelationships(): List<DiverDive> {
        return diverDiveList
    }

}