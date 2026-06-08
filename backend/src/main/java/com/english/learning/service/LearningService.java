package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.entity.FavoriteWord;
import com.english.learning.entity.LearningRecord;
import com.english.learning.entity.User;
import com.english.learning.mapper.FavoriteWordMapper;
import com.english.learning.mapper.LearningRecordMapper;
import com.english.learning.mapper.TestRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class LearningService {

    private final LearningRecordMapper recordMapper;
    private final FavoriteWordMapper favoriteWordMapper;
    private final TestRecordMapper testRecordMapper;
    private final UserService userService;

    public LearningService(LearningRecordMapper recordMapper, FavoriteWordMapper favoriteWordMapper,
                           TestRecordMapper testRecordMapper, UserService userService) {
        this.recordMapper = recordMapper;
        this.favoriteWordMapper = favoriteWordMapper;
        this.testRecordMapper = testRecordMapper;
        this.userService = userService;
    }

    public void saveOrUpdateRecord(LearningRecord record) {
        List<LearningRecord> list = recordMapper.selectList(
                new LambdaQueryWrapper<LearningRecord>()
                        .eq(LearningRecord::getUserId, record.getUserId())
                        .eq(LearningRecord::getMaterialType, record.getMaterialType())
                        .eq(LearningRecord::getMaterialId, record.getMaterialId())
                        .orderByDesc(LearningRecord::getUpdatedAt)
                        .last("LIMIT 1"));
        LearningRecord existing = list.isEmpty() ? null : list.get(0);

        boolean wasCompleted = existing != null && Boolean.TRUE.equals(existing.getCompleted());
        boolean willComplete = (record.getProgress() != null ? record.getProgress() : 0) >= 100;

        if (existing != null) {
            existing.setProgress(record.getProgress() != null ? record.getProgress() : 0);
            int addDuration = record.getDuration() != null ? record.getDuration() : 0;
            existing.setDuration((existing.getDuration() != null ? existing.getDuration() : 0) + addDuration);
            int progress = record.getProgress() != null ? record.getProgress() : 0;
            if (progress >= 100) {
                existing.setCompleted(true);
                existing.setCompletedAt(LocalDateTime.now());
            } else {
                existing.setCompleted(false);
                existing.setCompletedAt(null);
            }
            recordMapper.updateById(existing);
        } else {
            int progress = record.getProgress() != null ? record.getProgress() : 0;
            if (progress >= 100) {
                record.setCompleted(true);
                record.setCompletedAt(LocalDateTime.now());
            }
            recordMapper.insert(record);
        }

        if (!wasCompleted && willComplete) {
            userService.updateCheckin(record.getUserId());
        }

        log.info("学习记录更新: userId={}, type={}, materialId={}, progress={}",
                record.getUserId(), record.getMaterialType(), record.getMaterialId(), record.getProgress());
    }

    public LearningRecord getRecordStatus(Long userId, String materialType, Long materialId) {
        List<LearningRecord> list = recordMapper.selectList(
                new LambdaQueryWrapper<LearningRecord>()
                        .eq(LearningRecord::getUserId, userId)
                        .eq(LearningRecord::getMaterialType, materialType)
                        .eq(LearningRecord::getMaterialId, materialId)
                        .orderByDesc(LearningRecord::getUpdatedAt)
                        .last("LIMIT 1"));
        return list.isEmpty() ? null : list.get(0);
    }

    public void cancelRecord(Long userId, String materialType, Long materialId) {
        List<LearningRecord> list = recordMapper.selectList(
                new LambdaQueryWrapper<LearningRecord>()
                        .eq(LearningRecord::getUserId, userId)
                        .eq(LearningRecord::getMaterialType, materialType)
                        .eq(LearningRecord::getMaterialId, materialId)
                        .orderByDesc(LearningRecord::getUpdatedAt)
                        .last("LIMIT 1"));
        LearningRecord existing = list.isEmpty() ? null : list.get(0);
        if (existing != null) {
            existing.setCompleted(false);
            existing.setCompletedAt(null);
            existing.setProgress(0);
            recordMapper.updateById(existing);
            log.info("取消已读: userId={}, type={}, materialId={}", userId, materialType, materialId);
        }
    }

    public List<LearningRecord> getRecentRecords(Long userId, int limit) {
        return recordMapper.findRecentByUser(userId, limit);
    }

    public IPage<LearningRecord> pageByUser(Long userId, String materialType, int current, int size) {
        LambdaQueryWrapper<LearningRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearningRecord::getUserId, userId);
        if (materialType != null && !materialType.isEmpty()) {
            wrapper.eq(LearningRecord::getMaterialType, materialType);
        }
        wrapper.orderByDesc(LearningRecord::getUpdatedAt);
        return recordMapper.selectPage(new Page<>(current, size), wrapper);
    }

    public List<Map<String, Object>> getStudyStats(Long userId) {
        return recordMapper.getStudyStats(userId);
    }

    public Map<String, Object> getUserLearningOverview(Long userId) {
        List<Map<String, Object>> stats = recordMapper.getStudyStats(userId);
        Map<String, Object> overview = new java.util.HashMap<>();

        long readingTotal = 0, readingCompleted = 0;
        long listeningTotal = 0, listeningCompleted = 0;

        for (Map<String, Object> stat : stats) {
            String type = (String) stat.get("material_type");
            long total = ((Number) stat.get("total")).longValue();
            long completed = ((Number) stat.get("completed_count")).longValue();

            if ("READING".equals(type)) {
                readingTotal = total;
                readingCompleted = completed;
            } else if ("LISTENING".equals(type)) {
                listeningTotal = total;
                listeningCompleted = completed;
            }
        }

        overview.put("readingTotal", readingTotal);
        overview.put("readingCompleted", readingCompleted);
        overview.put("readingRate", readingTotal > 0 ? Math.round(readingCompleted * 100.0 / readingTotal) : 0);
        overview.put("listeningTotal", listeningTotal);
        overview.put("listeningCompleted", listeningCompleted);
        overview.put("listeningRate", listeningTotal > 0 ? Math.round(listeningCompleted * 100.0 / listeningTotal) : 0);

        long favoriteCount = favoriteWordMapper.selectCount(
                new LambdaQueryWrapper<FavoriteWord>().eq(FavoriteWord::getUserId, userId));
        Integer avgScore = testRecordMapper.getAverageScoreByUser(userId);

        overview.put("readingCount", readingCompleted);
        overview.put("listeningCount", listeningCompleted);
        overview.put("favoriteCount", favoriteCount);
        overview.put("averageScore", avgScore != null ? avgScore : 0);
        overview.put("testCount", testRecordMapper.countByUser(userId));

        User user = userService.getById(userId);
        if (user != null) {
            LocalDate lastCheckin = user.getLastCheckinDate();
            int currentStreak = 0;
            if (lastCheckin != null) {
                LocalDate today = LocalDate.now();
                LocalDate yesterday = today.minusDays(1);
                if (lastCheckin.equals(today) || lastCheckin.equals(yesterday)) {
                    currentStreak = user.getCurrentStreak() != null ? user.getCurrentStreak() : 0;
                }
            }
            overview.put("currentStreak", currentStreak);
            overview.put("maxStreak", user.getMaxStreak() != null ? user.getMaxStreak() : 0);
            overview.put("lastCheckinDate", user.getLastCheckinDate() != null ? user.getLastCheckinDate().toString() : null);
        } else {
            overview.put("currentStreak", 0);
            overview.put("maxStreak", 0);
            overview.put("lastCheckinDate", null);
        }

        return overview;
    }
}
