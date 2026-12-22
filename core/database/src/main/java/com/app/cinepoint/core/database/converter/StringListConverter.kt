package com.app.cinepoint.core.database.converter

import androidx.room.TypeConverter

class StringListConverter {

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        if (value.isEmpty()) return ""
        return value.joinToString(separator = SEPARATOR)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return value.split(SEPARATOR)
    }

    private companion object {
        const val SEPARATOR = "\u001F"
    }
}
