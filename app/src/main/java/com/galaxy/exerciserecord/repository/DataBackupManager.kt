package com.galaxy.exerciserecord.repository

import android.content.Context
import android.os.Environment
import android.util.Log
import androidx.room.RoomDatabase
import com.galaxy.exerciserecord.database.ExerciseDatabase
import com.galaxy.exerciserecord.model.ExerciseRecord
import com.galaxy.exerciserecord.model.ExerciseSet
import com.galaxy.exerciserecord.model.MovementType
import com.galaxy.exerciserecord.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 数据备份管理器类
 * 负责应用数据的导出和导入功能
 */
class DataBackupManager(private val context: Context) {
    
    private val TAG = "DataBackupManager"
    private val database: ExerciseDatabase by lazy {
        ExerciseDatabase.getDatabase(context)
    }
    
    private val repositoryLocator: RepositoryLocator by lazy {
        RepositoryLocator.getInstance(context)
    }
    
    /**
     * 导出所有数据为JSON文件
     * @return 导出的文件路径，如果失败返回null
     */
    suspend fun exportAllData(): String? = withContext(Dispatchers.IO) {
        try {
            // 创建备份文件
            val backupFile = createBackupFile()
            
            // 创建JSON对象
            val backupData = JSONObject()
            
            // 添加备份元数据
            backupData.put("version", 1)
            backupData.put("timestamp", System.currentTimeMillis())
            backupData.put("app_version", getAppVersion())
            
            // 导出用户数据
            val userProfiles = database.userProfileDao().getFirstProfile()?.let { listOf(it) } ?: emptyList()
            backupData.put("user_profiles", convertToJSONArray(userProfiles))
            
            // 导出运动类型数据
            val movementTypes = database.movementTypeDao().getAllSync()
            backupData.put("movement_types", convertToJSONArray(movementTypes))
            
            // 导出训练记录数据
            val exerciseRecords = database.exerciseRecordDao().getAllSync()
            backupData.put("exercise_records", convertToJSONArray(exerciseRecords))
            
            // 导出训练组数数据
            val allExerciseSets = mutableListOf<ExerciseSet>()
            for (record in exerciseRecords) {
                val sets = database.exerciseSetDao().getByExerciseRecordIdSync(record.id)
                allExerciseSets.addAll(sets)
            }
            backupData.put("exercise_sets", convertToJSONArray(allExerciseSets))
            
            // 写入文件
            FileOutputStream(backupFile).use { outputStream ->
                outputStream.write(backupData.toString(2).toByteArray())
            }
            
            Log.i(TAG, "数据导出成功: ${backupFile.absolutePath}")
            backupFile.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "数据导出失败", e)
            null
        }
    }
    
    /**
     * 从JSON文件导入数据
     * @param filePath JSON文件路径
     * @param overwrite 是否覆盖现有数据
     * @return 是否导入成功
     */
    suspend fun importData(filePath: String, overwrite: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(filePath)
            if (!file.exists() || !file.canRead()) {
                Log.e(TAG, "备份文件不存在或无法读取")
                return@withContext false
            }
            
            // 读取JSON文件
            val jsonString = FileInputStream(file).use { inputStream ->
                inputStream.bufferedReader().readText()
            }
            
            val backupData = JSONObject(jsonString)
            
            // 验证版本兼容性
            val version = backupData.getInt("version")
            if (version > 1) {
                Log.e(TAG, "不兼容的备份版本: $version")
                return@withContext false
            }
            
            // 开始事务
            database.runInTransaction {
                // 如果是覆盖模式，先清空所有数据
                if (overwrite) {
                    clearAllData()
                }
                
                // 导入用户数据
                importUserProfiles(backupData.getJSONArray("user_profiles"))
                
                // 导入运动类型数据
                importMovementTypes(backupData.getJSONArray("movement_types"))
                
                // 导入训练记录数据（需要调整ID映射）
                val recordIdMap = importExerciseRecords(backupData.getJSONArray("exercise_records"))
                
                // 导入训练组数数据（使用调整后的ID映射）
                importExerciseSets(backupData.getJSONArray("exercise_sets"), recordIdMap)
            }
            
            Log.i(TAG, "数据导入成功")
            true
        } catch (e: Exception) {
            Log.e(TAG, "数据导入失败", e)
            false
        }
    }
    
    /**
     * 创建备份文件
     */
    private fun createBackupFile(): File {
        val backupDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "backups")
        backupDir.mkdirs()
        
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return File(backupDir, "exercise_backup_$timestamp.json")
    }
    
    /**
     * 获取应用版本号
     */
    private fun getAppVersion(): String? {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName
        } catch (e: Exception) {
            "unknown"
        }
    }
    
    /**
     * 将对象列表转换为JSONArray
     */
    private fun <T> convertToJSONArray(items: List<T>): JSONArray {
        val jsonArray = JSONArray()
        for (item in items) {
            jsonArray.put(convertToJSONObject(item as Any))
        }
        return jsonArray
    }
    
    /**
     * 将对象转换为JSONObject
     */
    private fun convertToJSONObject(item: Any): JSONObject {
        val json = JSONObject()
        
        when (item) {
            is UserProfile -> {
                json.put("id", item.id)
                json.put("name", item.name)
                json.put("age", item.age)
                json.put("gender", item.gender)
                json.put("weight", item.weight)
                json.put("height", item.height)
                json.put("created_at", item.createdAt)
                json.put("updated_at", item.updatedAt)
            }
            is MovementType -> {
                json.put("id", item.id)
                json.put("name", item.name)
                json.put("category", item.category)
                if (item.description != null) json.put("description", item.description)
                if (item.iconResId != null) json.put("icon_res_id", item.iconResId)
                json.put("is_system", item.isSystem)
                json.put("created_at", item.createdAt)
            }
            is ExerciseRecord -> {
                json.put("id", item.id)
                json.put("user_id", item.userId)
                json.put("movement_type_id", item.movementTypeId)
                json.put("start_time", item.startTime)
                json.put("end_time", item.endTime)
                json.put("duration", item.duration)
                if (item.distance != null) json.put("distance", item.distance)
                if (item.caloriesBurned != null) json.put("calories_burned", item.caloriesBurned)
                if (item.heartRate != null) json.put("heart_rate", item.heartRate)
                if (item.notes != null) json.put("notes", item.notes)
                if (item.rating != null) json.put("rating", item.rating)
                json.put("created_at", item.createdAt)
                json.put("updated_at", item.updatedAt)
            }
            is ExerciseSet -> {
                json.put("id", item.id)
                json.put("exercise_record_id", item.exerciseRecordId)
                json.put("set_number", item.setNumber)
                if (item.weight != null) json.put("weight", item.weight)
                if (item.repetitions != null) json.put("repetitions", item.repetitions)
                if (item.duration != null) json.put("duration", item.duration)
                if (item.distance != null) json.put("distance", item.distance)
                if (item.restTime != null) json.put("rest_time", item.restTime)
                if (item.notes != null) json.put("notes", item.notes)
                json.put("created_at", item.createdAt)
            }
        }
        
        return json
    }
    
    /**
     * 清空所有数据
     */
    private fun clearAllData() {
        database.exerciseSetDao().deleteAll()
        database.exerciseRecordDao().deleteAll()
        database.movementTypeDao().deleteAll()
        database.userProfileDao().deleteAll()
    }
    
    /**
     * 导入用户数据
     */
    private fun importUserProfiles(jsonArray: JSONArray) {
        for (i in 0 until jsonArray.length()) {
            val json = jsonArray.getJSONObject(i)
            val userProfile = UserProfile(
                id = 0, // 重置ID，让系统自动分配
                name = json.optString("name", ""),
                age = if (json.has("age") && !json.isNull("age")) json.getInt("age") else null,
                gender = if (json.has("gender") && !json.isNull("gender")) json.getString("gender") else null,
                weight = if (json.has("weight") && !json.isNull("weight")) json.getDouble("weight") else null,
                height = if (json.has("height") && !json.isNull("height")) json.getDouble("height") else null,
                goal = if (json.has("goal") && !json.isNull("goal")) json.getString("goal") else null,
                createdAt = json.getLong("created_at"),
                updatedAt = json.getLong("updated_at")
            )
            database.userProfileDao().insert(userProfile)
        }
    }
    
    /**
     * 导入运动类型数据
     */
    private fun importMovementTypes(jsonArray: JSONArray) {
        for (i in 0 until jsonArray.length()) {
            val json = jsonArray.getJSONObject(i)
            val movementType = MovementType(
                id = 0, // 重置ID，让系统自动分配
                name = json.getString("name"),
                category = json.getString("category"),
                description = if (json.has("description")) json.getString("description") else null,
                iconResId = if (json.has("icon_res_id")) json.getInt("icon_res_id") else null,
                isSystem = json.getBoolean("is_system"),
                createdAt = json.getLong("created_at")
            )
            database.movementTypeDao().insert(movementType)
        }
    }
    
    /**
     * 导入训练记录数据
     * @return 原ID到新ID的映射
     */
    private fun importExerciseRecords(jsonArray: JSONArray): Map<Long, Long> {
        val idMap = mutableMapOf<Long, Long>()
        
        for (i in 0 until jsonArray.length()) {
            val json = jsonArray.getJSONObject(i)
            val exerciseRecord = ExerciseRecord(
                id = 0, // 重置ID，让系统自动分配
                userId = json.getLong("user_id"),
                movementTypeId = json.getLong("movement_type_id"),
                startTime = json.getLong("start_time"),
                endTime = json.getLong("end_time"),
                duration = json.getLong("duration"),
                distance = if (json.has("distance")) json.getDouble("distance") else null,
                caloriesBurned = if (json.has("calories_burned")) json.getInt("calories_burned") else null,
                heartRate = if (json.has("heart_rate")) json.getInt("heart_rate") else null,
                notes = if (json.has("notes")) json.getString("notes") else null,
                rating = if (json.has("rating")) json.getInt("rating") else null,
                createdAt = json.getLong("created_at"),
                updatedAt = json.getLong("updated_at")
            )
            
            val newId = database.exerciseRecordDao().insert(exerciseRecord)
            idMap[json.getLong("id")] = newId
        }
        
        return idMap
    }
    
    /**
     * 导入训练组数数据
     */
    private fun importExerciseSets(jsonArray: JSONArray, recordIdMap: Map<Long, Long>) {
        for (i in 0 until jsonArray.length()) {
            val json = jsonArray.getJSONObject(i)
            val oldRecordId = json.getLong("exercise_record_id")
            val newRecordId = recordIdMap[oldRecordId] ?: continue
            
            val exerciseSet = ExerciseSet(
                id = 0, // 重置ID，让系统自动分配
                exerciseRecordId = newRecordId,
                setNumber = json.getInt("set_number"),
                weight = if (json.has("weight")) json.getDouble("weight") else null,
                repetitions = if (json.has("repetitions")) json.getInt("repetitions") else null,
                duration = if (json.has("duration")) json.getLong("duration") else null,
                distance = if (json.has("distance")) json.getDouble("distance") else null,
                restTime = if (json.has("rest_time")) json.getLong("rest_time") else null,
                notes = if (json.has("notes")) json.getString("notes") else null,
                createdAt = json.getLong("created_at")
            )
            
            database.exerciseSetDao().insert(exerciseSet)
        }
    }
}