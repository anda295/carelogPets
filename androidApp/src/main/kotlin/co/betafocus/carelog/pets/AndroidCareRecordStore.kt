package co.betafocus.carelog.pets

import android.content.Context

class AndroidCareRecordStore(context: Context) : CareRecordStore {
    private val preferences = context.getSharedPreferences("carelog_pets", Context.MODE_PRIVATE)

    override fun loadCareEntries(): List<CareEntry> =
        decodeCareEntries(preferences.getString(KEY_CARE_RECORDS, null).orEmpty())

    override fun saveCareEntries(entries: List<CareEntry>) {
        preferences
            .edit()
            .putString(KEY_CARE_RECORDS, encodeCareEntries(entries))
            .apply()
    }
}

private const val KEY_CARE_RECORDS = "care_records"
