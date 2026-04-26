package com.yuzubaby.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecordTypeTest {

    @Test
    fun fromName_returns_matching_type() {
        assertEquals(RecordType.FEED, RecordType.fromName("FEED"))
        assertEquals(RecordType.BOTTLE, RecordType.fromName("BOTTLE"))
        assertEquals(RecordType.DIAPER, RecordType.fromName("DIAPER"))
        assertEquals(RecordType.SLEEP, RecordType.fromName("SLEEP"))
        assertEquals(RecordType.BATH, RecordType.fromName("BATH"))
        assertEquals(RecordType.PUMP, RecordType.fromName("PUMP"))
        assertEquals(RecordType.MEDICINE, RecordType.fromName("MEDICINE"))
        assertEquals(RecordType.NOTE, RecordType.fromName("NOTE"))
    }

    @Test
    fun fromName_returns_null_for_unknown() {
        assertNull(RecordType.fromName("UNKNOWN"))
        assertNull(RecordType.fromName(""))
    }

    @Test
    fun all_types_have_unique_colors() {
        val colors = RecordType.entries.map { it.colorHex }.toSet()
        assert(colors.size == RecordType.entries.size) { "Each type must have a unique color" }
    }

    @Test
    fun all_types_have_non_zero_color() {
        RecordType.entries.forEach {
            assert(it.colorHex != 0L) { "Type ${it.name} must have a non-zero color" }
        }
    }
}
