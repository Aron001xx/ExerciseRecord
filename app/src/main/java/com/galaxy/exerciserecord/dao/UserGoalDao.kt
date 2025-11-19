package com.galaxy.exerciserecord.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.galaxy.exerciserecord.model.UserGoal
import kotlinx.coroutines.flow.Flow

/**
 * 用户目标DAO接口
 * 定义对用户目标表的各种操作
 */
@Dao
interface UserGoalDao {
    @Insert
    fun insert(goal: UserGoal): Long

    @Update
    fun update(goal: UserGoal): Int

    @Query("SELECT * FROM user_goals WHERE id = :id")
    fun getById(id: Long): UserGoal?

    @Query("SELECT * FROM user_goals WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllByUserId(userId: Long): Flow<List<UserGoal>>

    @Query("SELECT * FROM user_goals WHERE userId = :userId AND isCompleted = 0 AND :currentTime BETWEEN startTime AND endTime ORDER BY createdAt DESC")
    fun getActiveGoalsByUserId(userId: Long, currentTime: Long): Flow<List<UserGoal>>

    @Query("SELECT * FROM user_goals WHERE userId = :userId AND isCompleted = 1 ORDER BY createdAt DESC")
    fun getCompletedGoalsByUserId(userId: Long): Flow<List<UserGoal>>

    @Query("SELECT * FROM user_goals WHERE userId = :userId AND isCompleted = 0 AND :currentTime > endTime ORDER BY createdAt DESC")
    fun getExpiredGoalsByUserId(userId: Long, currentTime: Long): Flow<List<UserGoal>>

    @Query("SELECT * FROM user_goals WHERE userId = :userId AND goalType = :goalType AND isCompleted = 0 ORDER BY createdAt DESC")
    fun getActiveGoalsByType(userId: Long, goalType: String): Flow<List<UserGoal>>

    @Query("DELETE FROM user_goals WHERE id = :id")
    fun deleteById(id: Long): Int

    @Query("UPDATE user_goals SET currentValue = :currentValue, isCompleted = :isCompleted, updatedAt = :updatedAt WHERE id = :id")
    fun updateProgress(id: Long, currentValue: Double, isCompleted: Boolean, updatedAt: Long): Int

    @Query("SELECT COUNT(*) FROM user_goals WHERE userId = :userId AND isCompleted = 1 AND createdAt >= :startDate AND createdAt <= :endDate")
    fun getCompletedGoalsCountByDateRange(userId: Long, startDate: Long, endDate: Long): Int
}