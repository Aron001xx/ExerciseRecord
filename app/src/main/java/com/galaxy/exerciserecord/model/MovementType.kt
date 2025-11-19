package com.galaxy.exerciserecord.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 运动类型模型类
 * 存储各种运动类型的分类信息
 */
@Entity(tableName = "movement_types")
data class MovementType(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String, // 运动类型名称，如：跑步、举重、游泳等
    val category: String, // 运动大类别，如：有氧、力量、柔韧性等
    val description: String? = null,
    val iconResId: Int? = null, // 图标资源ID
    val isSystem: Boolean = false, // 是否为系统预设类型
    val createdAt: Long = System.currentTimeMillis()
)