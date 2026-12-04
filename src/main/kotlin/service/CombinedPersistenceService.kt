package service

import persistence.Serializer

/**
 * Manages the combined persistence of divers, dives and their relationships.
 * Supports JSON and XML storage through the supplied serializers.
 *
 * @property diverService The service managing diver records.
 * @property loggedDiveService The service managing dive records.
 * @property diverDiveService The service managing relationships.
 * @param diverSerializer The serializer for diver records.
 * @param diveSerializer The serializer for dive records.
 * @param relationshipSerializer The serializer for relationship records.
 * @constructor Initializes combined persistence with the specified services and serializers.
 */
class CombinedPersistenceService(
    private val diverService: DiverService,
    private val loggedDiveService: LoggedDiveService,
    private val diverDiveService: DiverDiveService,
    diverSerializer: Serializer,
    diveSerializer: Serializer,
    relationshipSerializer: Serializer,
) {
    private val storedDivers = DiverService(diverSerializer)
    private val storedDives = LoggedDiveService(diveSerializer)

    private val storedRelationships =
        DiverDiveService(
            storedDivers,
            storedDives,
            relationshipSerializer,
        )

    /**
     * Saves all divers, dives and relationships to persistent storage.
     * Copies the current records into the storage services before saving.
     */
    fun saveAll() {
        storedDivers.replaceDivers(diverService.getDivers())
        storedDives.replaceDives(loggedDiveService.getDives())
        storedRelationships.replaceRelationships(
            diverDiveService.getRelationships(),
        )

        storedDivers.store()
        storedDives.store()
        storedRelationships.store()
    }

    /**
     * Loads all divers, dives and relationships from persistent storage.
     * Loads and validates records before replacing the current application data.
     * This prevents partial loading if a file cannot be read.
     */
    fun loadAll() {
        storedDivers.load()
        storedDives.load()
        storedRelationships.load()

        diverService.replaceDivers(storedDivers.getDivers())
        loggedDiveService.replaceDives(storedDives.getDives())
        diverDiveService.replaceRelationships(
            storedRelationships.getRelationships(),
        )
    }
}
