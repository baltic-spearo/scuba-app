package model

/**
 * Represents a many-to-many relationship between a diver and a logged dive.
 *
 * @property diverId The ID of the associated diver.
 * @property diveId The ID of the associated dive.
 */
data class DiverDive(
    var diverId: Int = 0,
    var diveId: Int = 0,
)
