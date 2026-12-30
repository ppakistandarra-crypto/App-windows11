package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VirtualFileDao {
    @Query("SELECT * FROM virtual_files WHERE isTrashed = 0 AND parentFolder = :folder ORDER BY isDirectory DESC, name ASC")
    fun getFilesInFolder(folder: String): Flow<List<VirtualFileEntity>>

    @Query("SELECT * FROM virtual_files WHERE isTrashed = 0 ORDER BY updatedAt DESC")
    fun getAllActiveFiles(): Flow<List<VirtualFileEntity>>

    @Query("SELECT * FROM virtual_files WHERE isTrashed = 1 ORDER BY updatedAt DESC")
    fun getTrashedFiles(): Flow<List<VirtualFileEntity>>

    @Query("SELECT * FROM virtual_files WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): VirtualFileEntity?

    @Query("SELECT COUNT(*) FROM virtual_files")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(file: VirtualFileEntity): Long

    @Update
    suspend fun update(file: VirtualFileEntity)

    @Query("UPDATE virtual_files SET isTrashed = 1, originalParent = parentFolder, updatedAt = :ts WHERE id = :id")
    suspend fun moveToTrash(id: Long, ts: Long = System.currentTimeMillis())

    @Query("UPDATE virtual_files SET isTrashed = 0, parentFolder = originalParent, updatedAt = :ts WHERE id = :id")
    suspend fun restoreFromTrash(id: Long, ts: Long = System.currentTimeMillis())

    @Query("DELETE FROM virtual_files WHERE id = :id")
    suspend fun deletePermanently(id: Long)

    @Query("DELETE FROM virtual_files WHERE isTrashed = 1")
    suspend fun emptyTrash()

    @Query("SELECT * FROM virtual_files WHERE isTrashed = 0 AND name LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    suspend fun search(query: String): List<VirtualFileEntity>
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM browser_bookmarks ORDER BY createdAt DESC")
    fun getAll(): Flow<List<BookmarkEntity>>

    @Query("SELECT COUNT(*) FROM browser_bookmarks")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM browser_bookmarks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM browser_history ORDER BY visitedAt DESC LIMIT 80")
    fun getRecent(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: HistoryEntity)

    @Query("DELETE FROM browser_history")
    suspend fun clearAll()
}

@Dao
interface PinnedItemDao {
    @Query("SELECT * FROM pinned_items ORDER BY sortOrder ASC")
    fun getAll(): Flow<List<PinnedItemEntity>>

    @Query("SELECT COUNT(*) FROM pinned_items")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PinnedItemEntity)

    @Query("DELETE FROM pinned_items WHERE itemKey = :key")
    suspend fun deleteByKey(key: String)
}
