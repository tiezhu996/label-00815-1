package com.english.learning.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.english.learning.common.Result;
import com.english.learning.entity.ListeningMaterial;
import com.english.learning.entity.User;
import com.english.learning.mapper.UserMapper;
import com.english.learning.service.ListeningService;
import com.english.learning.service.MatchingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/student/listening")
public class StudentListeningController {

    private final ListeningService listeningService;
    private final MatchingService matchingService;
    private final UserMapper userMapper;

    public StudentListeningController(ListeningService listeningService, MatchingService matchingService,
                                      UserMapper userMapper) {
        this.listeningService = listeningService;
        this.matchingService = matchingService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public Result<IPage<ListeningMaterial>> list(@RequestParam(defaultValue = "1") int current,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) Long levelId,
                                                  @RequestParam(required = false) Long categoryId) {
        return Result.success(listeningService.page(current, size, keyword, levelId, categoryId, 1));
    }

    @GetMapping("/{id}")
    public Result<ListeningMaterial> getDetail(@PathVariable Long id) {
        return Result.success(listeningService.getDetailForListen(id));
    }

    @GetMapping({ "/recommend", "/recommended" })
    public Result<List<ListeningMaterial>> recommend(Authentication auth,
                                                      @RequestParam(defaultValue = "6") int limit) {
        Long userId = auth != null && auth.getPrincipal() != null ? (Long) auth.getPrincipal() : null;
        User user = userId != null ? userMapper.selectById(userId) : null;
        String level = user != null && user.getVocabularyLevel() != null ? user.getVocabularyLevel() : "MIDDLE_SCHOOL";
        return Result.success(matchingService.recommendListening(userId, level, limit));
    }
}
