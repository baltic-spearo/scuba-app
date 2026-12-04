package service

import model.DiverDive
import persistence.Serializer

class DiverDiveService(
    private val diverService: DiverService,
    private val loggedDiveService: LoggedDiveService,
    private val serializer: Serializer
) {

    private var diverDiveList = ArrayList<DiverDive>()

    private fun validRelationshipIds(diverId: Int, diveId: Int) =
        diverService.findDiverById(diverId) != null &&
                loggedDiveService.findDiveById(diveId) != null

    private fun relationshipExists(diverId: Int, diveId: Int) =
        diverDiveList.any {
            it.diverId == diverId && it.diveId == diveId
        }

    fun addDiverToDive(diverId: Int, diveId: Int): Boolean {
        if (!validRelationshipIds(diverId, diveId)) return false

        if (relationshipExists(diverId, diveId)) return false

        return diverDiveList.add(DiverDive(diverId, diveId))
    }

    fun removeDiverFromDive(diverId: Int, diveId: Int) =
            diverDiveList.removeIf {
            it.diverId == diverId && it.diveId == diveId
        }

    fun updateRelationship(diverId: Int, diveId: Int, newDiverId: Int, newDiveId: Int): Boolean {
        val index = diverDiveList.indexOfFirst {
            it.diverId == diverId && it.diveId == diveId
        }

        if (index == -1) return false

        if (!validRelationshipIds(newDiverId, newDiveId)) return false

        if (diverId == newDiverId && diveId == newDiveId) return true

        if (relationshipExists(newDiverId, newDiveId)) return false

        diverDiveList[index] = DiverDive(newDiverId, newDiveId)
        return true
    }

    fun removeRelationshipsByDiver(diverId: Int) =
         diverDiveList.removeIf { it.diverId == diverId }

    fun removeRelationshipsByDive(diveId: Int) =
        diverDiveList.removeIf { it.diveId == diveId }

    fun getDivesByDiver(diverId: Int) =
        diverDiveList.filter { it.diverId == diverId }

    fun getDiversByDive(diveId: Int) =
        diverDiveList.filter { it.diveId == diveId }

    fun store() {
        serializer.write(diverDiveList)
    }

    fun load() {
        val array = serializer.read(Array<DiverDive>::class.java)

        val validRelationships = array.filter {
            validRelationshipIds(it.diverId, it.diveId)
        }.distinctBy { it.diverId to it.diveId }

        diverDiveList = ArrayList(validRelationships)
    }

    fun replaceRelationships(relationships: List<DiverDive>) {
        diverDiveList = ArrayList()

        relationships.forEach {
            addDiverToDive(it.diverId, it.diveId)
        }
    }

    fun getRelationships(): List<DiverDive> = diverDiveList

}