package com.galaxy.exerciserecord.database

import androidx.room.TypeConverter
import java.util.Date

/**
 * 日期类型转换器
 * 用于Room数据库中处理Date类型与Long类型之间的转换
 */
class DateConverter {

    /**
     * 将Long类型转换为Date类型
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    /**
     * 将Date类型转换为Long类型
     */
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}