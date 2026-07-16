package co.betafocus.carelog.pets

import kotlin.time.Clock

enum class PetSpecies {
    DOG,
    CAT
}

enum class PetSex {
    MALE,
    FEMALE,
    UNKNOWN
}

enum class WeightUnit {
    KG,
    LB
}

data class PetProfile(
    val id: String,
    val name: String,
    val species: PetSpecies,
    val breed: String,
    val birthDate: String,
    val sex: PetSex,
    val currentWeight: Double?,
    val weightUnit: WeightUnit,
    val isSterilized: Boolean?,
    val allergies: String,
    val notes: String,
    val photoPath: String,
    val createdAt: String,
    val updatedAt: String
)

data class PetStats(
    val episodesCount: Int,
    val entriesCount: Int,
    val medicationCount: Int,
    val historyDays: Int
)

interface PetStore {
    fun loadPet(): PetProfile
    fun savePet(pet: PetProfile)
}

class InMemoryPetStore : PetStore {
    private var pet = defaultPetProfile()

    override fun loadPet(): PetProfile = pet

    override fun savePet(pet: PetProfile) {
        this.pet = pet
    }
}

fun defaultPetProfile() = PetProfile(
    id = "pet-luna",
    name = "Luna",
    species = PetSpecies.DOG,
    breed = "Golden Retriever",
    birthDate = "May 12, 2023",
    sex = PetSex.FEMALE,
    currentWeight = 24.2,
    weightUnit = WeightUnit.KG,
    isSterilized = true,
    allergies = "Chicken, dairy",
    notes = "Friendly, energetic, loves water.",
    photoPath = "",
    createdAt = "2026-01-01T10:00:00Z",
    updatedAt = "2026-07-06T10:00:00Z"
)

fun emptyPetProfile() = PetProfile(
    id = generateLocalRecordId("pet"),
    name = "",
    species = PetSpecies.DOG,
    breed = "",
    birthDate = "",
    sex = PetSex.UNKNOWN,
    currentWeight = null,
    weightUnit = WeightUnit.KG,
    isSterilized = null,
    allergies = "",
    notes = "",
    photoPath = "",
    createdAt = Clock.System.now().toString(),
    updatedAt = Clock.System.now().toString()
)

fun encodePetProfile(pet: PetProfile): String =
    listOf(
        pet.id,
        pet.name,
        pet.species.name,
        pet.breed,
        pet.birthDate,
        pet.sex.name,
        pet.currentWeight?.toString().orEmpty(),
        pet.weightUnit.name,
        pet.isSterilized?.toString().orEmpty(),
        pet.allergies,
        pet.notes,
        pet.photoPath,
        pet.createdAt,
        pet.updatedAt
    ).joinToString(PET_FIELD_SEPARATOR) { it.escapePetField() }

fun decodePetProfile(value: String): PetProfile? {
    if (value.isBlank()) return null
    val parts = value.split(PET_FIELD_SEPARATOR).map { it.unescapePetField() }
    if (parts.size != 14) return null
    return PetProfile(
        id = parts[0],
        name = parts[1],
        species = PetSpecies.entries.firstOrNull { it.name == parts[2] } ?: PetSpecies.DOG,
        breed = parts[3],
        birthDate = parts[4],
        sex = PetSex.entries.firstOrNull { it.name == parts[5] } ?: PetSex.UNKNOWN,
        currentWeight = parts[6].toDoubleOrNull(),
        weightUnit = WeightUnit.entries.firstOrNull { it.name == parts[7] } ?: WeightUnit.KG,
        isSterilized = parts[8].takeIf(String::isNotBlank)?.toBooleanStrictOrNull(),
        allergies = parts[9],
        notes = parts[10],
        photoPath = parts[11],
        createdAt = parts[12],
        updatedAt = parts[13]
    )
}

fun calculatePetStats(
    careRecords: List<CareRecord>,
    episodes: List<Episode>
): PetStats {
    val entryDates = careRecords.mapTo(mutableSetOf()) { epochDay(it.occurredAtEpochMinutes) }
    return PetStats(
        episodesCount = episodes.size,
        entriesCount = careRecords.size,
        medicationCount = careRecords.count { it.type == CareRecordType.Medication },
        historyDays = entryDates.size
    )
}

private const val PET_FIELD_SEPARATOR = "\u001D"

private fun String.escapePetField(): String =
    replace("\\", "\\\\")
        .replace("\n", "\\n")
        .replace(PET_FIELD_SEPARATOR, "\\u001D")

private fun String.unescapePetField(): String {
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
                    if (substring(index).startsWith("\\u001D")) {
                        builder.append(PET_FIELD_SEPARATOR)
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
