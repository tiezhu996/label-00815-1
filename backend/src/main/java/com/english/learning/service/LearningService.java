package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.entity.FavoriteWord;
import com.english.learning.entity.LearningRecord;
import com.english.learning.mapper.CheckInMapper;
import com.english.learning.mapper.FavoriteWordMapper;
import com.english.learning.mapper.LearningRecordMapper;
import com.english.learning.mapper.TestRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class LearningService {

    private final LearningRecordMapper recordMapper;
    private final FavoriteWordMapper favoriteWordMapper;
    private final TestRecordMapper testRecordMapper;
    private final CheckInMapper checkInMapper;

    public LearningService(LearningRecordMapper recordMapper, FavoriteWordMapper favoriteWordMapper,
                           TestRecordMapper testRecordMapper, CheckInMapper checkInMapper) {
        this.recordMapper = recordMapper;
        this.favoriteWordMapper = favoriteWordMapper;
        this.testRecordMapper = testRecordMapper;
        this.checkInMapper = checkInMapper;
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

        boolean nowCompleted = false;

        if (existing != null) {
            boolean wasCompleted = Boolean.TRUE.equals(existing.getCompleted());
            existing.setProgress(record.getProgress() != null ? record.getProgress() : 0);
            int addDuration = record.getDuration() != null ? record.getDuration() : 0;
            existing.setDuration((existing.getDuration() != null ? existing.getDuration() : 0) + addDuration);
            int progress = record.getProgress() != null ? record.getProgress() : 0;
            if (progress >= 100) {
                existing.setCompleted(true);
                existing.setCompletedAt(LocalDateTime.now());
                nowCompleted = !wasCompleted;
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
                nowCompleted = true;
            }
            recordMapper.insert(record);
        }
        log.info("学习记录更新: userId={}, type={}, materialId={}, progress={}",
                record.getUserId(), record.getMaterialType(), record.getMaterialId(), record.getProgress());

        // 完成阅读或听力即写入当天打卡记录（同一天重复完成不会重复写入）
        if (nowCompleted) {
            int rows = checkInMapper.insertIfAbsent(record.getUserId(), LocalDate.now());
            if (rows > 0) {
                log.info("打卡记录写入: userId={}, date={}", record.getUserId(), LocalDate.now());
            }
        }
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

        Map<String, Object> streak = getCheckInStreak(userId);
        overview.put("currentStreak", streak.get("currentStreak"));
        overview.put("longestStreak", streak.get("longestStreak"));
        overview.put("checkedInToday", streak.get("checkedInToday"));

        return overview;
    }

    /**
     * 计算连续打卡天数与历史最长记录。
     * 数据来源：check_in 表（用户每完成一次阅读或听力，由后端写入当日打卡记录）。
     * 当前连续：从最近一次打卡日往前回溯，若最近打卡为今天或昨天则形成有效连续，否则视为已中断（current=0）。
     */
    public Map<String, Object> getCheckInStreak(Long userId) {
        List<LocalDate> dates = checkInMapper.findDatesByUser(userId);
        Map<String, Object> result = new java.util.HashMap<>();
        if (dates == null || dates.isEmpty()) {
            result.put("currentStreak", 0);
            result.put("longestStreak", 0);
            result.put("checkedInToday", false);
            return result;
        }

        LocalDate today = LocalDate.now();
        boolean checkedInToday = dates.contains(today);

        // 计算历史最长连续
        int longest = 1;
        int run = 1;
        // dates 已按 DESC 排序，遍历计算最长连续段
        for (int i = 1; i < dates.size(); i++) {
            LocalDate prev = dates.get(i - 1);
            LocalDate cur = dates.get(i);
            if (prev.minusDays(1).equals(cur)) {
                run++;
                if (run > longest) longest = run;
            } else {
                run = 1;
            }
        }

        // 计算当前连续
        int current = 0;
        LocalDate latest = dates.get(0);
        if (latest.equals(today) || latest.equals(today.minusDays(1))) {
            current = 1;
            for (int i = 1; i < dates.size(); i++) {
                LocalDate prev = dates.get(i - 1);
                LocalDate cur = dates.get(i);
                if (prev.minusDays(1).equals(cur)) {
                    current++;
                } else {
                    break;
                }
            }
        }

        result.put("currentStreak", current);
        result.put("longestStreak", Math.max(longest, current));
        result.put("checkedInToday", checkedInToday);
        return result;
    }
}
