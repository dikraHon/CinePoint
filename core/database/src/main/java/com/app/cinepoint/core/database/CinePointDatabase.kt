package com.app.cinepoint.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.app.cinepoint.core.database.converter.StringListConverter
import com.app.cinepoint.core.database.dao.MovieDao
import com.app.cinepoint.core.database.entity.MovieEntity
import com.app.cinepoint.core.database.entity.PaginationStateEntity

@Database(
    entities = [
        MovieEntity::class,
        PaginationStateEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(StringListConverter::class)
abstract class CinePointDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    companion object {
        const val DATABASE_NAME = "cinepoint.db"
    }
}
