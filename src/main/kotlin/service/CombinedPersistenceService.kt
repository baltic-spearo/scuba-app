package service

import persistence.Serializer

class CombinedPersistenceService(
    private val diverService: DiverService,
    private val loggedDiveService: LoggedDiveService,
    private val diverDiveService: DiverDiveService,
    diverSerializer: Serializer,
    diveSerializer: Serializer,
    relationshipSerializer: Serializer
) {
    private val storedDivers = DiverService(diverSerializer)
    private val storedDives = LoggedDiveService(diveSerializer)

    private val storedRelationships = DiverDiveService(
        storedDivers,
        storedDives,
        relationshipSerializer
    )

    fun saveAll() {
        storedDivers.replaceDivers(diverService.getDivers())
        storedDives.replaceDives(loggedDiveService.getDives())
        storedRelationships.replaceRelationships(
            diverDiveService.getRelationships()
        )

        storedDivers.store()
        storedDives.store()
        storedRelationships.store()
    }

    fun loadAll() {
        storedDivers.load()
        storedDives.load()
        storedRelationships.load()

        diverService.replaceDivers(storedDivers.getDivers())
        loggedDiveService.replaceDives(storedDives.getDives())
        diverDiveService.replaceRelationships(
            storedRelationships.getRelationships()
        )
    }
}