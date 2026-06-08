package com.english.learning.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.english.learning.common.Result;
import com.english.learning.entity.Vocabulary;
import com.english.learning.entity.VocabularyLevel;
import com.english.learning.service.VocabularyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/admin/vocabulary")
public class AdminVocabularyController {

    private final VocabularyService vocabularyService;

    public AdminVocabularyController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    @GetMapping
    public Result<IPage<Vocabulary>> list(@RequestParam(defaultValue = "1") int current,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) Long levelId,
                                          @RequestParam(required = false) Integer status) {
        return Result.success(vocabularyService.pageVocabulary(current, size, keyword, levelId, status));
    }

    @GetMapping("/levels")
    public Result<List<VocabularyLevel>> getLevels() {
        return Result.success(vocabularyService.getAllLevels());
    }

    @GetMapping("/{id}")
    public Result<Vocabulary> getById(@PathVariable Long id) {
        return Result.success(vocabularyService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody Vocabulary vocabulary) {
        vocabularyService.save(vocabulary);
        return Result.success();
    }

    @PutMapping("/batch-audit")
    public Result<Void> batchAudit(@RequestBody java.util.Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        java.util.List<Number> idList = (java.util.List<Number>) body.get("ids");
        String statusStr = (String) body.get("status");
        if (idList == null || idList.isEmpty()) {
            return Result.error("请选择要审核的词汇");
        }
        int statusInt = "APPROVED".equalsIgnoreCase(statusStr) ? 1 : "REJECTED".equalsIgnoreCase(statusStr) ? 2 : 0;
        if (statusInt == 0) {
            return Result.error("状态参数无效");
        }
        java.util.List<Long> ids = new java.util.ArrayList<>();
        for (Number n : idList) {
            ids.add(n.longValue());
        }
        int updated = vocabularyService.batchUpdateStatus(ids, statusInt);
        if (updated == 0) {
            return Result.error("仅允许审核待审核词汇，当前所选记录不可重复审核");
        }
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Vocabulary vocabulary) {
        vocabulary.setId(id);
        // 编辑词汇后需重新审核
        vocabulary.setStatus(0);
        vocabularyService.update(vocabulary);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        vocabularyService.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        vocabularyService.updateStatus(id, status);
        return Result.success();
    }
}
