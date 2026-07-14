package co.betafocus.carelog.pets

import android.content.Context

class AndroidMedicationRecordStore(context: Context) : MedicationRecordStore {
    private val preferences = context.getSharedPreferences("carelog_pets", Context.MODE_PRIVATE)

    override fun loadMedicationRecords(): List<MedicationRecord> =
        decodeMedicationRecords(preferences.getString(KEY_MEDICATION_RECORDS, null).orEmpty())

    override fun saveMedicationRecords(records: List<MedicationRecord>) {
        preferences
            .edit()
            .putString(KEY_MEDICATION_RECORDS, encodeMedicationRecords(records))
            .apply()
    }
}

private const val KEY_MEDICATION_RECORDS = "medication_records"
