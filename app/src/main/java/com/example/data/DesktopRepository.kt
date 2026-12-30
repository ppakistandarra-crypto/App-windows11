package com.example.data

import kotlinx.coroutines.flow.Flow

class DesktopRepository(private val db: AppDatabase) {
    private val fileDao = db.virtualFileDao()
    private val bookmarkDao = db.bookmarkDao()
    private val historyDao = db.historyDao()
    private val pinnedDao = db.pinnedItemDao()

    val allActiveFiles: Flow<List<VirtualFileEntity>> = fileDao.getAllActiveFiles()
    val trashedFiles: Flow<List<VirtualFileEntity>> = fileDao.getTrashedFiles()
    val bookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.getAll()
    val history: Flow<List<HistoryEntity>> = historyDao.getRecent()
    val pinnedItems: Flow<List<PinnedItemEntity>> = pinnedDao.getAll()

    fun getFilesInFolder(folder: String): Flow<List<VirtualFileEntity>> =
        fileDao.getFilesInFolder(folder)

    suspend fun getFileById(id: Long): VirtualFileEntity? = fileDao.getById(id)

    suspend fun saveFile(file: VirtualFileEntity): Long = fileDao.insert(file)

    suspend fun updateFile(file: VirtualFileEntity) = fileDao.update(file)

    suspend fun createFolder(parentFolder: String, name: String): Long =
        fileDao.insert(
            VirtualFileEntity(
                parentFolder = parentFolder,
                name = name.trim(),
                isDirectory = true,
                mimeType = "folder",
                originalParent = parentFolder
            )
        )

    suspend fun createTextFile(parentFolder: String, name: String, content: String = ""): Long {
        val cleanName = if (name.endsWith(".txt", ignoreCase = true)) name.trim() else "${name.trim()}.txt"
        return fileDao.insert(
            VirtualFileEntity(
                parentFolder = parentFolder,
                name = cleanName,
                isDirectory = false,
                mimeType = "text/plain",
                textContent = content,
                sizeBytes = content.toByteArray().size.toLong(),
                originalParent = parentFolder
            )
        )
    }

    suspend fun moveToTrash(id: Long) = fileDao.moveToTrash(id)
    suspend fun restoreFromTrash(id: Long) = fileDao.restoreFromTrash(id)
    suspend fun deletePermanently(id: Long) = fileDao.deletePermanently(id)
    suspend fun emptyTrash() = fileDao.emptyTrash()
    suspend fun searchFiles(query: String): List<VirtualFileEntity> = fileDao.search(query)

    suspend fun addBookmark(title: String, url: String) =
        bookmarkDao.insert(BookmarkEntity(title = title.ifBlank { url }, url = url))

    suspend fun removeBookmark(id: Long) = bookmarkDao.deleteById(id)

    suspend fun recordHistory(title: String, url: String) =
        historyDao.insert(HistoryEntity(title = title.ifBlank { url }, url = url))

    suspend fun clearHistory() = historyDao.clearAll()

    suspend fun pinItem(key: String, isAndroidApp: Boolean, label: String, onDesktop: Boolean = false) {
        pinnedDao.insert(
            PinnedItemEntity(
                itemKey = key,
                isAndroidApp = isAndroidApp,
                label = label,
                sortOrder = (System.currentTimeMillis() / 1000L).toInt(),
                onDesktop = onDesktop
            )
        )
    }

    suspend fun unpinItem(key: String) = pinnedDao.deleteByKey(key)

    suspend fun seedDefaultsIfNeeded() {
        if (fileDao.countAll() == 0) {
            val now = System.currentTimeMillis()
            fileDao.insert(
                VirtualFileEntity(
                    parentFolder = "/",
                    name = "المستندات",
                    isDirectory = true,
                    mimeType = "folder",
                    updatedAt = now
                )
            )
            fileDao.insert(
                VirtualFileEntity(
                    parentFolder = "/",
                    name = "الصور",
                    isDirectory = true,
                    mimeType = "folder",
                    updatedAt = now
                )
            )
            fileDao.insert(
                VirtualFileEntity(
                    parentFolder = "/",
                    name = "التنزيلات",
                    isDirectory = true,
                    mimeType = "folder",
                    updatedAt = now
                )
            )
            fileDao.insert(
                VirtualFileEntity(
                    parentFolder = "/",
                    name = "الموسيقى",
                    isDirectory = true,
                    mimeType = "folder",
                    updatedAt = now
                )
            )
            val welcome = "مرحباً بك في نوافذ 11!\n\nيمكنك هنا إنشاء وتعديل وحفظ الملفات النصية، واستعراض صورك وملفاتك الحقيقية من الهاتف عبر مستكشف الملفات، والرسم وحفظ اللوحات في الرسام.\n\nنصيحة: اضغط مطوّلاً على سطح المكتب لفتح قائمة السياق السريعة."
            fileDao.insert(
                VirtualFileEntity(
                    parentFolder = "/المستندات",
                    name = "مرحباً.txt",
                    isDirectory = false,
                    mimeType = "text/plain",
                    textContent = welcome,
                    sizeBytes = welcome.toByteArray().size.toLong(),
                    originalParent = "/المستندات",
                    updatedAt = now
                )
            )
            val notes = "قائمة المهام اليومية:\n- تجربة متصفح Edge\n- تصفح ملفات الهاتف\n- رسم لوحة في الرسام\n- تجربة أوامر الطرفية (help)"
            fileDao.insert(
                VirtualFileEntity(
                    parentFolder = "/المستندات",
                    name = "ملاحظاتي.txt",
                    isDirectory = false,
                    mimeType = "text/plain",
                    textContent = notes,
                    sizeBytes = notes.toByteArray().size.toLong(),
                    originalParent = "/المستندات",
                    updatedAt = now - 60_000
                )
            )
        }
        if (bookmarkDao.countAll() == 0) {
            bookmarkDao.insert(BookmarkEntity(title = "جوجل", url = "https://www.google.com"))
            bookmarkDao.insert(BookmarkEntity(title = "ويكيبيديا", url = "https://ar.wikipedia.org"))
            bookmarkDao.insert(BookmarkEntity(title = "بينج", url = "https://www.bing.com"))
            bookmarkDao.insert(BookmarkEntity(title = "يوتيوب", url = "https://m.youtube.com"))
        }
    }
}
