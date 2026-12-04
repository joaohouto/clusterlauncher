package com.joaohouto.clusterlauncher.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.joaohouto.clusterlauncher.data.model.Folder

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey
    val path: String,
    val name: String,
    val trackCount: Int,
    val lastModified: Long = System.currentTimeMillis(),
    val coverPath: String? = null
) {
    fun toDomain(): Folder = Folder(
        path = path,
        name = name,
        trackCount = trackCount,
        coverPath = coverPath
    )
}
