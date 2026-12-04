package service
import model.Diver
import persistence.Serializer

/**
 * This class manages a list of divers and provides functionality for adding,
 * updating, deleting, searching and filtering divers.
 * It uses a [Serializer] to load and store divers persistently.
 *
 * @property serializer A serializer instance for reading and writing divers.
 * @constructor Initializes the DiverService with the specified [serializerType].
 */

class DiverService(
    serializerType: Serializer,
) {
    private val serializer: Serializer = serializerType
    private var diverList = ArrayList<Diver>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
     * Adds a new [Diver] to the list and assigns a unique ID.
     *
     * @param diver The [Diver] to be added.
     */
    fun addDiver(diver: Diver) {
        diver.diverId = getId()
        diverList.add(diver)
    }

    /**
     * Returns all divers currently stored in the list.
     *
     * @return A list of all registered divers.
     */
    fun getDivers(): List<Diver> = diverList

    /**
     * Finds a diver using their unique ID.
     *
     * @param id The ID of the diver to find.
     * @return The matching [Diver], or null if not found.
     */
    fun findDiverById(id: Int) = diverList.find { it.diverId == id }

    private fun updateLastId() {
        lastId = (diverList.maxOfOrNull { it.diverId } ?: -1) + 1
    }

    /**
     * Deletes a diver using their unique ID.
     *
     * @param id The ID of the diver to delete.
     * @return true if the diver was deleted, false otherwise.
     */
    fun deleteDiver(id: Int) = diverList.removeIf { it.diverId == id }

    /**
     * Updates an existing diver while preserving their original ID.
     *
     * @param id The ID of the diver to update.
     * @param updated The [Diver] containing the updated details.
     * @return true if the diver was updated, false otherwise.
     */
    fun updateDiver(
        id: Int,
        updated: Diver,
    ): Boolean {
        val index = diverList.indexOfFirst { it.diverId == id }

        if (index != -1) {
            diverList[index] = updated.copy(diverId = id)
            return true
        }
        return false
    }

    /**
     * Loads divers from persistent storage and restores the ID counter.
     */
    fun load() {
        val array = serializer.read(Array<Diver>::class.java)
        replaceDivers(array.toList())
    }

    /**
     * Saves the current list of divers to persistent storage.
     */
    fun store() {
        serializer.write(diverList)
    }

    /**
     * Replaces the current list of divers and updates the ID counter.
     *
     * @param divers The list of divers to store.
     */
    fun replaceDivers(divers: List<Diver>) {
        diverList = ArrayList(divers)
        updateLastId()
    }

    /**
     * Searches for divers by name, ignoring case.
     *
     * @param name The name or partial name to search for.
     * @return A list of matching divers.
     */
    fun searchDiversByName(name: String) =
        diverList.filter {
            it.fullName.contains(name, ignoreCase = true)
        }

    private fun matchesCertification(
        diver: Diver,
        certification: String,
    ) = diver.certification.equals(certification, ignoreCase = true)

    /**
     * Filters divers by certification, ignoring case.
     *
     * @param certification The certification to filter by.
     * @return A list of divers with the specified certification.
     */
    fun filterDiversByCertification(certification: String) =
        diverList.filter {
            matchesCertification(it, certification)
        }

    /**
     * Filters divers by their minimum number of previous dives.
     *
     * @param minDives The minimum number of previous dives.
     * @return A list of divers meeting the minimum requirement.
     */
    fun filterDiversByPreviousDives(minDives: Int) =
        diverList.filter {
            it.previousDives >= minDives
        }

    /**
     * Counts all registered divers.
     *
     * @return The total number of divers.
     */
    fun numberOfDivers() = diverList.size

    /**
     * Counts divers with the specified certification, ignoring case.
     *
     * @param certification The certification to count.
     * @return The number of matching divers.
     */
    fun numberOfDiversByCertification(certification: String) =
        diverList.count {
            matchesCertification(it, certification)
        }

    /**
     * Counts divers who have completed at least 100 previous dives.
     *
     * @return The number of experienced divers.
     */
    fun numberOfExperiencedDivers() = diverList.count { it.previousDives >= 100 }
}
