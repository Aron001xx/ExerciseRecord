package com.galaxy.exerciserecord.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.galaxy.exerciserecord.model.ExerciseSet
import kotlinx.coroutines.flow.Flow

/**
 * 训练组数DAO接口
 * 定义对训练组数表的各种操作
 */
@Dao
interface ExerciseSetDao {
    @Insert
    fun insert(set: ExerciseSet): Long

    @Insert
    fun insertAll(sets: List<ExerciseSet>): List<Long>

    @Update
    fun update(set: ExerciseSet): Int

    @Delete
    fun delete(set: ExerciseSet): Int

    @Query("SELECT * FROM exercise_sets WHERE id = :id")
    fun getById(id: Long): ExerciseSet?

    @Query("SELECT * FROM exercise_sets WHERE exerciseRecordId = :exerciseRecordId ORDER BY setNumber ASC")
    fun getByExerciseRecordId(exerciseRecordId: Long): Flow<List<ExerciseSet>>

    @Query("SELECT * FROM exercise_sets WHERE exerciseRecordId = :exerciseRecordId ORDER BY setNumber ASC")
    fun getByExerciseRecordIdSync(exerciseRecordId: Long): List<ExerciseSet>

    @Query("DELETE FROM exercise_sets WHERE exerciseRecordId = :exerciseRecordId")
    fun deleteByExerciseRecordId(exerciseRecordId: Long): Int

    @Query("SELECT COUNT(*) FROM exercise_sets WHERE exerciseRecordId = :exerciseRecordId")
    fun getCountByExerciseRecordId(exerciseRecordId: Long): Int
    
    /**
     * 删除所有训练组数
     */
    @Query("DELETE FROM exercise_sets")
    fun deleteAll(): Int
}