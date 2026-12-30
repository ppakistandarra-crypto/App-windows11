package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "virtual_files")
data class VirtualFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentFolder: String, // e.g., "/", "/Documents", "/Pictures", "/Downloads", "/Desktop"
    val name: String,
    val isDirectory: Boolean,
    val mimeType: String, // "folder", "text/plain", "image/png", "external/uri"
    val textContent: String = "",
    val externalUri: String? = null, // content:// or local file path
    val sizeBytes: Long = 0L,
    val isTrashed: Boolean = false,
    val originalParent: String = "/",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "browser_bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "browser_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pinned_items")
data class PinnedItemEntity(
    @PrimaryKey val itemKey: String, // "builtin:edge" or "android:com.pkg"
    val isAndroidApp: Boolean,
    val label: String,
    val sortOrder: Int = 0,
    val onDesktop: Boolean = false
)
