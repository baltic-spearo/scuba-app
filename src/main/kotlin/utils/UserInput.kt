package utils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

private fun readValidatedText(prompt: String, errorMessage: String, validator: (String) -> Boolean): String {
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
    value.isNotEmpty() && value.all {
        it.isLetter() || it.isWhitespace()
    }

private fun readValidatedDouble(prompt: String, errorMessage: String, validator: (Double) -> Boolean): Double {
    while (true) {
        print(prompt)
        val value = readln().trim().toDoubleOrNull()

        if (value != null && value.isFinite() && validator(value)) {
            return value
        }

        println(errorMessage)
    }
}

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

fun readNextPositiveInt(prompt: String = "", minimum:Int = 0): Int {
    while (true) {
        val value = readNextInt(prompt)

        if (value >= minimum) {
            return value
        }

        println("Please enter a number of $minimum or greater.")
    }
}

fun readNextDate(prompt: String = ""): LocalDate {
    val formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT)

    while (true) {
        print(prompt)

        val dob = try {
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

fun readNextName(prompt: String = "") =
    readValidatedText(prompt, "Please enter a valid name.") {
        isValidAlphabeticText(it)
    }

fun readNextEmail(prompt: String = "") =
    readValidatedText(prompt, "Please enter a valid email address.") {
        it.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
}

fun readNextCertification(prompt: String = "") =
    readValidatedText(prompt, "Please enter a valid certification.") {
        isValidAlphabeticText(it)
    }

fun readNextRequiredText(prompt: String = "") =
    readValidatedText(prompt, "This field cannot be empty.") {
        it.isNotEmpty()
    }

fun readNextPositiveDouble(prompt: String = "") =
    readValidatedDouble(
        prompt,
        "Please enter a valid number greater than 0."
    ) {
        it > 0
    }

fun readNextWaterTemperature(prompt: String = "") =
    readValidatedDouble(
        prompt,
        "Please enter a temperature between -2 and 50°C."
    ) {
        it in -2.0..50.0
    }