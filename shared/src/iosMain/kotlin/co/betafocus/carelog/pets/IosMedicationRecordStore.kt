package co.betafocus.carelog.pets

import platform.Foundation.NSUserDefaults

class IosMedicationRecordStore : MedicationRecordStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun loadMedicationRecords(): List<MedicationRecord> =
        decodeMedicationRecords(defaults.stringForKey(KEY_MEDICATION_RECORDS).orEmpty())

    override fun saveMedicationRecords(records: List<MedicationRecord>) {
        defaults.setObject(encodeMedicationRecords(records), forKey = KEY_MEDICATION_RECORDS)
    }
}

private const val KEY_MEDICATION_RECORDS = "medication_records"
