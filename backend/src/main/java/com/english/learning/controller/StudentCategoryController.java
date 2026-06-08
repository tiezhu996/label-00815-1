package com.english.learning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.english.learning.common.Result;
import com.english.learning.entity.Category;
import com.english.learning.mapper.CategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/student/categories")
public class StudentCategoryController {

    private final CategoryMapper categoryMapper;

    public StudentCategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    /**
     * 学生端分类选项接口（下拉筛选使用）
     * @param type 分类类型：READING | LISTENING | VOCABULARY
     */
    @GetMapping("/options")
    public Result<List<Category>> options(@RequestParam(required = false) String type) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Category::getType, type);
        }
        wrapper.orderByAsc(Category::getSortOrder);
        return Result.success(categoryMapper.selectList(wrapper));
    }
}
