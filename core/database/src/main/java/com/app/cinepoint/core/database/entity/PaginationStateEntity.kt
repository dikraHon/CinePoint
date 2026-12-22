package com.app.cinepoint.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pagination_state")
data class PaginationStateEntity(
    @PrimaryKey
    val key: String,
    @ColumnInfo(name = "next_cursor")
    val nextCursor: String?,
    @ColumnInfo(name = "prev_cursor")
    val prevCursor: String?,
    @ColumnInfo(name = "has_next")
    val hasNext: Boolean,
    @ColumnInfo(name = "has_prev")
    val hasPrev: Boolean,
    val limit: Int,
    val total: Int?,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)
