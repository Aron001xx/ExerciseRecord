package com.galaxy.exerciserecord.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.galaxy.exerciserecord.dao.ExerciseRecordDao
import com.galaxy.exerciserecord.dao.ExerciseSetDao
import com.galaxy.exerciserecord.model.ExerciseRecord
import com.galaxy.exerciserecord.model.ExerciseSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * 训练记录仓库接口
 */
interface ExerciseRecordRepository {
    fun getAllExerciseRecordsByUserId(userId: Long): LiveData<List<ExerciseRecord>>
    fun getExerciseRecordsByMovementType(userId: Long, movementTypeId: Long): LiveData<List<ExerciseRecord>>
    fun getExerciseRecordsByDateRange(userId: Long, startTime: Long, endTime: Long): LiveData<List<ExerciseRecord>>
    suspend fun getRecordsByDateRange(startTime: Long, endTime: Long): List<ExerciseRecord> // 为StatsFragment添加的方法
    suspend fun getExerciseRecordById(id: Long): ExerciseRecord?
    fun getExerciseSetsByRecordId(exerciseRecordId: Long): LiveData<List<ExerciseSet>>
    suspend fun getExerciseSetsByRecordIdSync(exerciseRecordId: Long): List<ExerciseSet>
    suspend fun insertExerciseRecordWithSets(record: ExerciseRecord, sets: List<ExerciseSet>): Long
    suspend fun updateExerciseRecord(record: ExerciseRecord): Int
    suspend fun deleteExerciseRecord(record: ExerciseRecord): Int
    suspend fun insertExerciseSet(set: ExerciseSet): Long
    suspend fun updateExerciseSet(set: ExerciseSet): Int
    suspend fun deleteExerciseSet(set: ExerciseSet): Int
    suspend fun getExerciseCountByDate(userId: Long, date: Long): Int
    suspend fun getTotalDurationInRange(userId: Long, startTime: Long, endTime: Long): Long
    suspend fun getTotalCaloriesInRange(userId: Long, startTime: Long, endTime: Long): Int
    fun getTodayExerciseRecords(userId: Long): LiveData<List<ExerciseRecord>>
    fun getWeekExerciseRecords(userId: Long): LiveData<List<ExerciseRecord>>
}

/**
 * 训练记录仓库类实现
 * 封装训练记录和训练组数相关的数据操作
 * 提供统一的数据访问接口给业务层使用
 */
class ExerciseRecordRepositoryImpl(
    private val exerciseRecordDao: ExerciseRecordDao,
    private val exerciseSetDao: ExerciseSetDao
) : ExerciseRecordRepository {

    /**
     * 根据用户ID获取所有训练记录的LiveData
     */
    override fun getAllExerciseRecordsByUserId(userId: Long): LiveData<List<ExerciseRecord>> {
        return exerciseRecordDao.getAllByUserId(userId).asLiveData()
    }

    /**
     * 根据用户ID和运动类型获取训练记录的LiveData
     */
    override fun getExerciseRecordsByMovementType(userId: Long, movementTypeId: Long): LiveData<List<ExerciseRecord>> {
        return exerciseRecordDao.getByMovementType(userId, movementTypeId).asLiveData()
    }

    /**
     * 根据日期范围获取训练记录的LiveData
     */
    override fun getExerciseRecordsByDateRange(userId: Long, startTime: Long, endTime: Long): LiveData<List<ExerciseRecord>> {
        return exerciseRecordDao.getByDateRange(userId, startTime, endTime).asLiveData()
    }

    /**
     * 获取指定ID的训练记录
     */
    override suspend fun getExerciseRecordById(id: Long): ExerciseRecord? {
        return withContext(Dispatchers.IO) {
            exerciseRecordDao.getById(id)
        }
    }
    
    /**
     * 根据日期范围获取所有训练记录（不区分用户）
     * 用于统计页面的数据展示
     */
    override suspend fun getRecordsByDateRange(startTime: Long, endTime: Long): List<ExerciseRecord> {
        return withContext(Dispatchers.IO) {
            exerciseRecordDao.getAllByDateRange(startTime, endTime)
        }
    }

    /**
     * 获取指定训练记录的所有组数
     */
    override fun getExerciseSetsByRecordId(exerciseRecordId: Long): LiveData<List<ExerciseSet>> {
        return exerciseSetDao.getByExerciseRecordId(exerciseRecordId).asLiveData()
    }

    /**
     * 获取指定训练记录的所有组数（同步方法）
     */
    override suspend fun getExerciseSetsByRecordIdSync(exerciseRecordId: Long): List<ExerciseSet> {
        return withContext(Dispatchers.IO) {
            exerciseSetDao.getByExerciseRecordIdSync(exerciseRecordId)
        }
    }

    /**
     * 添加训练记录，同时添加关联的组数记录
     */
    override suspend fun insertExerciseRecordWithSets(record: ExerciseRecord, sets: List<ExerciseSet>): Long {
        return withContext(Dispatchers.IO) {
            val recordId = exerciseRecordDao.insert(record)
            
            // 更新组数记录的训练记录ID
            val updatedSets = sets.map { set ->
                set.copy(exerciseRecordId = recordId)
            }
            
            // 插入组数记录
            if (updatedSets.isNotEmpty()) {
                exerciseSetDao.insertAll(updatedSets)
            }
            
            recordId
        }
    }

    /**
     * 更新训练记录
     */
    override suspend fun updateExerciseRecord(record: ExerciseRecord): Int {
        return withContext(Dispatchers.IO) {
            exerciseRecordDao.update(record.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    /**
     * 删除训练记录，同时删除关联的组数记录
     */
    override suspend fun deleteExerciseRecord(record: ExerciseRecord): Int {
        return withContext(Dispatchers.IO) {
            // 先删除关联的组数记录
            exerciseSetDao.deleteByExerciseRecordId(record.id)
            // 再删除训练记录
            exerciseRecordDao.delete(record)
        }
    }

    /**
     * 添加训练组数
     */
    override suspend fun insertExerciseSet(set: ExerciseSet): Long {
        return withContext(Dispatchers.IO) {
            exerciseSetDao.insert(set)
        }
    }

    /**
     * 更新训练组数
     */
    override suspend fun updateExerciseSet(set: ExerciseSet): Int {
        return withContext(Dispatchers.IO) {
            exerciseSetDao.update(set)
        }
    }

    /**
     * 删除训练组数
     */
    override suspend fun deleteExerciseSet(set: ExerciseSet): Int {
        return withContext(Dispatchers.IO) {
            exerciseSetDao.delete(set)
        }
    }

    /**
     * 获取指定日期的训练记录数量
     */
    override suspend fun getExerciseCountByDate(userId: Long, date: Long): Int {
        return withContext(Dispatchers.IO) {
            exerciseRecordDao.getCountByDate(userId, date)
        }
    }

    /**
     * 获取指定日期范围的总训练时长（毫秒）
     */
    override suspend fun getTotalDurationInRange(userId: Long, startTime: Long, endTime: Long): Long {
        return withContext(Dispatchers.IO) {
            exerciseRecordDao.getTotalDurationInRange(userId, startTime, endTime) ?: 0
        }
    }

    /**
     * 获取指定日期范围的总消耗卡路里
     */
    override suspend fun getTotalCaloriesInRange(userId: Long, startTime: Long, endTime: Long): Int {
        return withContext(Dispatchers.IO) {
            exerciseRecordDao.getTotalCaloriesInRange(userId, startTime, endTime) ?: 0
        }
    }

    /**
     * 获取今日的训练记录
     */
    override fun getTodayExerciseRecords(userId: Long): LiveData<List<ExerciseRecord>> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val endTime = calendar.timeInMillis - 1
        
        return getExerciseRecordsByDateRange(userId, startTime, endTime)
    }

    /**
     * 获取本周的训练记录
     */
    override fun getWeekExerciseRecords(userId: Long): LiveData<List<ExerciseRecord>> {
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val diff = calendar.firstDayOfWeek - dayOfWeek
        val adjustedDiff = if (diff > 0) diff - 7 else diff
        
        calendar.add(Calendar.DAY_OF_MONTH, adjustedDiff)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_MONTH, 6)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTime = calendar.timeInMillis
        
        return getExerciseRecordsByDateRange(userId, startTime, endTime)
    }
}