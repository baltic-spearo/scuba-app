package model
import java.time.LocalDate

/**
 * Represents a recorded scuba dive and its details.
 *
 * @property diveId Unique identifier of the dive.
 * @property location Location of the dive.
 * @property diveDate Date of the dive.
 * @property maxDepth Maximum depth in metres.
 * @property duration Dive duration in minutes.
 * @property waterTemperature Water temperature in degrees Celsius.
 * @property visibility Underwater visibility in metres.
 * @property diveType Type of dive.
 * @property notes Additional notes about the dive.
 * @property isArchived Indicates whether the dive is archived.
 */
data class LoggedDive(
    var diveId: Int = 0,
    var location: String = "",
    var diveDate: LocalDate = LocalDate.now(),
    var maxDepth: Double = 0.0,
    var duration: Int = 0,
    var waterTemperature: Double = 0.0,
    var visibility: Int = 0,
    var diveType: String = "",
    var notes: String = "",
    var isArchived: Boolean = false,
)
