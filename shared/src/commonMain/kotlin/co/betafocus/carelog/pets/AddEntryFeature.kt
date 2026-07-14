package co.betafocus.carelog.pets

data class AddEntryViewState(
    val pet: HomePetUi?,
    val entryTypes: List<EntryTypeUi>,
    val showTip: Boolean = true
)

enum class EntryType {
    MEDICATION,
    SYMPTOM,
    APPETITE,
    STOOL,
    VOMIT,
    ACTIVITY,
    WEIGHT,
    TEMPERATURE,
    NOTE
}

enum class EntryIcon {
    MEDICATION,
    SYMPTOM,
    APPETITE,
    STOOL,
    VOMIT,
    ACTIVITY,
    WEIGHT,
    TEMPERATURE,
    NOTE
}

enum class EntryAccent {
    PURPLE,
    GREEN,
    BROWN,
    PINK,
    BLUE,
    INDIGO,
    ORANGE
}

data class EntryTypeUi(
    val type: EntryType,
    val title: String,
    val subtitle: String,
    val icon: EntryIcon,
    val accent: EntryAccent
)

fun buildAddEntryViewState(petProfile: PetProfile?): AddEntryViewState =
    AddEntryViewState(
        pet = petProfile?.takeIf { it.name.isNotBlank() }?.let {
            HomePetUi(
                name = it.name,
                subtitle = "${it.breed.ifBlank { it.species.displayLabel() }} • ${it.ageLabel()}",
                weightLabel = it.weightLabel(),
                photoPath = it.photoPath
            )
        },
        entryTypes = listOf(
            EntryTypeUi(EntryType.MEDICATION, "Medication", "Record a dose given", EntryIcon.MEDICATION, EntryAccent.PURPLE),
            EntryTypeUi(EntryType.SYMPTOM, "Symptom", "Add a symptom or sign", EntryIcon.SYMPTOM, EntryAccent.GREEN),
            EntryTypeUi(EntryType.APPETITE, "Appetite", "Log appetite level", EntryIcon.APPETITE, EntryAccent.GREEN),
            EntryTypeUi(EntryType.STOOL, "Stool", "Record stool information", EntryIcon.STOOL, EntryAccent.BROWN),
            EntryTypeUi(EntryType.VOMIT, "Vomiting", "Log vomiting episode", EntryIcon.VOMIT, EntryAccent.PINK),
            EntryTypeUi(EntryType.ACTIVITY, "Activity", "Log activity level", EntryIcon.ACTIVITY, EntryAccent.BLUE),
            EntryTypeUi(EntryType.WEIGHT, "Weight", "Record weight measurement", EntryIcon.WEIGHT, EntryAccent.INDIGO),
            EntryTypeUi(EntryType.TEMPERATURE, "Temperature", "Record body temperature", EntryIcon.TEMPERATURE, EntryAccent.ORANGE),
            EntryTypeUi(EntryType.NOTE, "Note", "Add a note or observation", EntryIcon.NOTE, EntryAccent.ORANGE)
        )
    )
