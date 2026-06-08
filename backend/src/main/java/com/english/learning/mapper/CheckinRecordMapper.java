package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.english.learning.entity.CheckinRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CheckinRecordMapper extends BaseMapper<CheckinRecord> {

    @Select("SELECT checkin_date FROM checkin_record " +
            "WHERE user_id = #{userId} " +
            "ORDER BY checkin_date")
    List<LocalDate> getDatesByUser(@Param("userId") Long userId);

    @Select("SELECT COUNT(DISTINCT user_id) FROM checkin_record " +
            "WHERE checkin_date = CURRENT_DATE")
    long countTodayCheckinUsers();
}
