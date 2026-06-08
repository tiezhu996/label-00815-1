package com.english.learning.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.english.learning.common.Result;
import com.english.learning.entity.ReadingMaterial;
import com.english.learning.service.ReadingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/admin/reading")
public class AdminReadingController {

    private final ReadingService readingService;

    public AdminReadingController(ReadingService readingService) {
        this.readingService = readingService;
    }

    @GetMapping
    public Result<IPage<ReadingMaterial>> list(@RequestParam(defaultValue = "1") int current,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Long levelId,
                                               @RequestParam(required = false) Long categoryId,
                                               @RequestParam(required = false) Integer status) {
        return Result.success(readingService.page(current, size, keyword, levelId, categoryId, status));
    }

    @GetMapping("/{id}")
    public Result<ReadingMaterial> getById(@PathVariable Long id) {
        return Result.success(readingService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody ReadingMaterial material, Authentication auth) {
        material.setCreatedBy((Long) auth.getPrincipal());
        readingService.save(material);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ReadingMaterial material) {
        material.setId(id);
        readingService.update(material);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        readingService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        readingService.updateStatus(id, 1);
        return Result.success("发布成功", null);
    }

    @PutMapping("/{id}/unpublish")
    public Result<Void> unpublish(@PathVariable Long id) {
        readingService.updateStatus(id, 2);
        return Result.success("已下架", null);
    }
}
