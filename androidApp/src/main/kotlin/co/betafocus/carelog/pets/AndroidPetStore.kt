package co.betafocus.carelog.pets

import android.content.Context

class AndroidPetStore(context: Context) : PetStore {
    private val preferences = context.getSharedPreferences("carelog_pets", Context.MODE_PRIVATE)

    override fun loadPet(): PetProfile =
        decodePetProfile(preferences.getString(KEY_PET, null).orEmpty()) ?: defaultPetProfile()

    override fun savePet(pet: PetProfile) {
        preferences
            .edit()
            .putString(KEY_PET, encodePetProfile(pet))
            .apply()
    }
}

private const val KEY_PET = "selected_pet"
