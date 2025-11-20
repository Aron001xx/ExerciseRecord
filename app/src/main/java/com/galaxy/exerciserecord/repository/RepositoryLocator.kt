package com.galaxy.exerciserecord.repository

import android.content.Context
import com.galaxy.exerciserecord.database.ExerciseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 仓库定位器类
 * 集中管理所有仓库实例
 * 提供统一的访问入口
 * 使用单例模式确保全局只有一个实例
 */
class RepositoryLocator private constructor(private val context: Context) {
    
    // 数据库实例
    private val database: ExerciseDatabase by lazy {
        ExerciseDatabase.getDatabase(context)
    }
    
    // 各个仓库实例
    val userProfileRepository: UserProfileRepository by lazy {
        UserProfileRepository(database.userProfileDao())
    }
    
    val movementTypeRepository: MovementTypeRepository by lazy {
        MovementTypeRepository(database.movementTypeDao())
    }
    
    val exerciseRecordRepository: ExerciseRecordRepository by lazy {
        ExerciseRecordRepositoryImpl(
            database.exerciseRecordDao(),
            database.exerciseSetDao()
        )
    }
    
    /**
     * 初始化仓库数据
     * 例如：初始化系统预设的运动类型
     */
    fun initializeData() {
        // 在IO线程中初始化数据
        CoroutineScope(Dispatchers.IO).launch {
            // 初始化系统预设的运动类型
            movementTypeRepository.initializeSystemMovementTypes()
        }
    }
    
    companion object {
        @Volatile
        private var INSTANCE: RepositoryLocator? = null
        
        /**
         * 获取RepositoryLocator实例
         *
         * @param context 上下文对象，用于获取应用程序上下文
         * @return RepositoryLocator实例
         */
        fun getInstance(context: Context): RepositoryLocator {
            // 双重检查锁定模式实现单例
            return INSTANCE ?: synchronized(this) {
                val instance = RepositoryLocator(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }

}