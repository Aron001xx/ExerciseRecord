package com.galaxy.exerciserecord.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.galaxy.exerciserecord.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * 用户信息DAO接口
 * 定义对用户信息表的各种操作
 */
@Dao
interface UserProfileDao {
    @Insert
    fun insert(userProfile: UserProfile): Long

    @Update
    fun update(userProfile: UserProfile): Int

    @Query("SELECT * FROM user_profiles WHERE id = :id")
    fun getById(id: Long): UserProfile?

    @Query("SELECT * FROM user_profiles LIMIT 1")
    fun getFirstProfile(): UserProfile?

    @Query("SELECT * FROM user_profiles LIMIT 1")
    fun getFirstProfileFlow(): Flow<UserProfile?>

    @Query("DELETE FROM user_profiles WHERE id = :id")
    fun deleteById(id: Long): Int
    
    /**
     * 删除所有用户信息
     */
    @Query("DELETE FROM user_profiles")
    fun deleteAll(): Int
}