package com.english.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.entity.FavoriteWord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FavoriteWordMapper extends BaseMapper<FavoriteWord> {

    @Select("<script>" +
            "SELECT fw.*, v.word, v.phonetic, v.meaning FROM favorite_word fw " +
            "JOIN vocabulary v ON fw.vocabulary_id = v.id " +
            "WHERE fw.user_id = #{userId} " +
            "<if test='mastered == \"true\"'> AND fw.mastered = TRUE</if> " +
            "<if test='mastered == \"false\"'> AND fw.mastered = FALSE</if> " +
            "ORDER BY fw.created_at DESC" +
            "</script>")
    IPage<FavoriteWord> selectPageWithWord(Page<FavoriteWord> page, @Param("userId") Long userId, @Param("mastered") String mastered);

    @Select("SELECT ROUND(SUM(CASE WHEN mastered = TRUE THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(*), 0), 1) " +
            "FROM favorite_word")
    Double getAverageMastery();
}
