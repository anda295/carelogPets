package co.betafocus.carelog.pets

enum class EpisodeStatus {
    ACTIVE,
    CLOSED
}

data class Episode(
    val id: String,
    val title: String,
    val startEpochMinutes: Long,
    val endEpochMinutes: Long?,
    val status: EpisodeStatus,
    val notes: String,
    val createdAtEpochMinutes: Long,
    val updatedAtEpochMinutes: Long
)

interface EpisodeStore {
    fun loadEpisodes(): List<Episode>
    fun saveEpisodes(episodes: List<Episode>)
}

class InMemoryEpisodeStore : EpisodeStore {
    private var episodes = emptyList<Episode>()

    override fun loadEpisodes(): List<Episode> = episodes

    override fun saveEpisodes(episodes: List<Episode>) {
        this.episodes = episodes
    }
}

fun encodeEpisodes(episodes: List<Episode>): String =
    episodes.joinToString("\n") { episode ->
        listOf(
            episode.id,
            episode.title,
            episode.startEpochMinutes.toString(),
            episode.endEpochMinutes?.toString().orEmpty(),
            episode.status.name,
            episode.notes,
            episode.createdAtEpochMinutes.toString(),
            episode.updatedAtEpochMinutes.toString()
        ).joinToString(EPISODE_FIELD_SEPARATOR) { it.escapeEpisodeField() }
    }

fun decodeEpisodes(value: String): List<Episode> =
    value
        .lineSequence()
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val parts = line.split(EPISODE_FIELD_SEPARATOR).map { it.unescapeEpisodeField() }
            if (parts.size != 8) return@mapNotNull null
            Episode(
                id = parts[0],
                title = parts[1],
                startEpochMinutes = parts[2].toLongOrNull() ?: return@mapNotNull null,
                endEpochMinutes = parts[3].takeIf(String::isNotBlank)?.toLongOrNull(),
                status = EpisodeStatus.entries.firstOrNull { it.name == parts[4] } ?: EpisodeStatus.ACTIVE,
                notes = parts[5],
                createdAtEpochMinutes = parts[6].toLongOrNull() ?: return@mapNotNull null,
                updatedAtEpochMinutes = parts[7].toLongOrNull() ?: return@mapNotNull null
            )
        }
        .toList()

private const val EPISODE_FIELD_SEPARATOR = "\u001C"

private fun String.escapeEpisodeField(): String =
    replace("\\", "\\\\")
        .replace("\n", "\\n")
        .replace(EPISODE_FIELD_SEPARATOR, "\\u001C")

private fun String.unescapeEpisodeField(): String {
    val builder = StringBuilder()
    var index = 0
    while (index < length) {
        if (this[index] == '\\' && index + 1 < length) {
            when (this[index + 1]) {
                '\\' -> {
                    builder.append('\\')
                    index += 2
                }
                'n' -> {
                    builder.append('\n')
                    index += 2
                }
                'u' -> {
                    if (substring(index).startsWith("\\u001C")) {
                        builder.append(EPISODE_FIELD_SEPARATOR)
                        index += 6
                    } else {
                        builder.append(this[index])
                        index += 1
                    }
                }
                else -> {
                    builder.append(this[index])
                    index += 1
                }
            }
        } else {
            builder.append(this[index])
            index += 1
        }
    }
    return builder.toString()
}
