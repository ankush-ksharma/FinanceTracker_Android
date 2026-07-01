package com.nagp.financetracker.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nagp.financetracker.data.db.entities.UserCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<UserCategoryEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: UserCategoryEntity): Long

    @Update
    suspend fun update(category: UserCategoryEntity)

    @Delete
    suspend fun delete(category: UserCategoryEntity)

    @Query("SELECT * FROM user_categories ORDER BY is_default DESC, name ASC")
    fun getAllCategories(): Flow<List<UserCategoryEntity>>

    @Query("SELECT COUNT(*) FROM user_categories")
    suspend fun count(): Int

    @Query("SELECT * FROM user_categories WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): UserCategoryEntity?
}
