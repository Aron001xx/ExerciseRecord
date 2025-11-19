package com.galaxy.exerciserecord.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.galaxy.exerciserecord.dao.UserProfileDao
import com.galaxy.exerciserecord.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 用户信息仓库类
 * 封装用户信息相关的数据操作
 * 提供统一的数据访问接口给业务层使用
 */
class UserProfileRepository(private val userProfileDao: UserProfileDao) {

    /**
     * 获取第一个用户配置文件的LiveData
     */
    val firstProfileLiveData: LiveData<UserProfile?> = userProfileDao.getFirstProfileFlow().asLiveData()

    /**
     * 创建或更新用户配置文件
     * 如果已存在用户配置，则更新；否则创建新的
     */
    suspend fun createOrUpdateProfile(userProfile: UserProfile): Long {
        return withContext(Dispatchers.IO) {
            val existingProfile = userProfileDao.getFirstProfile()
            if (existingProfile != null) {
                // 更新现有配置
                val updatedProfile = userProfile.copy(
                    id = existingProfile.id,
                    updatedAt = System.currentTimeMillis()
                )
                userProfileDao.update(updatedProfile)
                existingProfile.id
            } else {
                // 创建新配置
                userProfileDao.insert(userProfile)
            }
        }
    }

    /**
     * 获取指定ID的用户配置
     */
    suspend fun getProfileById(id: Long): UserProfile? {
        return withContext(Dispatchers.IO) {
            userProfileDao.getById(id)
        }
    }

    /**
     * 获取第一个用户配置
     */
    suspend fun getFirstProfile(): UserProfile? {
        return withContext(Dispatchers.IO) {
            userProfileDao.getFirstProfile()
        }
    }

    /**
     * 删除用户配置
     */
    suspend fun deleteProfile(id: Long): Int {
        return withContext(Dispatchers.IO) {
            userProfileDao.deleteById(id)
        }
    }
}