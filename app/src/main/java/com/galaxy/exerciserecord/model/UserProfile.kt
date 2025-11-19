package com.galaxy.exerciserecord.model

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * 用户信息模型类
 * 存储用户的基本信息和偏好设置
 */
@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var name: String = "",
    var height: Double? = null, // 身高，单位：cm
    var weight: Double? = null, // 体重，单位：kg
    var age: Int? = null,
    var gender: String? = null, // Male, Female, Other
    var goal: String? = null, // 健身目标
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
) {
    // 提供一个Room可识别的无参构造函数，避免多构造函数冲突
    @Ignore
    constructor() : this(id = 0)
}