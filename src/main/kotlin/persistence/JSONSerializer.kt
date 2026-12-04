package persistence

import tools.jackson.databind.ObjectMapper
import java.io.File

/**
 * Implements [Serializer] for reading and writing JSON data.
 *
 * @property file The file used for JSON persistence.
 * @constructor Initializes the JSON serializer with the specified file.
 */
class JSONSerializer(private val file: File) : Serializer {

    private val mapper = ObjectMapper()

    /**
     * Writes an object to a JSON file.
     *
     * @param obj The object to be stored.
     */
    override fun write(obj: Any?) {
        mapper.writeValue(file, obj)
    }

    /**
     * Reads an object from a JSON file.
     *
     * @param T The type of object to read.
     * @param classType The class of the object to read.
     * @return The deserialized object.
     */
    override fun <T> read(classType: Class<T>): T {
        return mapper.readValue(file, classType)
    }
}