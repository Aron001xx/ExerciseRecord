package com.galaxy.exerciserecord.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.galaxy.exerciserecord.model.UserGoal
import com.galaxy.exerciserecord.repository.UserGoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 用户目标视图模型类
 * 为UI层提供用户目标相关的数据和操作
 */
@HiltViewModel
class UserGoalViewModel @Inject constructor(
    private val userGoalRepository: UserGoalRepository
) : ViewModel() {
    
    // 所有目标
    val allGoals = userGoalRepository.getAllGoals().asLiveData()
    
    // 活跃目标
    val activeGoals = userGoalRepository.getActiveGoals().asLiveData()
    
    // 已完成目标
    val completedGoals = userGoalRepository.getCompletedGoals().asLiveData()
    
    // 过期目标
    val expiredGoals = userGoalRepository.getExpiredGoals().asLiveData()
    
    /**
     * 创建新目标
     */
    fun createGoal(goal: UserGoal) {
        viewModelScope.launch {
            userGoalRepository.insertGoal(goal)
        }
    }
    
    /**
     * 创建每日目标
     */
    fun createDailyGoal(targetValue: Double, targetUnit: String) {
        viewModelScope.launch {
            userGoalRepository.createDailyGoal(targetValue, targetUnit)
        }
    }
    
    /**
     * 创建每周目标
     */
    fun createWeeklyGoal(targetValue: Double, targetUnit: String) {
        viewModelScope.launch {
            userGoalRepository.createWeeklyGoal(targetValue, targetUnit)
        }
    }
    
    /**
     * 创建每月目标
     */
    fun createMonthlyGoal(targetValue: Double, targetUnit: String) {
        viewModelScope.launch {
            userGoalRepository.createMonthlyGoal(targetValue, targetUnit)
        }
    }
    
    /**
     * 更新目标
     */
    fun updateGoal(goal: UserGoal) {
        viewModelScope.launch {
            userGoalRepository.updateGoal(goal)
        }
    }
    
    /**
     * 删除目标
     */
    fun deleteGoal(id: Long) {
        viewModelScope.launch {
            userGoalRepository.deleteGoal(id)
        }
    }
    
    /**
     * 更新所有目标进度
     */
    fun updateAllGoalsProgress() {
        viewModelScope.launch {
            userGoalRepository.updateAllGoalsProgress()
        }
    }
    
    /**
     * 获取目标完成统计
     */
    fun getGoalsCompletionStats(days: Int, callback: (Map<String, Int>) -> Unit) {
        viewModelScope.launch {
            val stats = userGoalRepository.getGoalsCompletionStats(days)
            callback(stats)
        }
    }
}

/**
 * 用户目标视图模型工厂类
 * 用于创建UserGoalViewModel实例
 */
class UserGoalViewModelFactory(
    private val userGoalRepository: UserGoalRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserGoalViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserGoalViewModel(userGoalRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}