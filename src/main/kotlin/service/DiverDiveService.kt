package service

import model.DiverDive
import persistence.Serializer

/**
 * This class manages many-to-many relationships between divers and dives.
 * It validates relationships, prevents duplicates and provides persistence.
 *
 * @property diverService The service used to access diver records.
 * @property loggedDiveService The service used to access dive records.
 * @property serializer A serializer instance for reading and writing relationships.
 * @constructor Initializes the DiverDiveService with the specified services and serializer.
 */
class DiverDiveService(
    private val diverService: DiverService,
    private val loggedDiveService: LoggedDiveService,
    private val serializer: Serializer,
) {
    private var diverDiveList = ArrayList<DiverDive>()

    private fun validRelationshipIds(
        diverId: Int,
        diveId: Int,
    ) = diverService.findDiverById(diverId) != null &&
        loggedDiveService.findDiveById(diveId) != null

    private fun relationshipExists(
        diverId: Int,
        diveId: Int,
    ) = diverDiveList.any {
        it.diverId == diverId && it.diveId == diveId
    }

    /**
     * Assigns a diver to a dive if both records exist and the relationship is unique.
     *
     * @param diverId The ID of the diver.
     * @param diveId The ID of the dive.
     * @return true if the relationship was added, false otherwise.
     */
    fun addDiverToDive(
        diverId: Int,
        diveId: Int,
    ): Boolean {
        if (!validRelationshipIds(diverId, diveId)) return false

        if (relationshipExists(diverId, diveId)) return false

        return diverDiveList.add(DiverDive(diverId, diveId))
    }

    /**
     * Removes an existing relationship between a diver and a dive.
     *
     * @param diverId The ID of the diver.
     * @param diveId The ID of the dive.
     * @return true if the relationship was removed, false otherwise.
     */
    fun removeDiverFromDive(
        diverId: Int,
        diveId: Int,
    ) = diverDiveList.removeIf {
        it.diverId == diverId && it.diveId == diveId
    }

    /**
     * Updates an existing relationship while validating the new IDs
     * and preventing duplicate relationships.
     *
     * @param diverId The current diver ID.
     * @param diveId The current dive ID.
     * @param newDiverId The new diver ID.
     * @param newDiveId The new dive ID.
     * @return true if the update succeeds or the valid relationship is unchanged,
     * false otherwise.
     */
    fun updateRelationship(
        diverId: Int,
        diveId: Int,
        newDiverId: Int,
        newDiveId: Int,
    ): Boolean {
        val index =
            diverDiveList.indexOfFirst {
                it.diverId == diverId && it.diveId == diveId
            }

        if (index == -1) return false

        if (!validRelationshipIds(newDiverId, newDiveId)) return false

        if (diverId == newDiverId && diveId == newDiveId) return true

        if (relationshipExists(newDiverId, newDiveId)) return false

        diverDiveList[index] = DiverDive(newDiverId, newDiveId)
        return true
    }

    /**
     * Removes all relationships associated with a specified diver.
     *
     * @param diverId The ID of the diver.
     * @return true if any relationships were removed, false otherwise.
     */
    fun removeRelationshipsByDiver(diverId: Int) = diverDiveList.removeIf { it.diverId == diverId }

    /**
     * Removes all relationships associated with a specified dive.
     *
     * @param diveId The ID of the dive.
     * @return true if any relationships were removed, false otherwise.
     */
    fun removeRelationshipsByDive(diveId: Int) = diverDiveList.removeIf { it.diveId == diveId }

    /**
     * Retrieves all relationships associated with a specified diver.
     *
     * @param diverId The ID of the diver.
     * @return A list of matching [DiverDive] relationships.
     */
    fun getDivesByDiver(diverId: Int) = diverDiveList.filter { it.diverId == diverId }

    /**
     * Retrieves all relationships associated with a specified dive.
     *
     * @param diveId The ID of the dive.
     * @return A list of matching [DiverDive] relationships.
     */
    fun getDiversByDive(diveId: Int) = diverDiveList.filter { it.diveId == diveId }

    /**
     * Saves the current list of relationships to persistent storage.
     */
    fun store() {
        serializer.write(diverDiveList)
    }

    /**
     * Loads relationships from persistent storage,
     * removing invalid and duplicate relationships.
     */
    fun load() {
        val array = serializer.read(Array<DiverDive>::class.java)

        val validRelationships =
            array
                .filter {
                    validRelationshipIds(it.diverId, it.diveId)
                }.distinctBy { it.diverId to it.diveId }

        diverDiveList = ArrayList(validRelationships)
    }

    /**
     * Replaces the current relationships with valid, unique relationships
     * from the supplied list.
     *
     * @param relationships The list of relationships to add.
     */
    fun replaceRelationships(relationships: List<DiverDive>) {
        diverDiveList = ArrayList()

        relationships.forEach {
            addDiverToDive(it.diverId, it.diveId)
        }
    }

    /**
     * Returns all stored diver-dive relationships.
     *
     * @return A list of all [DiverDive] relationships.
     */
    fun getRelationships(): List<DiverDive> = diverDiveList
}
