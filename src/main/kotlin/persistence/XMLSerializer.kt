package persistence

import tools.jackson.dataformat.xml.XmlMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
 * Implements [Serializer] for reading and writing XML data.
 *
 * @property file The file used for XML persistence.
 * @constructor Initializes the XML serializer with the specified file.
 */
class XMLSerializer(
    private val file: File,
) : Serializer {
    private val mapper =
        XmlMapper
            .builder()
            .addModule(kotlinModule())
            .build()

    /**
     * Writes an object to a formatted XML file.
     *
     * @param obj The object to be stored.
     */
    override fun write(obj: Any?) {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, obj)
    }

    /**
     * Reads an object from an XML file.
     *
     * @param T The type of object to read.
     * @param classType The class of the object to read.
     * @return The deserialized object.
     */
    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)
}
