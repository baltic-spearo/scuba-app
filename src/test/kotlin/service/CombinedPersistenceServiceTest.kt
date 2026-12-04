package service

import model.Diver
import model.LoggedDive
import persistence.JSONSerializer
import persistence.XMLSerializer
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import java.io.File
import java.time.LocalDate
import model.DiverDive

class CombinedPersistenceServiceTest {

    private lateinit var diverService: DiverService
    private lateinit var loggedDiveService: LoggedDiveService
    private lateinit var diverDiveService: DiverDiveService

    private lateinit var jsonPersistence: CombinedPersistenceService
    private lateinit var xmlPersistence: CombinedPersistenceService

    private lateinit var diver1: Diver
    private lateinit var dive1: LoggedDive

    @BeforeEach
    fun setUp() {
        diverService = DiverService(
            JSONSerializer(File("test-combined-divers.json"))
        )

        loggedDiveService = LoggedDiveService(
            JSONSerializer(File("test-combined-dives.json"))
        )

        diverDiveService = DiverDiveService(
            diverService,
            loggedDiveService,
            JSONSerializer(File("test-combined-relationships.json"))
        )

        jsonPersistence = CombinedPersistenceService(
            diverService,
            loggedDiveService,
            diverDiveService,
            JSONSerializer(File("test-combined-divers.json")),
            JSONSerializer(File("test-combined-dives.json")),
            JSONSerializer(File("test-combined-relationships.json"))
        )

        xmlPersistence = CombinedPersistenceService(
            diverService,
            loggedDiveService,
            diverDiveService,
            XMLSerializer(File("test-combined-divers.xml")),
            XMLSerializer(File("test-combined-dives.xml")),
            XMLSerializer(File("test-combined-relationships.xml"))
        )

        diver1 = Diver(
            0, "John Smith", LocalDate.of(1995, 5, 10),
            "john@example.com", "Open Water", 25
        )

        dive1 = LoggedDive(
            0, "Blue Hole", LocalDate.of(2026, 6, 15),
            18.5, 45, 22.0, 15, "Recreational", "Good visibility"
        )
    }

    @AfterEach
    fun tearDown() {
        File("test-combined-divers.json").delete()
        File("test-combined-dives.json").delete()
        File("test-combined-relationships.json").delete()

        File("test-combined-divers.xml").delete()
        File("test-combined-dives.xml").delete()
        File("test-combined-relationships.xml").delete()
    }

    @Nested
    inner class JSONPersistence {

        @Test
        fun `saving and loading all data using JSON restores correct data`() {
            diverService.addDiver(diver1)
            loggedDiveService.addDive(dive1)
            diverDiveService.addDiverToDive(diver1.diverId, dive1.diveId)

            jsonPersistence.saveAll()

            diverDiveService.replaceRelationships(emptyList())
            diverService.replaceDivers(emptyList())
            loggedDiveService.replaceDives(emptyList())

            jsonPersistence.loadAll()

            assertEquals(1, diverService.getDivers().size)
            assertEquals(1, loggedDiveService.getDives().size)
            assertEquals(1, diverDiveService.getRelationships().size)

            assertEquals(diver1, diverService.findDiverById(diver1.diverId))
            assertEquals(dive1, loggedDiveService.findDiveById(dive1.diveId))

            val relationship = diverDiveService.getRelationships()[0]

            assertEquals(diver1.diverId, relationship.diverId)
            assertEquals(dive1.diveId, relationship.diveId)
        }

        @Test
        fun `saving and loading empty collections using JSON works correctly`() {
            jsonPersistence.saveAll()
            jsonPersistence.loadAll()

            assertTrue(diverService.getDivers().isEmpty())
            assertTrue(loggedDiveService.getDives().isEmpty())
            assertTrue(diverDiveService.getRelationships().isEmpty())
        }

        @Test
        fun `JSON persistence preserves archived dive status`() {
            loggedDiveService.addDive(dive1)
            loggedDiveService.archiveDive(dive1.diveId)

            jsonPersistence.saveAll()
            loggedDiveService.replaceDives(emptyList())
            jsonPersistence.loadAll()

            assertEquals(1, loggedDiveService.numberOfArchivedDives())
            assertEquals(0, loggedDiveService.numberOfActiveDives())
        }

        @Test
        fun `adding records after loading JSON assigns unique IDs`() {
            diverService.addDiver(diver1)
            loggedDiveService.addDive(dive1)

            jsonPersistence.saveAll()

            diverService.replaceDivers(emptyList())
            loggedDiveService.replaceDives(emptyList())

            jsonPersistence.loadAll()

            val diver2 = diver1.copy()
            val dive2 = dive1.copy()

            diverService.addDiver(diver2)
            loggedDiveService.addDive(dive2)

            assertEquals(2, diverService.getDivers().size)
            assertEquals(2, loggedDiveService.getDives().size)

            assertNotEquals(diver1.diverId, diver2.diverId)
            assertNotEquals(dive1.diveId, dive2.diveId)
        }
    }

    @Nested
    inner class XMLPersistence {

        @Test
        fun `saving and loading all data using XML restores correct data`() {
            diverService.addDiver(diver1)
            loggedDiveService.addDive(dive1)
            diverDiveService.addDiverToDive(diver1.diverId, dive1.diveId)

            xmlPersistence.saveAll()

            diverDiveService.replaceRelationships(emptyList())
            diverService.replaceDivers(emptyList())
            loggedDiveService.replaceDives(emptyList())

            xmlPersistence.loadAll()

            assertEquals(1, diverService.getDivers().size)
            assertEquals(1, loggedDiveService.getDives().size)
            assertEquals(1, diverDiveService.getRelationships().size)

            assertEquals(diver1, diverService.findDiverById(diver1.diverId))
            assertEquals(dive1, loggedDiveService.findDiveById(dive1.diveId))

            val relationship = diverDiveService.getRelationships()[0]

            assertEquals(diver1.diverId, relationship.diverId)
            assertEquals(dive1.diveId, relationship.diveId)
        }

        @Test
        fun `saving and loading empty collections using XML works correctly`() {
            xmlPersistence.saveAll()
            xmlPersistence.loadAll()

            assertTrue(diverService.getDivers().isEmpty())
            assertTrue(loggedDiveService.getDives().isEmpty())
            assertTrue(diverDiveService.getRelationships().isEmpty())
        }

        @Test
        fun `XML persistence preserves archived dive status`() {
            loggedDiveService.addDive(dive1)
            loggedDiveService.archiveDive(dive1.diveId)

            xmlPersistence.saveAll()
            loggedDiveService.replaceDives(emptyList())
            xmlPersistence.loadAll()

            assertEquals(1, loggedDiveService.numberOfArchivedDives())
            assertEquals(0, loggedDiveService.numberOfActiveDives())
        }

        @Test
        fun `adding records after loading XML assigns unique IDs`() {
            diverService.addDiver(diver1)
            loggedDiveService.addDive(dive1)

            xmlPersistence.saveAll()

            diverService.replaceDivers(emptyList())
            loggedDiveService.replaceDives(emptyList())

            xmlPersistence.loadAll()

            val diver2 = diver1.copy()
            val dive2 = dive1.copy()

            diverService.addDiver(diver2)
            loggedDiveService.addDive(dive2)

            assertEquals(2, diverService.getDivers().size)
            assertEquals(2, loggedDiveService.getDives().size)

            assertNotEquals(diver1.diverId, diver2.diverId)
            assertNotEquals(dive1.diveId, dive2.diveId)
        }
    }

    @Nested
    inner class PersistenceErrors {

        @Test
        fun `loading missing JSON files throws an exception`() {
            assertThrows(Exception::class.java) {
                jsonPersistence.loadAll()
            }
        }

        @Test
        fun `loading invalid JSON throws an exception`() {
            jsonPersistence.saveAll()

            File("test-combined-dives.json").writeText("Invalid JSON")

            assertThrows(Exception::class.java) {
                jsonPersistence.loadAll()
            }
        }

        @Test
        fun `loading missing XML files throws an exception`() {
            assertThrows(Exception::class.java) {
                xmlPersistence.loadAll()
            }
        }

        @Test
        fun `loading invalid XML throws an exception`() {
            xmlPersistence.saveAll()

            File("test-combined-dives.xml").writeText("Invalid XML")

            assertThrows(Exception::class.java) {
                xmlPersistence.loadAll()
            }
        }

        @Test
        fun `failed JSON loading preserves existing data`() {
            jsonPersistence.saveAll()

            diverService.addDiver(diver1)
            loggedDiveService.addDive(dive1)
            diverDiveService.addDiverToDive(diver1.diverId, dive1.diveId)

            File("test-combined-relationships.json").delete()

            assertThrows(Exception::class.java) {
                jsonPersistence.loadAll()
            }

            assertEquals(1, diverService.getDivers().size)
            assertEquals(1, loggedDiveService.getDives().size)
            assertEquals(1, diverDiveService.getRelationships().size)
        }

        @Test
        fun `failed XML loading preserves existing data`() {
            xmlPersistence.saveAll()

            diverService.addDiver(diver1)
            loggedDiveService.addDive(dive1)
            diverDiveService.addDiverToDive(diver1.diverId, dive1.diveId)

            File("test-combined-relationships.xml").delete()

            assertThrows(Exception::class.java) {
                xmlPersistence.loadAll()
            }

            assertEquals(1, diverService.getDivers().size)
            assertEquals(1, loggedDiveService.getDives().size)
            assertEquals(1, diverDiveService.getRelationships().size)
        }
    }

    @Nested
    inner class RelationshipValidation {

        @Test
        fun `loading JSON removes invalid and duplicate relationships`() {
            diverService.addDiver(diver1)
            loggedDiveService.addDive(dive1)

            jsonPersistence.saveAll()

            val relationships = arrayListOf(
                DiverDive(diver1.diverId, dive1.diveId),
                DiverDive(diver1.diverId, dive1.diveId),
                DiverDive(999, dive1.diveId),
                DiverDive(diver1.diverId, 999)
            )

            JSONSerializer(
                File("test-combined-relationships.json")
            ).write(relationships)

            jsonPersistence.loadAll()

            assertEquals(1, diverDiveService.getRelationships().size)
            assertEquals(
                DiverDive(diver1.diverId, dive1.diveId),
                diverDiveService.getRelationships()[0]
            )
        }

        @Test
        fun `loading XML removes invalid and duplicate relationships`() {
            diverService.addDiver(diver1)
            loggedDiveService.addDive(dive1)

            xmlPersistence.saveAll()

            val relationships = arrayListOf(
                DiverDive(diver1.diverId, dive1.diveId),
                DiverDive(diver1.diverId, dive1.diveId),
                DiverDive(999, dive1.diveId),
                DiverDive(diver1.diverId, 999)
            )

            XMLSerializer(
                File("test-combined-relationships.xml")
            ).write(relationships)

            xmlPersistence.loadAll()

            assertEquals(1, diverDiveService.getRelationships().size)
            assertEquals(
                DiverDive(diver1.diverId, dive1.diveId),
                diverDiveService.getRelationships()[0]
            )
        }
    }
}