package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.english.learning.entity.CheckinRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface CheckinRecordMapper extends BaseMapper<CheckinRecord> {

    @Select("SELECT COUNT(*) FROM checkin_record WHERE user_id = #{userId} AND checkin_date = #{date}")
    int countByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Select("SELECT COUNT(DISTINCT user_id) FROM checkin_record WHERE checkin_date = CURRENT_DATE")
    long countTodayCheckinUsers();
}
