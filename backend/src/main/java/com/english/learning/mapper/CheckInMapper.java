package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.english.learning.entity.CheckIn;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CheckInMapper extends BaseMapper<CheckIn> {

    /**
     * 写入当天打卡记录，若当日已存在则忽略（依赖 (user_id, check_date) 唯一约束）。
     */
    @Insert("INSERT INTO check_in (user_id, check_date, created_at) " +
            "VALUES (#{userId}, #{checkDate}, CURRENT_TIMESTAMP) " +
            "ON CONFLICT (user_id, check_date) DO NOTHING")
    int insertIfAbsent(@Param("userId") Long userId, @Param("checkDate") LocalDate checkDate);

    @Select("SELECT check_date FROM check_in WHERE user_id = #{userId} ORDER BY check_date DESC")
    List<LocalDate> findDatesByUser(@Param("userId") Long userId);

    @Select("SELECT COUNT(DISTINCT user_id) FROM check_in WHERE check_date = CURRENT_DATE")
    long countTodayCheckInUsers();
}
