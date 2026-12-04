package utils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

private fun readValidatedText(
    prompt: String,
    errorMessage: String,
    validator: (String) -> Boolean,
): String {
    while (true) {
        print(prompt)
        val value = readln().trim()

        if (validator(value)) {
            return value
        }

        println(errorMessage)
    }
}

private fun isValidAlphabeticText(value: String) =
    value.isNotEmpty() &&
        value.all {
            it.isLetter() || it.isWhitespace()
        }

private fun readValidatedDouble(
    prompt: String,
    errorMessage: String,
    validator: (Double) -> Boolean,
): Double {
    while (true) {
        print(prompt)
        val value = readln().trim().toDoubleOrNull()

        if (value != null && value.isFinite() && validator(value)) {
            return value
        }

        println(errorMessage)
    }
}

/**
 * Reads and validates an integer from the console.
 *
 * @param prompt The message displayed to the user.
 * @return A valid integer.
 */
fun readNextInt(prompt: String = ""): Int {
    while (true) {
        print(prompt)

        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid integer.")
    }
}

/**
 * Reads an integer greater than or equal to the specified minimum.
 *
 * @param prompt The message displayed to the user.
 * @param minimum The minimum accepted value.
 * @return A valid integer meeting the minimum requirement.
 */
fun readNextPositiveInt(
    prompt: String = "",
    minimum: Int = 0,
): Int {
    while (true) {
        val value = readNextInt(prompt)

        if (value >= minimum) {
            return value
        }

        println("Please enter a number of $minimum or greater.")
    }
}

/**
 * Reads a valid date in DD/MM/YYYY format that is not in the future.
 *
 * @param prompt The message displayed to the user.
 * @return A valid [LocalDate].
 */
fun readNextDate(prompt: String = ""): LocalDate {
    val formatter =
        DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT)

    while (true) {
        print(prompt)

        val dob =
            try {
                LocalDate.parse(readln(), formatter)
            } catch (_: Exception) {
                null
            }

        if (dob != null && !dob.isAfter(LocalDate.now())) {
            return dob
        }

        println("Please enter a valid date.")
    }
}

/**
 * Reads a non-empty name containing only letters and whitespace.
 *
 * @param prompt The message displayed to the user.
 * @return A valid name.
 */
fun readNextName(prompt: String = "") =
    readValidatedText(prompt, "Please enter a valid name.") {
        isValidAlphabeticText(it)
    }

/**
 * Reads an email address and validates its format.
 *
 * @param prompt The message displayed to the user.
 * @return An email address matching the required format.
 */
fun readNextEmail(prompt: String = "") =
    readValidatedText(prompt, "Please enter a valid email address.") {
        it.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
    }

/**
 * Reads a non-empty certification containing only letters and whitespace.
 *
 * @param prompt The message displayed to the user.
 * @return A valid certification name.
 */
fun readNextCertification(prompt: String = "") =
    readValidatedText(prompt, "Please enter a valid certification.") {
        isValidAlphabeticText(it)
    }

/**
 * Reads text that cannot be empty or blank.
 *
 * @param prompt The message displayed to the user.
 * @return A non-empty string.
 */
fun readNextRequiredText(prompt: String = "") =
    readValidatedText(prompt, "This field cannot be empty.") {
        it.isNotEmpty()
    }

/**
 * Reads a finite decimal number greater than zero.
 *
 * @param prompt The message displayed to the user.
 * @return A valid positive decimal number.
 */
fun readNextPositiveDouble(prompt: String = "") =
    readValidatedDouble(
        prompt,
        "Please enter a valid number greater than 0.",
    ) {
        it > 0
    }

/**
 * Reads a water temperature between -2 and 50 degrees Celsius inclusive.
 *
 * @param prompt The message displayed to the user.
 * @return A valid water temperature.
 */
fun readNextWaterTemperature(prompt: String = "") =
    readValidatedDouble(
        prompt,
        "Please enter a temperature between -2 and 50°C.",
    ) {
        it in -2.0..50.0
    }
