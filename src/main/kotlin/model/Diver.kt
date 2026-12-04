package model
import java.time.LocalDate

/**
 * Represents a diver registered in the scuba dive log.
 *
 * @property diverId Unique identifier of the diver.
 * @property fullName Full name of the diver.
 * @property dob Date of birth of the diver.
 * @property email Email address of the diver.
 * @property certification Diving certification level.
 * @property previousDives Number of previous dives completed.
 */
data class Diver(
    var diverId: Int = 0,
    var fullName: String = "",
    var dob: LocalDate = LocalDate.now(),
    var email: String = "",
    var certification: String = "",
    var previousDives: Int = 0,
)
