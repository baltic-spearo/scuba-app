package service
import model.Diver
import persistence.Serializer

class DiverService(serializerType: Serializer) {

    private val serializer: Serializer = serializerType
    private var diverList = ArrayList<Diver>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addDiver(diver: Diver) {
        diver.diverId = getId()
        diverList.add(diver)
    }

    fun getDivers(): List<Diver> = diverList

    fun findDiverById(id: Int) =
        diverList.find { it.diverId == id }

    private fun updateLastId() {
        lastId = (diverList.maxOfOrNull { it.diverId } ?: -1) + 1
    }

    fun deleteDiver(id: Int) =
        diverList.removeIf { it.diverId == id }

    fun updateDiver(id: Int, updated: Diver): Boolean {
        val index = diverList.indexOfFirst { it.diverId == id }

        if (index != -1) {
            diverList[index] = updated.copy(diverId = id)
            return true
        }
        return false
    }

    fun load() {
        val array = serializer.read(Array<Diver>::class.java)
        replaceDivers(array.toList())
    }

    fun store() {
        serializer.write(diverList)
    }

    fun replaceDivers(divers: List<Diver>) {
        diverList = ArrayList(divers)
        updateLastId()
    }

    fun searchDiversByName(name: String) =
        diverList.filter {
            it.fullName.contains(name, ignoreCase = true)
        }

    private fun matchesCertification(diver: Diver, certification: String) =
        diver.certification.equals(certification, ignoreCase = true)

    fun filterDiversByCertification(certification: String) =
        diverList.filter {
            matchesCertification(it, certification)
        }

    fun filterDiversByPreviousDives(minDives: Int) =
        diverList.filter {
            it.previousDives >= minDives
        }

    fun numberOfDivers() = diverList.size

    fun numberOfDiversByCertification(certification: String) =
        diverList.count {
            matchesCertification(it, certification)
        }

    fun numberOfExperiencedDivers() =
        diverList.count { it.previousDives >= 100 }
}