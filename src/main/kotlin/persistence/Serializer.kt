package persistence

/**
 * Defines the contract for reading and writing data
 * using different persistence formats.
 */
interface Serializer {

    /**
     * Writes an object to persistent storage.
     *
     * @param obj The object to be stored.
     */
    fun write(obj: Any?)

    /**
     * Reads an object from persistent storage.
     *
     * @param T The type of object to read.
     * @param classType The class of the object to read.
     * @return The deserialized object.
     */
    fun <T> read(classType: Class<T>): T

}