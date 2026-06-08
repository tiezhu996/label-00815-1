package com.english.learning.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.english.learning.common.Result;
import com.english.learning.entity.Question;
import com.english.learning.service.TestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/admin/questions")
public class AdminQuestionController {

    private final TestService testService;

    public AdminQuestionController(TestService testService) {
        this.testService = testService;
    }

    /** 分页列表：current, size, keyword, type, materialType, difficulty 均可选 */
    @GetMapping
    public Result<IPage<Question>> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String materialType,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) Integer difficulty) {
        return Result.success(testService.pageQuestions(current, size, keyword, type, materialType, materialId, difficulty));
    }

    @GetMapping("/by-material")
    public Result<List<Question>> listByMaterial(@RequestParam String materialType, @RequestParam Long materialId) {
        return Result.success(testService.getQuestions(materialType, materialId));
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody Question question) {
        testService.saveQuestion(question);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Question question) {
        question.setId(id);
        testService.updateQuestion(question);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        testService.deleteQuestion(id);
        return Result.success();
    }
}
