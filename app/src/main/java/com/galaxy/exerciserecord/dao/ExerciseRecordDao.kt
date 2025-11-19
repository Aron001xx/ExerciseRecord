package com.galaxy.exerciserecord.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.galaxy.exerciserecord.model.ExerciseRecord
import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * 训练记录DAO接口
 * 定义对训练记录表的各种操作
 */
@Dao
interface ExerciseRecordDao {
    @Insert
    fun insert(record: ExerciseRecord): Long

    @Update
    fun update(record: ExerciseRecord): Int

    @Delete
    fun delete(record: ExerciseRecord): Int

    @Query("SELECT * FROM exercise_records WHERE id = :id")
    fun getById(id: Long): ExerciseRecord?

    @Query("SELECT * FROM exercise_records WHERE userId = :userId ORDER BY startTime DESC")
    fun getAllByUserId(userId: Long): Flow<List<ExerciseRecord>>

    @Query("SELECT * FROM exercise_records WHERE userId = :userId AND movementTypeId = :movementTypeId ORDER BY startTime DESC")
    fun getByMovementType(userId: Long, movementTypeId: Long): Flow<List<ExerciseRecord>>

    @Query("SELECT * FROM exercise_records WHERE userId = :userId AND startTime >= :startTime AND startTime <= :endTime ORDER BY startTime DESC")
    fun getByDateRange(userId: Long, startTime: Long, endTime: Long): Flow<List<ExerciseRecord>>
    
    @Query("SELECT * FROM exercise_records WHERE startTime >= :startTime AND startTime <= :endTime ORDER BY startTime ASC")
    fun getAllByDateRange(startTime: Long, endTime: Long): List<ExerciseRecord>

    @Query("SELECT COUNT(*) FROM exercise_records WHERE userId = :userId AND DATE(startTime / 1000, 'unixepoch') = DATE(:date / 1000, 'unixepoch')")
    fun getCountByDate(userId: Long, date: Long): Int

    @Query("SELECT SUM(duration) FROM exercise_records WHERE userId = :userId AND startTime >= :startTime AND startTime <= :endTime")
    fun getTotalDurationInRange(userId: Long, startTime: Long, endTime: Long): Long?

    @Query("SELECT SUM(caloriesBurned) FROM exercise_records WHERE userId = :userId AND startTime >= :startTime AND startTime <= :endTime")
    fun getTotalCaloriesInRange(userId: Long, startTime: Long, endTime: Long): Int?
    
    /**
     * 获取所有训练记录
     */
    @Query("SELECT * FROM exercise_records ORDER BY startTime DESC")
    fun getAllSync(): List<ExerciseRecord>
    
    /**
     * 删除所有训练记录
     */
    @Query("DELETE FROM exercise_records")
    fun deleteAll(): Int
}