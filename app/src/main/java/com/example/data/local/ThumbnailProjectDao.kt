package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ThumbnailProjectDao {
    @Query("SELECT * FROM thumbnail_projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<ThumbnailProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ThumbnailProject): Long

    @Delete
    suspend fun deleteProject(project: ThumbnailProject)

    @Query("SELECT * FROM thumbnail_projects WHERE id = :id")
    suspend fun getProjectById(id: Int): ThumbnailProject?
}
