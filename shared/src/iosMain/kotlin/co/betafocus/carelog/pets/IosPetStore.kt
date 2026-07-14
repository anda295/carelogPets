package co.betafocus.carelog.pets

import platform.Foundation.NSUserDefaults

class IosPetStore : PetStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun loadPet(): PetProfile =
        decodePetProfile(defaults.stringForKey(KEY_PET).orEmpty()) ?: defaultPetProfile()

    override fun savePet(pet: PetProfile) {
        defaults.setObject(encodePetProfile(pet), forKey = KEY_PET)
    }
}

private const val KEY_PET = "selected_pet"
