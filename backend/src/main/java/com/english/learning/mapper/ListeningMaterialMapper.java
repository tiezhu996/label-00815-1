package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.entity.ListeningMaterial;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ListeningMaterialMapper extends BaseMapper<ListeningMaterial> {

    @Select("<script>" +
            "SELECT lm.*, vl.name as level_name, c.name as category_name, " +
            "(SELECT COUNT(*) FROM question q WHERE q.material_type='LISTENING' AND q.material_id=lm.id) as question_count " +
            "FROM listening_material lm " +
            "LEFT JOIN vocabulary_level vl ON lm.level_id = vl.id " +
            "LEFT JOIN category c ON lm.category_id = c.id " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'> AND (lm.title LIKE CONCAT('%',#{keyword},'%') OR lm.tags LIKE CONCAT('%',#{keyword},'%'))</if> " +
            "<if test='levelId != null'> AND lm.level_id = #{levelId}</if> " +
            "<if test='categoryId != null'> AND lm.category_id = #{categoryId}</if> " +
            "<if test='status != null'> AND lm.status = #{status}</if> " +
            "ORDER BY lm.id DESC" +
            "</script>")
    IPage<ListeningMaterial> selectPageWithDetails(Page<ListeningMaterial> page,
                                                    @Param("keyword") String keyword,
                                                    @Param("levelId") Long levelId,
                                                    @Param("categoryId") Long categoryId,
                                                    @Param("status") Integer status);

    @Select("SELECT COUNT(*) FROM listening_material WHERE status = 1")
    long countPublished();
}
