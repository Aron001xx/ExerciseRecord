package com.galaxy.exerciserecord.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.galaxy.exerciserecord.dao.ExerciseRecordDao
import com.galaxy.exerciserecord.dao.ExerciseSetDao
import com.galaxy.exerciserecord.dao.MovementTypeDao
import com.galaxy.exerciserecord.dao.UserGoalDao
import com.galaxy.exerciserecord.dao.UserProfileDao
import com.galaxy.exerciserecord.model.ExerciseRecord
import com.galaxy.exerciserecord.model.ExerciseSet
import com.galaxy.exerciserecord.model.MovementType
import com.galaxy.exerciserecord.model.UserGoal
import com.galaxy.exerciserecord.model.UserProfile

/**
 * 应用数据库主类
 * 使用Room持久化库实现本地SQLite数据库的封装
 * 管理所有实体类和DAO接口，提供数据库实例的访问点
 */
@Database(
    entities = [
        UserProfile::class,        // 用户个人资料表
        MovementType::class,       // 运动类型表
        ExerciseRecord::class,     // 锻炼记录表
        ExerciseSet::class,        // 锻炼组数表
        UserGoal::class            // 用户目标表
    ],
    version = 2,                  // 数据库版本号，修改数据库结构时需递增
    exportSchema = false          // 是否导出数据库架构，生产环境建议关闭
)
@TypeConverters(DateConverter::class)  // 注册日期类型转换器
abstract class ExerciseDatabase : RoomDatabase() {

    /**
     * 获取用户资料DAO接口
     * @return UserProfileDao 用于操作UserProfile表的DAO接口
     */
    abstract fun userProfileDao(): UserProfileDao

    /**
     * 获取运动类型DAO接口
     * @return MovementTypeDao 用于操作MovementType表的DAO接口
     */
    abstract fun movementTypeDao(): MovementTypeDao

    /**
     * 获取锻炼记录DAO接口
     * @return ExerciseRecordDao 用于操作ExerciseRecord表的DAO接口
     */
    abstract fun exerciseRecordDao(): ExerciseRecordDao

    /**
     * 获取锻炼组数DAO接口
     * @return ExerciseSetDao 用于操作ExerciseSet表的DAO接口
     */
    abstract fun exerciseSetDao(): ExerciseSetDao

    /**
     * 获取用户目标DAO接口
     * @return UserGoalDao 用于操作UserGoal表的DAO接口
     */
    abstract fun userGoalDao(): UserGoalDao

    companion object {
        // 数据库名称常量
        private const val DATABASE_NAME = "exercise_record_database"

        // 数据库实例，使用@Volatile确保在多线程环境下的可见性
        @Volatile
        private var INSTANCE: ExerciseDatabase? = null

        /**
         * 获取数据库实例的方法
         * 使用双重检查锁定(Double-Checked Locking)模式确保线程安全
         * @param context 应用上下文，用于创建数据库实例
         * @return ExerciseDatabase 数据库单例实例
         */
        fun getDatabase(context: Context): ExerciseDatabase {
            // 第一次检查，避免不必要的同步
            return INSTANCE ?: synchronized(this) {
                // 第二次检查，确保在同步块中再次检查实例是否已创建
                INSTANCE ?: run {
                    // 创建数据库实例
                    val instance = Room.databaseBuilder(
                        context.applicationContext,  // 使用ApplicationContext避免内存泄漏
                        ExerciseDatabase::class.java,
                        DATABASE_NAME
                    )
                        // TODO: 添加数据库迁移策略，当前被注释掉
                        // .addMigrations(MIGRATION_1_2)
                        .build()
                    INSTANCE = instance
                    instance
                }
            }
        }
    }
}