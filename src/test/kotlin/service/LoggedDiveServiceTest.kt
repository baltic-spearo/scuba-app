
package service

import model.LoggedDive
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File
import java.time.LocalDate

class LoggedDiveServiceTest {
    private lateinit var dive1: LoggedDive
    private lateinit var emptyDiveService: LoggedDiveService
    private lateinit var populatedDiveService: LoggedDiveService

    @BeforeEach
    fun setUp() {
        dive1 =
            LoggedDive(
                0,
                "Blue Hole",
                LocalDate.of(2026, 6, 15),
                18.5,
                45,
                22.0,
                15,
                "Recreational",
                "Good visibility",
            )

        emptyDiveService =
            LoggedDiveService(
                XMLSerializer(File("test-empty-dives.xml")),
            )

        populatedDiveService =
            LoggedDiveService(
                XMLSerializer(File("test-dives.xml")),
            )

        populatedDiveService.addDive(dive1)
    }

    private fun sampleUpdatedDive() = dive1.copy(location = "New Location")

    private fun sampleSecondDive() =
        dive1.copy(
            maxDepth = 25.5,
            duration = 55,
            waterTemperature = 18.0,
        )

    @Nested
    inner class XMLPersistence {
        @Test
        fun `saving and loading an empty collection in XML doesn't crash app`() {
            val file = File("test-empty-dives.xml")

            emptyDiveService.store()

            val loadedDives = LoggedDiveService(XMLSerializer(file))
            loadedDives.load()

            assertTrue(emptyDiveService.getDives().isEmpty())
            assertTrue(loadedDives.getDives().isEmpty())

            file.delete()
        }

        @Test
        fun `saving and loading dives using XML restores correct data`() {
            val file = File("test-dives.xml")

            populatedDiveService.store()

            val loadedDives = LoggedDiveService(XMLSerializer(file))
            loadedDives.load()

            assertEquals(1, loadedDives.getDives().size)
            assertEquals(dive1.location, loadedDives.getDives()[0].location)
            assertEquals(dive1.maxDepth, loadedDives.getDives()[0].maxDepth)

            file.delete()
        }

        @Test
        fun `adding a dive after loading XML assigns a unique ID`() {
            val file = File("test-dives-ids.xml")

            val savingService = LoggedDiveService(XMLSerializer(file))
            savingService.addDive(dive1.copy())
            savingService.store()

            val loadingService = LoggedDiveService(XMLSerializer(file))
            loadingService.load()

            val newDive = dive1.copy()
            loadingService.addDive(newDive)

            assertEquals(2, loadingService.getDives().size)
            assertEquals(1, loadingService.getDives()[0].diveId)
            assertEquals(2, newDive.diveId)

            file.delete()
        }
    }

    @Nested
    inner class JSONPersistence {
        @Test
        fun `saving and loading dives using JSON restores correct data`() {
            val file = File("test-dives.json")

            val savingService = LoggedDiveService(JSONSerializer(file))
            savingService.addDive(dive1.copy())
            savingService.store()

            val loadingService = LoggedDiveService(JSONSerializer(file))
            loadingService.load()

            assertEquals(1, loadingService.getDives().size)
            assertEquals(dive1.location, loadingService.getDives()[0].location)
            assertEquals(dive1.maxDepth, loadingService.getDives()[0].maxDepth)

            file.delete()
        }

        @Test
        fun `adding a dive after loading JSON assigns a unique ID`() {
            val file = File("test-dives-ids.json")

            val savingService = LoggedDiveService(JSONSerializer(file))
            savingService.addDive(dive1.copy())
            savingService.store()

            val loadingService = LoggedDiveService(JSONSerializer(file))
            loadingService.load()

            val newDive = dive1.copy()
            loadingService.addDive(newDive)

            assertEquals(2, loadingService.getDives().size)
            assertEquals(1, loadingService.getDives()[0].diveId)
            assertEquals(2, newDive.diveId)

            file.delete()
        }

        @Test
        fun `saving and loading an empty collection in JSON doesn't crash app`() {
            val file = File("test-empty-dives.json")

            val savingService = LoggedDiveService(JSONSerializer(file))
            savingService.store()

            val loadingService = LoggedDiveService(JSONSerializer(file))
            loadingService.load()

            assertTrue(savingService.getDives().isEmpty())
            assertTrue(loadingService.getDives().isEmpty())

            file.delete()
        }
    }

    @Nested
    inner class AddDives {
        @Test
        fun `add dive to an empty service increases size correctly`() {
            assertEquals(0, emptyDiveService.getDives().size)
            emptyDiveService.addDive(dive1.copy())
            assertEquals(1, emptyDiveService.getDives().size)
        }

        @Test
        fun `add dive to a populated service increases size correctly`() {
            assertEquals(1, populatedDiveService.getDives().size)
            populatedDiveService.addDive(dive1.copy())
            assertEquals(2, populatedDiveService.getDives().size)
        }

        @Test
        fun `new dive is not archived`() {
            val newDive = dive1.copy(isArchived = true)
            emptyDiveService.addDive(newDive)

            assertFalse(newDive.isArchived)
        }
    }

    @Nested
    inner class GetDives {
        @Test
        fun `getDives returns an empty list when service is empty`() {
            assertTrue(emptyDiveService.getDives().isEmpty())
        }

        @Test
        fun `getDives returns all dives when service is populated`() {
            assertEquals(1, populatedDiveService.getDives().size)
        }
    }

    @Nested
    inner class DeleteDives {
        @Test
        fun `deleting an existing dive returns true`() {
            assertTrue(populatedDiveService.deleteDive(dive1.diveId))
        }

        @Test
        fun `deleting a non-existent dive returns false`() {
            assertFalse(populatedDiveService.deleteDive(999))
        }

        @Test
        fun `deleting a dive reduces the number of dives`() {
            populatedDiveService.deleteDive(dive1.diveId)
            assertEquals(0, populatedDiveService.getDives().size)
        }

        @Test
        fun `deleting from an empty service returns false`() {
            assertFalse(emptyDiveService.deleteDive(1))
        }
    }

    @Nested
    inner class FindDives {
        @Test
        fun `finding an existing dive returns the correct dive`() {
            val dive = populatedDiveService.findDiveById(dive1.diveId)
            assertEquals(dive1.location, dive?.location)
        }

        @Test
        fun `finding a non-existent dive returns null`() {
            assertNull(populatedDiveService.findDiveById(999))
        }

        @Test
        fun `finding a dive in an empty service returns null`() {
            assertNull(emptyDiveService.findDiveById(1))
        }
    }

    @Nested
    inner class UpdateDives {
        @Test
        fun `updating an existing dive returns true`() {
            val updatedDive = sampleUpdatedDive()
            assertTrue(populatedDiveService.updateDive(dive1.diveId, updatedDive))
        }

        @Test
        fun `updating a non-existent dive returns false`() {
            val updatedDive = sampleUpdatedDive()
            assertFalse(populatedDiveService.updateDive(999, updatedDive))
        }

        @Test
        fun `updating a dive changes its details`() {
            val updatedDive = sampleUpdatedDive()
            populatedDiveService.updateDive(dive1.diveId, updatedDive)

            val retrievedDive = populatedDiveService.findDiveById(dive1.diveId)
            assertEquals("New Location", retrievedDive?.location)
        }

        @Test
        fun `updating a dive preserves its original ID`() {
            val updatedDive = dive1.copy(diveId = 999, location = "New Location")
            populatedDiveService.updateDive(dive1.diveId, updatedDive)

            assertEquals(dive1.diveId, populatedDiveService.getDives()[0].diveId)
        }
    }

    @Nested
    inner class ArchiveDives {
        @Test
        fun `archiving an active dive returns true`() {
            assertTrue(populatedDiveService.archiveDive(dive1.diveId))
            assertTrue(dive1.isArchived)
        }

        @Test
        fun `archiving an already archived dive returns false`() {
            populatedDiveService.archiveDive(dive1.diveId)

            assertFalse(populatedDiveService.archiveDive(dive1.diveId))
        }

        @Test
        fun `archiving a non-existent dive returns false`() {
            assertFalse(populatedDiveService.archiveDive(999))
        }

        @Test
        fun `archiving a dive in an empty service returns false`() {
            assertFalse(emptyDiveService.archiveDive(1))
        }

        @Test
        fun `archiving a dive does not remove it`() {
            populatedDiveService.archiveDive(dive1.diveId)

            assertEquals(1, populatedDiveService.getDives().size)
        }
    }

    @Nested
    inner class CountDives {
        @Test
        fun `counting an empty dive collection returns zero`() {
            assertEquals(0, emptyDiveService.numberOfDives())
            assertEquals(0, emptyDiveService.numberOfActiveDives())
            assertEquals(0, emptyDiveService.numberOfArchivedDives())
        }

        @Test
        fun `counting all active dives returns correct values`() {
            populatedDiveService.addDive(dive1.copy())

            assertEquals(2, populatedDiveService.numberOfDives())
            assertEquals(2, populatedDiveService.numberOfActiveDives())
            assertEquals(0, populatedDiveService.numberOfArchivedDives())
        }

        @Test
        fun `counting all archived dives returns correct values`() {
            val dive2 = dive1.copy()
            populatedDiveService.addDive(dive2)

            listOf(dive1, dive2).forEach {
                populatedDiveService.archiveDive(it.diveId)
            }

            assertEquals(2, populatedDiveService.numberOfDives())
            assertEquals(0, populatedDiveService.numberOfActiveDives())
            assertEquals(2, populatedDiveService.numberOfArchivedDives())
        }

        @Test
        fun `counting mixed active and archived dives returns correct values`() {
            populatedDiveService.addDive(dive1.copy())
            populatedDiveService.archiveDive(dive1.diveId)

            assertEquals(2, populatedDiveService.numberOfDives())
            assertEquals(1, populatedDiveService.numberOfActiveDives())
            assertEquals(1, populatedDiveService.numberOfArchivedDives())
        }

        @Test
        fun `deleting a dive updates the counts correctly`() {
            populatedDiveService.deleteDive(dive1.diveId)

            assertEquals(0, populatedDiveService.numberOfDives())
            assertEquals(0, populatedDiveService.numberOfActiveDives())
            assertEquals(0, populatedDiveService.numberOfArchivedDives())
        }
    }

    @Nested
    inner class DiveAnalytics {
        @Test
        fun `analytics return zero for an empty collection`() {
            assertEquals(0.0, emptyDiveService.averageDiveDepth())
            assertEquals(0.0, emptyDiveService.maximumDiveDepth())
            assertEquals(0.0, emptyDiveService.averageDiveDuration())
            assertEquals(0, emptyDiveService.totalUnderwaterTime())
            assertEquals(0.0, emptyDiveService.averageWaterTemperature())
        }

        @Test
        fun `analytics return correct values for a single dive`() {
            assertEquals(18.5, populatedDiveService.averageDiveDepth())
            assertEquals(18.5, populatedDiveService.maximumDiveDepth())
            assertEquals(45.0, populatedDiveService.averageDiveDuration())
            assertEquals(45, populatedDiveService.totalUnderwaterTime())
            assertEquals(22.0, populatedDiveService.averageWaterTemperature())
        }

        @Test
        fun `analytics return correct values for multiple dives`() {
            val dive2 = sampleSecondDive()

            populatedDiveService.addDive(dive2)

            assertEquals(22.0, populatedDiveService.averageDiveDepth())
            assertEquals(25.5, populatedDiveService.maximumDiveDepth())
            assertEquals(50.0, populatedDiveService.averageDiveDuration())
            assertEquals(100, populatedDiveService.totalUnderwaterTime())
            assertEquals(20.0, populatedDiveService.averageWaterTemperature())
        }

        @Test
        fun `analytics include archived dives`() {
            populatedDiveService.archiveDive(dive1.diveId)

            assertEquals(18.5, populatedDiveService.averageDiveDepth())
            assertEquals(18.5, populatedDiveService.maximumDiveDepth())
            assertEquals(45.0, populatedDiveService.averageDiveDuration())
            assertEquals(45, populatedDiveService.totalUnderwaterTime())
            assertEquals(22.0, populatedDiveService.averageWaterTemperature())
        }

        @Test
        fun `analytics update correctly after deleting a dive`() {
            val dive2 = sampleSecondDive()

            populatedDiveService.addDive(dive2)
            populatedDiveService.deleteDive(dive1.diveId)

            assertEquals(25.5, populatedDiveService.averageDiveDepth())
            assertEquals(25.5, populatedDiveService.maximumDiveDepth())
            assertEquals(55.0, populatedDiveService.averageDiveDuration())
            assertEquals(55, populatedDiveService.totalUnderwaterTime())
            assertEquals(18.0, populatedDiveService.averageWaterTemperature())
        }
    }
}
