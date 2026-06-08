package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.entity.Vocabulary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface VocabularyMapper extends BaseMapper<Vocabulary> {

    @Select("<script>" +
            "SELECT v.*, vl.name as level_name FROM vocabulary v " +
            "LEFT JOIN vocabulary_level vl ON v.level_id = vl.id " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'> AND (v.word LIKE CONCAT('%',#{keyword},'%') OR v.meaning LIKE CONCAT('%',#{keyword},'%'))</if> " +
            "<if test='levelId != null'> AND v.level_id = #{levelId}</if> " +
            "<if test='status != null'> AND v.status = #{status}</if> " +
            "ORDER BY v.id DESC" +
            "</script>")
    IPage<Vocabulary> selectPageWithLevel(Page<Vocabulary> page,
                                          @Param("keyword") String keyword,
                                          @Param("levelId") Long levelId,
                                          @Param("status") Integer status);

    @Select("SELECT v.* FROM vocabulary v WHERE v.level_id = #{levelId} AND v.status = 1 ORDER BY RANDOM() LIMIT #{limit}")
    List<Vocabulary> findRandomByLevel(@Param("levelId") Long levelId, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM vocabulary WHERE status = 1")
    long countApproved();
}
