package com.english.learning.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.english.learning.common.Result;
import com.english.learning.entity.ReadingMaterial;
import com.english.learning.entity.User;
import com.english.learning.mapper.UserMapper;
import com.english.learning.service.MatchingService;
import com.english.learning.service.ReadingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/student/reading")
public class StudentReadingController {

    private final ReadingService readingService;
    private final MatchingService matchingService;
    private final UserMapper userMapper;

    public StudentReadingController(ReadingService readingService, MatchingService matchingService,
                                    UserMapper userMapper) {
        this.readingService = readingService;
        this.matchingService = matchingService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public Result<IPage<ReadingMaterial>> list(@RequestParam(defaultValue = "1") int current,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Long levelId,
                                               @RequestParam(required = false) Long categoryId) {
        return Result.success(readingService.page(current, size, keyword, levelId, categoryId, 1));
    }

    @GetMapping("/{id}")
    public Result<ReadingMaterial> getDetail(@PathVariable Long id) {
        return Result.success(readingService.getDetailForRead(id));
    }

    @GetMapping({ "/recommend", "/recommended" })
    public Result<List<ReadingMaterial>> recommend(Authentication auth,
                                                    @RequestParam(defaultValue = "6") int limit) {
        Long userId = auth != null && auth.getPrincipal() != null ? (Long) auth.getPrincipal() : null;
        User user = userId != null ? userMapper.selectById(userId) : null;
        String level = user != null && user.getVocabularyLevel() != null ? user.getVocabularyLevel() : "MIDDLE_SCHOOL";
        return Result.success(matchingService.recommendReading(userId, level, limit));
    }
}
