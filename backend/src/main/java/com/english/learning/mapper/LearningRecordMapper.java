package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.english.learning.entity.LearningRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface LearningRecordMapper extends BaseMapper<LearningRecord> {

    @Select("SELECT lr.*, " +
            "CASE WHEN lr.material_type = 'READING' THEN rm.title " +
            "     WHEN lr.material_type = 'LISTENING' THEN lm.title END as material_title " +
            "FROM learning_record lr " +
            "LEFT JOIN reading_material rm ON lr.material_type = 'READING' AND lr.material_id = rm.id " +
            "LEFT JOIN listening_material lm ON lr.material_type = 'LISTENING' AND lr.material_id = lm.id " +
            "WHERE lr.user_id = #{userId} " +
            "ORDER BY lr.updated_at DESC LIMIT #{limit}")
    List<LearningRecord> findRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);

    @Select("SELECT material_type, COUNT(*) as total, " +
            "SUM(CASE WHEN completed = TRUE THEN 1 ELSE 0 END) as completed_count " +
            "FROM learning_record WHERE user_id = #{userId} " +
            "GROUP BY material_type")
    List<Map<String, Object>> getStudyStats(@Param("userId") Long userId);

    @Select("SELECT ROUND(AVG(CASE WHEN completed = TRUE THEN 100 ELSE progress END)::numeric, 1) " +
            "FROM learning_record WHERE material_type = #{type}")
    Double getAverageCompletion(@Param("type") String type);

    @Select("SELECT vl.name as level_name, COUNT(*) as count FROM learning_record lr " +
            "JOIN reading_material rm ON lr.material_type = 'READING' AND lr.material_id = rm.id " +
            "JOIN vocabulary_level vl ON rm.level_id = vl.id " +
            "WHERE lr.completed = TRUE " +
            "GROUP BY vl.name, vl.id ORDER BY vl.id")
    List<Map<String, Object>> getLearningByLevel();
}
