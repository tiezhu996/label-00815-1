package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.english.learning.entity.TestRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface TestRecordMapper extends BaseMapper<TestRecord> {

    @Select("SELECT tr.*, " +
            "CASE WHEN tr.material_type = 'READING' THEN rm.title " +
            "     WHEN tr.material_type = 'LISTENING' THEN lm.title END as material_title " +
            "FROM test_record tr " +
            "LEFT JOIN reading_material rm ON tr.material_type = 'READING' AND tr.material_id = rm.id " +
            "LEFT JOIN listening_material lm ON tr.material_type = 'LISTENING' AND tr.material_id = lm.id " +
            "WHERE tr.user_id = #{userId} " +
            "ORDER BY tr.created_at DESC LIMIT #{limit}")
    List<TestRecord> findRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM test_record WHERE user_id = #{userId}")
    long countByUser(@Param("userId") Long userId);

    @Select("SELECT COALESCE(ROUND(AVG(earned_score * 100.0 / NULLIF(total_score, 0))::numeric, 0), 0) FROM test_record WHERE user_id = #{userId}")
    Integer getAverageScoreByUser(@Param("userId") Long userId);

    @Select("SELECT tr.*, " +
            "CASE WHEN tr.material_type = 'READING' THEN rm.title " +
            "     WHEN tr.material_type = 'LISTENING' THEN lm.title END as material_title " +
            "FROM test_record tr " +
            "LEFT JOIN reading_material rm ON tr.material_type = 'READING' AND tr.material_id = rm.id " +
            "LEFT JOIN listening_material lm ON tr.material_type = 'LISTENING' AND tr.material_id = lm.id " +
            "WHERE tr.user_id = #{userId} " +
            "ORDER BY tr.created_at DESC LIMIT #{size} OFFSET #{offset}")
    List<TestRecord> findPageByUser(@Param("userId") Long userId, @Param("offset") int offset, @Param("size") int size);

    @Select("SELECT " +
            "CASE WHEN (earned_score * 100 / NULLIF(total_score, 0)) >= 90 THEN '优秀(90-100)' " +
            "     WHEN (earned_score * 100 / NULLIF(total_score, 0)) >= 70 THEN '良好(70-89)' " +
            "     WHEN (earned_score * 100 / NULLIF(total_score, 0)) >= 60 THEN '及格(60-69)' " +
            "     ELSE '不及格(<60)' END as score_range, " +
            "COUNT(*) as count FROM test_record " +
            "GROUP BY score_range ORDER BY score_range")
    List<Map<String, Object>> getScoreDistribution();
}
