package com.gaika.pro.ui.profile

import com.gaika.pro.data.JournalEntry

data class MetricAverage(val labelRes: Int, val value: Float?, val max: Int = 5)

data class ProfileStats(
    val entryCount: Int,
    val mood: Float?,
    val productivity: Float?,
    val selfSatisfaction: Float?,
    val energy: Float?
) {
    companion object {
        fun from(entries: List<JournalEntry>): ProfileStats {
            return ProfileStats(
                entryCount = entries.count { it.hasAnyData() },
                mood = average(entries) { it.mood },
                productivity = average(entries) { it.productivity },
                selfSatisfaction = average(entries) { it.selfSatisfaction },
                energy = average(entries) { it.energy }
            )
        }

        private fun average(entries: List<JournalEntry>, pick: (JournalEntry) -> Int): Float? {
            val values = entries.map(pick).filter { it > 0 }
            if (values.isEmpty()) return null
            return values.average().toFloat()
        }
    }
}

private fun JournalEntry.hasAnyData(): Boolean =
    note.isNotBlank() || mood > 0 || productivity > 0 || selfSatisfaction > 0 || energy > 0
