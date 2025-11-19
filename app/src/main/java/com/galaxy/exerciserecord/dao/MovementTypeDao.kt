package com.galaxy.exerciserecord.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.galaxy.exerciserecord.model.MovementType
import kotlinx.coroutines.flow.Flow

/**
 * 运动类型DAO接口
 * 定义对运动类型表的各种操作
 */
@Dao
interface MovementTypeDao {
    @Insert
    fun insert(movementType: MovementType): Long

    @Update
    fun update(movementType: MovementType): Int

    @Query("SELECT * FROM movement_types WHERE id = :id")
    fun getById(id: Long): MovementType?

    @Query("SELECT * FROM movement_types ORDER BY category, name")
    fun getAll(): Flow<List<MovementType>>

    @Query("SELECT * FROM movement_types WHERE isSystem = 1 ORDER BY category, name")
    fun getSystemTypes(): List<MovementType>

    @Query("SELECT * FROM movement_types WHERE category = :category ORDER BY name")
    fun getByCategory(category: String): List<MovementType>

    @Query("DELETE FROM movement_types WHERE id = :id")
    fun deleteById(id: Long): Int

    @Query("SELECT DISTINCT category FROM movement_types ORDER BY category")
    fun getAllCategories(): List<String>
    
    /**
     * 获取所有运动类型（同步版本）
     */
    @Query("SELECT * FROM movement_types ORDER BY category, name")
    fun getAllSync(): List<MovementType>
    
    /**
     * 删除所有运动类型
     */
    @Query("DELETE FROM movement_types")
    fun deleteAll(): Int
}