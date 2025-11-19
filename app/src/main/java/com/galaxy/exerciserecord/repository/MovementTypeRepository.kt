package com.galaxy.exerciserecord.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.galaxy.exerciserecord.dao.MovementTypeDao
import com.galaxy.exerciserecord.model.MovementType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * 运动类型仓库类
 * 封装运动类型相关的数据操作
 * 提供统一的数据访问接口给业务层使用
 */
class MovementTypeRepository(private val movementTypeDao: MovementTypeDao) {

    /**
     * 获取所有运动类型的LiveData
     */
    val allMovementTypesLiveData: LiveData<List<MovementType>> = movementTypeDao.getAll().asLiveData()

    /**
     * 初始化系统预设的运动类型
     */
    suspend fun initializeSystemMovementTypes() {
        return withContext(Dispatchers.IO) {
            val existingSystemTypes = movementTypeDao.getSystemTypes()
            if (existingSystemTypes.isEmpty()) {
                // 有氧训练类别
                insertMovementType(MovementType(name = "跑步", category = "有氧训练", isSystem = true))
                insertMovementType(MovementType(name = "游泳", category = "有氧训练", isSystem = true))
                insertMovementType(MovementType(name = "骑行", category = "有氧训练", isSystem = true))
                insertMovementType(MovementType(name = "跳绳", category = "有氧训练", isSystem = true))
                insertMovementType(MovementType(name = "椭圆机", category = "有氧训练", isSystem = true))
                
                // 力量训练类别
                insertMovementType(MovementType(name = "卧推", category = "力量训练", isSystem = true))
                insertMovementType(MovementType(name = "深蹲", category = "力量训练", isSystem = true))
                insertMovementType(MovementType(name = "硬拉", category = "力量训练", isSystem = true))
                insertMovementType(MovementType(name = "引体向上", category = "力量训练", isSystem = true))
                insertMovementType(MovementType(name = "肩推", category = "力量训练", isSystem = true))
                
                // 柔韧性训练类别
                insertMovementType(MovementType(name = "瑜伽", category = "柔韧性训练", isSystem = true))
                insertMovementType(MovementType(name = "普拉提", category = "柔韧性训练", isSystem = true))
                insertMovementType(MovementType(name = "拉伸", category = "柔韧性训练", isSystem = true))
                
                // 其他类别
                insertMovementType(MovementType(name = "篮球", category = "球类运动", isSystem = true))
                insertMovementType(MovementType(name = "足球", category = "球类运动", isSystem = true))
                insertMovementType(MovementType(name = "羽毛球", category = "球类运动", isSystem = true))
                insertMovementType(MovementType(name = "其他", category = "其他运动", isSystem = true))
            }
        }
    }

    /**
     * 获取指定ID的运动类型
     */
    suspend fun getMovementTypeById(id: Long): MovementType? {
        return withContext(Dispatchers.IO) {
            movementTypeDao.getById(id)
        }
    }

    /**
     * 获取所有运动类型
     */
    suspend fun getAllMovementTypes(): List<MovementType> {
        return withContext(Dispatchers.IO) {
            movementTypeDao.getAll().first()
        }
    }

    /**
     * 获取指定类别的运动类型
     */
    suspend fun getMovementTypesByCategory(category: String): List<MovementType> {
        return withContext(Dispatchers.IO) {
            movementTypeDao.getByCategory(category)
        }
    }

    /**
     * 获取所有运动类别
     */
    suspend fun getAllCategories(): List<String> {
        return withContext(Dispatchers.IO) {
            movementTypeDao.getAllCategories()
        }
    }

    /**
     * 添加运动类型
     */
    suspend fun insertMovementType(movementType: MovementType): Long {
        return withContext(Dispatchers.IO) {
            movementTypeDao.insert(movementType)
        }
    }

    /**
     * 更新运动类型
     * 注意：系统预设的运动类型不允许修改
     */
    suspend fun updateMovementType(movementType: MovementType): Int {
        return withContext(Dispatchers.IO) {
            if (movementType.isSystem) {
                // 不允许修改系统预设类型
                0
            } else {
                movementTypeDao.update(movementType)
            }
        }
    }

    /**
     * 删除运动类型
     * 注意：系统预设的运动类型不允许删除
     */
    suspend fun deleteMovementType(id: Long): Int {
        return withContext(Dispatchers.IO) {
            val movementType = movementTypeDao.getById(id)
            if (movementType?.isSystem == true) {
                // 不允许删除系统预设类型
                0
            } else {
                movementTypeDao.deleteById(id)
            }
        }
    }
}