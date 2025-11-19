package com.galaxy.exerciserecord.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 用户目标模型类
 * 存储用户的运动目标信息
 */
@Entity(tableName = "user_goals")
data class UserGoal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long = 1, // 默认用户ID
    val goalType: String, // 目标类型：daily_activity, weekly_activity, monthly_activity, calories, duration, frequency
    val targetValue: Double, // 目标值
    val targetUnit: String, // 目标单位：days, times, minutes, calories, km
    val startTime: Long, // 目标开始时间
    val endTime: Long, // 目标结束时间
    val currentValue: Double = 0.0, // 当前进度值
    val isCompleted: Boolean = false, // 是否已完成
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        // 目标类型常量
        const val TYPE_DAILY_ACTIVITY = "daily_activity"
        const val TYPE_WEEKLY_ACTIVITY = "weekly_activity"
        const val TYPE_MONTHLY_ACTIVITY = "monthly_activity"
        const val TYPE_CALORIES = "calories"
        const val TYPE_DURATION = "duration"
        const val TYPE_FREQUENCY = "frequency"
        
        // 目标单位常量
        const val UNIT_DAYS = "days"
        const val UNIT_TIMES = "times"
        const val UNIT_MINUTES = "minutes"
        const val UNIT_CALORIES = "calories"
        const val UNIT_KILOMETERS = "km"
    }
    
    /**
     * 获取进度百分比
     */
    fun getProgressPercentage(): Double {
        return (if (targetValue > 0) {
            (currentValue / targetValue).coerceAtMost(1.0) * 100
        } else {
            0f
        }) as Double
    }
    
    /**
     * 获取目标类型的显示名称
     */
    fun getGoalTypeDisplayName(): String {
        return when (goalType) {
            TYPE_DAILY_ACTIVITY -> "每日活动"
            TYPE_WEEKLY_ACTIVITY -> "每周活动"
            TYPE_MONTHLY_ACTIVITY -> "每月活动"
            TYPE_CALORIES -> "卡路里消耗"
            TYPE_DURATION -> "运动时长"
            TYPE_FREQUENCY -> "运动频率"
            else -> "自定义目标"
        }
    }
    
    /**
     * 获取目标单位的显示名称
     */
    fun getTargetUnitDisplayName(): String {
        return when (targetUnit) {
            UNIT_DAYS -> "天"
            UNIT_TIMES -> "次"
            UNIT_MINUTES -> "分钟"
            UNIT_CALORIES -> "卡路里"
            UNIT_KILOMETERS -> "公里"
            else -> targetUnit
        }
    }
    
    /**
     * 获取格式化的目标值
     */
    fun getFormattedTargetValue(): String {
        return if (targetValue % 1 == 0.0) {
            targetValue.toInt().toString()
        } else {
            targetValue.toString()
        }
    }
    
    /**
     * 获取格式化的当前值
     */
    fun getFormattedCurrentValue(): String {
        return if (currentValue % 1 == 0.0) {
            currentValue.toInt().toString()
        } else {
            String.format("%.1f", currentValue)
        }
    }
    
    /**
     * 检查目标是否过期
     */
    fun isExpired(): Boolean {
        return System.currentTimeMillis() > endTime
    }
    
    /**
     * 检查目标是否在进行中
     */
    fun isActive(): Boolean {
        val currentTime = System.currentTimeMillis()
        return currentTime >= startTime && currentTime <= endTime && !isCompleted
    }
}