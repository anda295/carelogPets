package co.betafocus.carelog.pets

private val monthNumbers = mapOf(
    "January" to 1,
    "February" to 2,
    "March" to 3,
    "April" to 4,
    "May" to 5,
    "June" to 6,
    "July" to 7,
    "August" to 8,
    "September" to 9,
    "October" to 10,
    "November" to 11,
    "December" to 12
)

private val monthLabels = listOf(
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December"
)

data class DateTimeParts(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int
)

data class TimeParts(
    val hour: Int,
    val minute: Int
)

fun parseDisplayTimeLabel(label: String): TimeParts? {
    val parts = label.trim().split(":")
    if (parts.size != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return TimeParts(hour, minute)
}

fun formatDisplayTimeLabel(hour: Int, minute: Int): String =
    "${hour.pad2()}:${minute.pad2()}"

fun parseDisplayDateTimeLabel(label: String): Long? {
    if (label.isBlank()) return null
    val parts = label.split(",").map(String::trim)
    if (parts.size < 3) return null

    val dateParts = parts[0].split(" ")
    if (dateParts.size != 2) return null
    val month = monthNumbers[dateParts[0]] ?: return null
    val day = dateParts[1].toIntOrNull() ?: return null
    val year = parts[1].toIntOrNull() ?: return null
    val timeParts = parts[2].split(":")
    if (timeParts.size != 2) return null
    val hour = timeParts[0].toIntOrNull() ?: return null
    val minute = timeParts[1].toIntOrNull() ?: return null

    val epochDay = toEpochDay(year, month, day)
    return epochDay * MINUTES_PER_DAY + hour * 60L + minute
}

fun parseDisplayDateLabel(label: String): Long? {
    if (label.isBlank()) return null
    val parts = label.split(",").map(String::trim)
    if (parts.size != 2) return null

    val dateParts = parts[0].split(" ").filter(String::isNotBlank)
    if (dateParts.size != 2) return null
    val month = monthLabels.indexOfFirst {
        it.equals(dateParts[0], ignoreCase = true) ||
            it.take(3).equals(dateParts[0].take(3), ignoreCase = true)
    } + 1
    val day = dateParts[1].toIntOrNull() ?: return null
    val year = parts[1].toIntOrNull() ?: return null
    if (month !in 1..12 || day !in 1..daysInMonth(year, month)) return null

    return toEpochMinutes(DateTimeParts(year, month, day, hour = 0, minute = 0))
}

fun formatDisplayDateTimeLabel(epochMinutes: Long): String {
    val epochDay = floorDiv(epochMinutes, MINUTES_PER_DAY)
    val minuteOfDay = floorMod(epochMinutes, MINUTES_PER_DAY).toInt()
    val (year, month, day) = fromEpochDay(epochDay)
    val hour = minuteOfDay / 60
    val minute = minuteOfDay % 60
    return "${monthLabels[month - 1]} $day, $year, ${hour.pad2()}:${minute.pad2()}"
}

fun formatDisplayDateLabel(epochMinutes: Long): String {
    val (year, month, day) = fromEpochDay(floorDiv(epochMinutes, MINUTES_PER_DAY))
    return "${monthLabels[month - 1]} $day, $year"
}

fun formatShortDisplayDateLabel(epochMinutes: Long): String {
    val (_, month, day) = fromEpochDay(floorDiv(epochMinutes, MINUTES_PER_DAY))
    return "$day ${monthLabels[month - 1].take(3)}"
}

fun formatDisplayTimeLabel(epochMinutes: Long): String {
    val minuteOfDay = floorMod(epochMinutes, MINUTES_PER_DAY).toInt()
    val hour = minuteOfDay / 60
    val minute = minuteOfDay % 60
    return "${hour.pad2()}:${minute.pad2()}"
}

fun epochDay(epochMinutes: Long): Long = floorDiv(epochMinutes, MINUTES_PER_DAY)

fun monthLabel(month: Int): String = monthLabels[month - 1]

fun dateTimeParts(epochMinutes: Long): DateTimeParts {
    val epochDay = floorDiv(epochMinutes, MINUTES_PER_DAY)
    val minuteOfDay = floorMod(epochMinutes, MINUTES_PER_DAY).toInt()
    val (year, month, day) = fromEpochDay(epochDay)
    val hour = minuteOfDay / 60
    val minute = minuteOfDay % 60
    return DateTimeParts(year, month, day, hour, minute)
}

fun toEpochMinutes(parts: DateTimeParts): Long =
    toEpochDay(parts.year, parts.month, parts.day) * MINUTES_PER_DAY + parts.hour * 60L + parts.minute

fun daysInMonth(year: Int, month: Int): Int =
    when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

fun firstDayOfWeekIndex(year: Int, month: Int): Int {
    val startEpochDay = toEpochDay(year, month, 1)
    return floorMod(startEpochDay + 3, 7).toInt()
}

private fun Int.pad2(): String = toString().padStart(2, '0')

private fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

private fun floorDiv(value: Long, divisor: Long): Long {
    val quotient = value / divisor
    val remainder = value % divisor
    return if (remainder != 0L && (value xor divisor) < 0) quotient - 1 else quotient
}

private fun floorMod(value: Long, divisor: Long): Long = value - floorDiv(value, divisor) * divisor

private fun toEpochDay(year: Int, month: Int, day: Int): Long {
    var y = year.toLong()
    var m = month.toLong()
    y -= if (m <= 2) 1 else 0
    val era = if (y >= 0) y / 400 else (y - 399) / 400
    val yoe = y - era * 400
    m = m + if (m > 2) -3 else 9
    val doy = (153 * m + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}

private fun fromEpochDay(epochDay: Long): Triple<Int, Int, Int> {
    var zeroDay = epochDay + 719468
    val era = if (zeroDay >= 0) zeroDay / 146097 else (zeroDay - 146096) / 146097
    val doe = zeroDay - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    var year = (yoe + era * 400).toInt()
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val day = (doy - (153 * mp + 2) / 5 + 1).toInt()
    val month = (mp + if (mp < 10) 3 else -9).toInt()
    year += if (month <= 2) 1 else 0
    return Triple(year, month, day)
}

private const val MINUTES_PER_DAY = 24L * 60L
