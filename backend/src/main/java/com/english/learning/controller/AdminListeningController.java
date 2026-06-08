package com.english.learning.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.english.learning.common.Result;
import com.english.learning.entity.ListeningMaterial;
import com.english.learning.service.ListeningService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/admin/listening")
public class AdminListeningController {

    private final ListeningService listeningService;

    public AdminListeningController(ListeningService listeningService) {
        this.listeningService = listeningService;
    }

    @GetMapping
    public Result<IPage<ListeningMaterial>> list(@RequestParam(defaultValue = "1") int current,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) Long levelId,
                                                  @RequestParam(required = false) Long categoryId,
                                                  @RequestParam(required = false) Integer status) {
        return Result.success(listeningService.page(current, size, keyword, levelId, categoryId, status));
    }

    @GetMapping("/{id}")
    public Result<ListeningMaterial> getById(@PathVariable Long id) {
        return Result.success(listeningService.getById(id));
    }

    @PostMapping("/upload-audio")
    public Result<String> uploadAudio(@RequestParam("file") MultipartFile file) {
        String url = listeningService.uploadAudio(file);
        return Result.success("上传成功", url);
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody ListeningMaterial material, Authentication auth) {
        material.setCreatedBy((Long) auth.getPrincipal());
        listeningService.save(material);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ListeningMaterial material) {
        material.setId(id);
        listeningService.update(material);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        listeningService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        listeningService.updateStatus(id, 1);
        return Result.success("发布成功", null);
    }

    @PutMapping("/{id}/unpublish")
    public Result<Void> unpublish(@PathVariable Long id) {
        listeningService.updateStatus(id, 2);
        return Result.success("已下架", null);
    }
}
