package com.galaxy.exerciserecord.database

import androidx.room.TypeConverter
import java.util.Date

/**
 * 日期类型转换器类
 * Room数据库不直接支持Java Date类型，需要通过TypeConverter实现类型转换
 * 该转换器将Date对象与时间戳(Long)相互转换，便于数据库存储和应用层使用
 */
class DateConverter {

    /**
     * 将时间戳(Long)转换为Date对象
     * @param value 毫秒时间戳，如果为null则返回null
     * @return 转换后的Date对象，或null
     * @see TypeConverter Room注解，标记此方法为类型转换器
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    /**
     * 将Date对象转换为毫秒时间戳
     * @param date Date对象，如果为null则返回null
     * @return 毫秒时间戳，或null
     * @see TypeConverter Room注解，标记此方法为类型转换器
     */
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}