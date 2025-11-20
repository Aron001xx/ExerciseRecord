package com.galaxy.exerciserecord.di

import android.content.Context
import com.galaxy.exerciserecord.database.ExerciseDatabase
import com.galaxy.exerciserecord.dao.ExerciseRecordDao
import com.galaxy.exerciserecord.dao.ExerciseSetDao
import com.galaxy.exerciserecord.dao.MovementTypeDao
import com.galaxy.exerciserecord.dao.UserProfileDao
import com.galaxy.exerciserecord.dao.UserGoalDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 数据库模块类
 * 使用Hilt依赖注入框架提供Room数据库及其相关DAO组件
 * @Module 标记此类为Hilt模块，用于提供依赖
 * @InstallIn(SingletonComponent::class) 标记此模块的生命周期与应用生命周期相同
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * 提供ExerciseDatabase实例
     * @param context 应用上下文，通过@ApplicationContext注解自动注入
     * @return ExerciseDatabase 数据库实例
     * @Singleton 确保整个应用中只有一个数据库实例
     */
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): ExerciseDatabase {
        // 调用数据库类的静态方法获取单例实例
        return ExerciseDatabase.getDatabase(context)
    }

    /**
     * 提供ExerciseRecordDao实例
     * @param db 数据库实例，由Hilt自动从provideDatabase方法注入
     * @return ExerciseRecordDao 锻炼记录数据访问对象
     */
    @Provides
    fun provideExerciseRecordDao(db: ExerciseDatabase): ExerciseRecordDao =
        db.exerciseRecordDao()

    /**
     * 提供ExerciseSetDao实例
     * @param db 数据库实例
     * @return ExerciseSetDao 锻炼组数数据访问对象
     */
    @Provides
    fun provideExerciseSetDao(db: ExerciseDatabase): ExerciseSetDao =
        db.exerciseSetDao()

    /**
     * 提供MovementTypeDao实例
     * @param db 数据库实例
     * @return MovementTypeDao 运动类型数据访问对象
     */
    @Provides
    fun provideMovementTypeDao(db: ExerciseDatabase): MovementTypeDao =
        db.movementTypeDao()

    /**
     * 提供UserProfileDao实例
     * @param db 数据库实例
     * @return UserProfileDao 用户资料数据访问对象
     */
    @Provides
    fun provideUserProfileDao(db: ExerciseDatabase): UserProfileDao =
        db.userProfileDao()

    /**
     * 提供UserGoalDao实例
     * @param db 数据库实例
     * @return UserGoalDao 用户目标数据访问对象
     */
    @Provides
    fun provideUserGoalDao(db: ExerciseDatabase): UserGoalDao =
        db.userGoalDao()
}
