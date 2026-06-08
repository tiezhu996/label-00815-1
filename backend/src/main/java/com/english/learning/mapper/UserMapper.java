package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.english.learning.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT COUNT(*) FROM sys_user WHERE role = 'STUDENT' AND status = 1")
    long countActiveStudents();

    @Select("SELECT COUNT(DISTINCT user_id) FROM learning_record WHERE DATE(created_at) = CURRENT_DATE")
    long countTodayActiveStudents();

    @Select("SELECT DATE(created_at) as date, COUNT(DISTINCT user_id) as count " +
            "FROM learning_record WHERE created_at >= CURRENT_DATE - ((#{days})::integer * INTERVAL '1 day') " +
            "GROUP BY DATE(created_at) ORDER BY date")
    List<Map<String, Object>> getDailyActiveUsers(@Param("days") int days);

    @Select("SELECT COUNT(*) FROM sys_user WHERE last_checkin_date = CURRENT_DATE AND role = 'STUDENT' AND status = 1")
    long countTodayCheckinUsers();
}
