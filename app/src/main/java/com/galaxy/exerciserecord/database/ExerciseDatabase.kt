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
 * 使用Room持久化库实现本地数据库
 */
@Database(
    entities = [
        UserProfile::class,
        MovementType::class,
        ExerciseRecord::class,
        ExerciseSet::class,
        UserGoal::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class ExerciseDatabase : RoomDatabase() {

    // 定义所有DAO接口
    abstract fun userProfileDao(): UserProfileDao
    abstract fun movementTypeDao(): MovementTypeDao
    abstract fun exerciseRecordDao(): ExerciseRecordDao
    abstract fun exerciseSetDao(): ExerciseSetDao
    abstract fun userGoalDao(): UserGoalDao

    companion object {
        // 数据库名称
        private const val DATABASE_NAME = "exercise_record_database"

        // 单例模式，确保只创建一个数据库实例
        @Volatile
        private var INSTANCE: ExerciseDatabase? = null

        /**
         * 获取数据库实例的方法
         * 使用双重检查锁定模式确保线程安全
         */
        fun getDatabase(context: Context): ExerciseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExerciseDatabase::class.java,
                    DATABASE_NAME
                )
                    // 添加数据库迁移策略
                    // .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}