package com.galaxy.exerciserecord.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 训练组数模型类
 * 存储每次训练中的详细组数信息
 * 例如：卧推的第一组、第二组等详细数据
 */
@Entity(
    tableName = "exercise_sets",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseRecord::class,
            parentColumns = ["id"],
            childColumns = ["exerciseRecordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["exerciseRecordId"], name = "index_exercise_sets_exerciseRecordId")
    ]
)
data class ExerciseSet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val exerciseRecordId: Long,
    val setNumber: Int, // 组号
    val weight: Double? = null, // 重量，单位：kg
    val repetitions: Int? = null, // 次数
    val duration: Long? = null, // 每组持续时间（毫秒），用于有氧训练
    val distance: Double? = null, // 每组距离，单位：m，用于有氧训练
    val restTime: Long? = null, // 组间休息时间（毫秒）
    val notes: String? = null, // 组备注
    val createdAt: Long = System.currentTimeMillis()
)