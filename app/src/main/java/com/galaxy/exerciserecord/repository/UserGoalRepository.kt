package com.galaxy.exerciserecord.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.galaxy.exerciserecord.dao.ExerciseRecordDao
import com.galaxy.exerciserecord.dao.UserGoalDao
import com.galaxy.exerciserecord.model.ExerciseRecord
import com.galaxy.exerciserecord.model.UserGoal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户目标仓库类
 * 处理用户目标相关的业务逻辑
 */
@Singleton
class UserGoalRepository @Inject constructor(
    private val userGoalDao: UserGoalDao,
    private val exerciseRecordDao: ExerciseRecordDao
) {
    
    // 获取所有目标（按创建时间倒序）
    fun getAllGoals(userId: Long = 1L) = userGoalDao.getAllByUserId(userId)
    
    // 获取活跃目标（当前时间在目标时间范围内且未完成）
    fun getActiveGoals(userId: Long = 1L) = userGoalDao.getActiveGoalsByUserId(userId, System.currentTimeMillis())
    
    // 获取已完成目标
    fun getCompletedGoals(userId: Long = 1L) = userGoalDao.getCompletedGoalsByUserId(userId)
    
    // 获取过期目标
    fun getExpiredGoals(userId: Long = 1L) = userGoalDao.getExpiredGoalsByUserId(userId, System.currentTimeMillis())
    
    // 根据ID获取目标
    suspend fun getGoalById(id: Long) = userGoalDao.getById(id)
    
    // 插入新目标
    suspend fun insertGoal(goal: UserGoal): Long {
        return userGoalDao.insert(goal)
    }
    
    // 更新目标
    suspend fun updateGoal(goal: UserGoal) {
        userGoalDao.update(goal)
    }
    
    // 删除目标
    suspend fun deleteGoal(id: Long) {
        userGoalDao.deleteById(id)
    }
    
    // 创建新的每日目标
    suspend fun createDailyGoal(targetValue: Double, targetUnit: String): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        val endTime = calendar.timeInMillis
        
        val goal = UserGoal(
            userId = 1,
            goalType = UserGoal.TYPE_DAILY_ACTIVITY,
            targetValue = targetValue,
            targetUnit = targetUnit,
            startTime = startTime,
            endTime = endTime
        )
        
        return userGoalDao.insert(goal)
    }
    
    // 创建新的每周目标
    suspend fun createWeeklyGoal(targetValue: Double, targetUnit: String): Long {
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val diff = (Calendar.MONDAY - dayOfWeek + 7) % 7
        calendar.add(Calendar.DAY_OF_YEAR, diff)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_YEAR, 6)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTime = calendar.timeInMillis
        
        val goal = UserGoal(
            userId = 1,
            goalType = UserGoal.TYPE_WEEKLY_ACTIVITY,
            targetValue = targetValue,
            targetUnit = targetUnit,
            startTime = startTime,
            endTime = endTime
        )
        
        return userGoalDao.insert(goal)
    }
    
    // 创建新的月度目标
    suspend fun createMonthlyGoal(targetValue: Double, targetUnit: String): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        
        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        val endTime = calendar.timeInMillis
        
        val goal = UserGoal(
            userId = 1,
            goalType = UserGoal.TYPE_MONTHLY_ACTIVITY,
            targetValue = targetValue,
            targetUnit = targetUnit,
            startTime = startTime,
            endTime = endTime
        )
        
        return userGoalDao.insert(goal)
    }
    
    // 更新所有活跃目标的进度
    suspend fun updateAllGoalsProgress() {
        val activeGoals = withContext(Dispatchers.IO) {
            userGoalDao.getActiveGoalsByUserId(1, System.currentTimeMillis()).first()
        }
        
        for (goal in activeGoals) {
            updateGoalProgress(goal)
        }
    }
    
    // 更新单个目标的进度
    private suspend fun updateGoalProgress(goal: UserGoal) {
        val records = exerciseRecordDao.getAllByDateRange(goal.startTime, goal.endTime)
        var currentValue: Double = 0.0
        
        when (goal.goalType) {
            UserGoal.TYPE_CALORIES -> {
                // 卡路里消耗目标
                currentValue = records.sumOf { (it.caloriesBurned ?: 0).toDouble() }
            }
            UserGoal.TYPE_DURATION -> {
                // 运动时长目标（转换为分钟）
                currentValue = records.sumOf { (it.duration ?: 0).toDouble() / 60000 }
            }
            UserGoal.TYPE_FREQUENCY -> {
                // 运动频率目标（记录次数）
                currentValue = records.size.toDouble()
            }
            UserGoal.TYPE_DAILY_ACTIVITY, UserGoal.TYPE_WEEKLY_ACTIVITY, UserGoal.TYPE_MONTHLY_ACTIVITY -> {
                // 根据目标单位计算进度
                when (goal.targetUnit) {
                    UserGoal.UNIT_CALORIES -> {
                        currentValue = records.sumOf { (it.caloriesBurned ?: 0).toDouble() }
                    }
                    UserGoal.UNIT_MINUTES -> {
                        currentValue = records.sumOf { (it.duration ?: 0).toDouble() / 60000 }
                    }
                    UserGoal.UNIT_TIMES -> {
                        currentValue = records.size.toDouble()
                    }
                }
            }
        }
        
        val isCompleted = currentValue >= goal.targetValue
        userGoalDao.updateProgress(goal.id, currentValue, isCompleted, System.currentTimeMillis())
    }
    
    // 获取目标完成情况统计
    suspend fun getGoalsCompletionStats(days: Int): Map<String, Int> {
        val calendar = Calendar.getInstance()
        val endDate = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        val startDate = calendar.timeInMillis
        
        val completedCount = userGoalDao.getCompletedGoalsCountByDateRange(1, startDate, endDate)
        
        return mapOf(
            "completed" to completedCount,
            "total" to withContext(Dispatchers.IO) {
                userGoalDao.getAllByUserId(1).first().size
            }
        )
    }
}