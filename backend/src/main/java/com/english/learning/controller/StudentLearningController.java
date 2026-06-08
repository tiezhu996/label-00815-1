package com.english.learning.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.english.learning.common.Result;
import com.english.learning.dto.SubmitTestRequest;
import com.english.learning.entity.*;
import com.english.learning.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/student")
public class StudentLearningController {

    private final LearningService learningService;
    private final TestService testService;
    private final FavoriteService favoriteService;
    private final VocabularyService vocabularyService;
    private final UserService userService;
    private final CheckinService checkinService;

    public StudentLearningController(LearningService learningService, TestService testService,
                                     FavoriteService favoriteService, VocabularyService vocabularyService,
                                     UserService userService, CheckinService checkinService) {
        this.learningService = learningService;
        this.testService = testService;
        this.favoriteService = favoriteService;
        this.vocabularyService = vocabularyService;
        this.userService = userService;
        this.checkinService = checkinService;
    }

    // === 学习记录 ===
    @PostMapping("/learning/record")
    public Result<Void> saveRecord(Authentication auth, @RequestBody LearningRecord record) {
        record.setUserId((Long) auth.getPrincipal());
        learningService.saveOrUpdateRecord(record);
        return Result.success();
    }

    @GetMapping("/learning/status")
    public Result<LearningRecord> getLearningStatus(Authentication auth,
                                                     @RequestParam String materialType,
                                                     @RequestParam Long materialId) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(learningService.getRecordStatus(userId, materialType, materialId));
    }

    @DeleteMapping("/learning/record")
    public Result<Void> cancelLearning(Authentication auth,
                                        @RequestParam String materialType,
                                        @RequestParam Long materialId) {
        Long userId = (Long) auth.getPrincipal();
        learningService.cancelRecord(userId, materialType, materialId);
        return Result.success();
    }

    @GetMapping("/learning/recent")
    public Result<List<LearningRecord>> recentRecords(Authentication auth,
                                                       @RequestParam(defaultValue = "10") int limit) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(learningService.getRecentRecords(userId, limit));
    }

    @GetMapping("/learning/records")
    public Result<IPage<LearningRecord>> learningRecords(Authentication auth,
                                                          @RequestParam(defaultValue = "1") int current,
                                                          @RequestParam(defaultValue = "10") int size,
                                                          @RequestParam(required = false) String materialType) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(learningService.pageByUser(userId, materialType, current, size));
    }

    @GetMapping("/learning/overview")
    public Result<Map<String, Object>> learningOverview(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(learningService.getUserLearningOverview(userId));
    }

    @GetMapping("/checkin/stats")
    public Result<Map<String, Object>> checkinStats(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(checkinService.getCheckinStats(userId));
    }

    // === 测试 ===
    @GetMapping("/test/questions")
    public Result<List<Question>> getQuestions(@RequestParam String materialType, @RequestParam Long materialId) {
        List<Question> questions = testService.getQuestions(materialType, materialId);
        // 隐藏正确答案
        questions.forEach(q -> {
            q.setCorrectAnswer(null);
            q.setExplanation(null);
        });
        return Result.success(questions);
    }

    @PostMapping("/test/submit")
    public Result<TestRecord> submitTest(Authentication auth, @Valid @RequestBody SubmitTestRequest request) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(testService.submitTest(userId, request));
    }

    @PostMapping("/test/record")
    public Result<TestRecord> saveTestRecord(Authentication auth, @RequestBody TestRecord record) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(testService.saveRecord(userId, record));
    }

    @GetMapping("/test/status")
    public Result<Boolean> getTestStatus(Authentication auth,
                                          @RequestParam String materialType,
                                          @RequestParam Long materialId) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(testService.hasCompleted(userId, materialType, materialId));
    }

    @GetMapping("/test/recent")
    public Result<List<TestRecord>> recentTests(Authentication auth,
                                                 @RequestParam(defaultValue = "10") int limit) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(testService.getRecentRecords(userId, limit));
    }

    @GetMapping("/test/records")
    public Result<Map<String, Object>> testRecords(Authentication auth,
                                                    @RequestParam(defaultValue = "1") int current,
                                                    @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(testService.getTestRecordsPage(userId, current, size));
    }

    // === 词汇收藏 ===
    @PostMapping("/favorites")
    public Result<Void> addFavorite(Authentication auth,
                                     @RequestParam Long vocabularyId,
                                     @RequestParam(required = false) String note) {
        Long userId = (Long) auth.getPrincipal();
        favoriteService.addFavorite(userId, vocabularyId, note);
        return Result.success();
    }

    @DeleteMapping("/favorites/{vocabularyId}")
    public Result<Void> removeFavorite(Authentication auth, @PathVariable Long vocabularyId) {
        Long userId = (Long) auth.getPrincipal();
        favoriteService.removeFavorite(userId, vocabularyId);
        return Result.success();
    }

    @GetMapping("/favorites")
    public Result<IPage<FavoriteWord>> listFavorites(Authentication auth,
                                                      @RequestParam(defaultValue = "1") int current,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      @RequestParam(required = false) String mastered) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(favoriteService.pageFavorites(userId, current, size, mastered));
    }

    @PutMapping("/favorites/{id}/mastered")
    public Result<Void> toggleMastered(@PathVariable Long id, @RequestParam Boolean mastered) {
        favoriteService.toggleMastered(id, mastered);
        return Result.success();
    }

    @GetMapping("/favorites/check/{vocabularyId}")
    public Result<Boolean> checkFavorited(Authentication auth, @PathVariable Long vocabularyId) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(favoriteService.isFavorited(userId, vocabularyId));
    }

    // === 词汇查询 ===
    @GetMapping("/vocabulary/search")
    public Result<Vocabulary> searchWord(@RequestParam String word) {
        return Result.success(vocabularyService.searchWord(word));
    }

    @GetMapping("/vocabulary/fuzzy")
    public Result<List<Vocabulary>> fuzzySearch(@RequestParam String keyword) {
        return Result.success(vocabularyService.fuzzySearch(keyword));
    }

    @GetMapping("/vocabulary/levels")
    public Result<List<VocabularyLevel>> getLevels() {
        return Result.success(vocabularyService.getAllLevels());
    }

    // === 个人中心 ===
    @GetMapping("/profile")
    public Result<User> getProfile(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(userService.getById(userId));
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(Authentication auth, @RequestBody User profile) {
        Long userId = (Long) auth.getPrincipal();
        userService.updateProfile(userId, profile);
        return Result.success();
    }
}
