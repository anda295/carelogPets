package co.betafocus.carelog.pets

import platform.Foundation.NSUserDefaults

class IosCareRecordStore : CareRecordStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun loadCareEntries(): List<CareEntry> =
        decodeCareEntries(defaults.stringForKey(KEY_CARE_RECORDS).orEmpty())

    override fun saveCareEntries(entries: List<CareEntry>) {
        defaults.setObject(encodeCareEntries(entries), forKey = KEY_CARE_RECORDS)
    }
}

private const val KEY_CARE_RECORDS = "care_records"
