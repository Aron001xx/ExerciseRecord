package com.galaxy.exerciserecord.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 训练记录模型类
 * 存储每次训练的详细信息
 */
@Entity(
    tableName = "exercise_records",
    foreignKeys = [
        ForeignKey(
            entity = UserProfile::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MovementType::class,
            parentColumns = ["id"],
            childColumns = ["movementTypeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"], name = "index_exercise_records_userId"),
        Index(value = ["movementTypeId"], name = "index_exercise_records_movementTypeId")
    ]
)
data class ExerciseRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long = 1, // 默认用户ID
    val movementTypeId: Long,
    val startTime: Long, // 训练开始时间
    val endTime: Long, // 训练结束时间
    val duration: Long, // 训练持续时间（毫秒）
    val distance: Double? = null, // 距离，单位：km
    val caloriesBurned: Int? = null, // 消耗卡路里
    val heartRate: Int? = null, // 平均心率
    val notes: String? = null, // 训练备注
    val rating: Int? = null, // 训练满意度评分(1-5)
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)