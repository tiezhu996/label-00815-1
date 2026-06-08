package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.entity.ReadingMaterial;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReadingMaterialMapper extends BaseMapper<ReadingMaterial> {

    @Select("<script>" +
            "SELECT rm.*, vl.name as level_name, c.name as category_name, " +
            "(SELECT COUNT(*) FROM question q WHERE q.material_type='READING' AND q.material_id=rm.id) as question_count " +
            "FROM reading_material rm " +
            "LEFT JOIN vocabulary_level vl ON rm.level_id = vl.id " +
            "LEFT JOIN category c ON rm.category_id = c.id " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'> AND (rm.title LIKE CONCAT('%',#{keyword},'%') OR rm.tags LIKE CONCAT('%',#{keyword},'%'))</if> " +
            "<if test='levelId != null'> AND rm.level_id = #{levelId}</if> " +
            "<if test='categoryId != null'> AND rm.category_id = #{categoryId}</if> " +
            "<if test='status != null'> AND rm.status = #{status}</if> " +
            "ORDER BY rm.id DESC" +
            "</script>")
    IPage<ReadingMaterial> selectPageWithDetails(Page<ReadingMaterial> page,
                                                  @Param("keyword") String keyword,
                                                  @Param("levelId") Long levelId,
                                                  @Param("categoryId") Long categoryId,
                                                  @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM reading_material WHERE status = 1")
    long countPublished();

    @Select("SELECT vl.name as level_name, COUNT(*) as count FROM reading_material rm " +
            "JOIN vocabulary_level vl ON rm.level_id = vl.id WHERE rm.status = 1 " +
            "GROUP BY vl.name ORDER BY vl.id")
    List<Map<String, Object>> countByLevel();
}
