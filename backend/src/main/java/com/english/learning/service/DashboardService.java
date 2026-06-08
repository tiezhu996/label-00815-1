package com.english.learning.service;

import com.english.learning.dto.DashboardStats;
import com.english.learning.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DashboardService {

    private final UserMapper userMapper;
    private final VocabularyMapper vocabularyMapper;
    private final ReadingMaterialMapper readingMapper;
    private final ListeningMaterialMapper listeningMapper;
    private final LearningRecordMapper recordMapper;
    private final FavoriteWordMapper favoriteMapper;
    private final TestRecordMapper testRecordMapper;
    private final CheckinService checkinService;

    public DashboardService(UserMapper userMapper, VocabularyMapper vocabularyMapper,
                            ReadingMaterialMapper readingMapper, ListeningMaterialMapper listeningMapper,
                            LearningRecordMapper recordMapper, FavoriteWordMapper favoriteMapper,
                            TestRecordMapper testRecordMapper, CheckinService checkinService) {
        this.userMapper = userMapper;
        this.vocabularyMapper = vocabularyMapper;
        this.readingMapper = readingMapper;
        this.listeningMapper = listeningMapper;
        this.recordMapper = recordMapper;
        this.favoriteMapper = favoriteMapper;
        this.testRecordMapper = testRecordMapper;
        this.checkinService = checkinService;
    }

    /** 供仪表盘分接口：统计概览，前端需要 totalUsers, totalVocabulary, totalReading, totalListening */
    public Map<String, Object> getStatistics() {
        Map<String, Object> m = new HashMap<>();
        m.put("totalUsers", userMapper.countActiveStudents());
        m.put("totalVocabulary", vocabularyMapper.countApproved());
        m.put("totalReading", readingMapper.countPublished());
        m.put("totalListening", listeningMapper.countPublished());
        return m;
    }

    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();

        stats.setTotalStudents(userMapper.countActiveStudents());
        stats.setTotalVocabulary(vocabularyMapper.countApproved());
        stats.setTotalReadingMaterials(readingMapper.countPublished());
        stats.setTotalListeningMaterials(listeningMapper.countPublished());
        stats.setTodayActiveStudents(userMapper.countTodayActiveStudents());

        Double readingCompletion = recordMapper.getAverageCompletion("READING");
        stats.setAverageReadingCompletion(readingCompletion != null ? readingCompletion : 0);

        Double listeningCompletion = recordMapper.getAverageCompletion("LISTENING");
        stats.setAverageListeningCompletion(listeningCompletion != null ? listeningCompletion : 0);

        Double vocabMastery = favoriteMapper.getAverageMastery();
        stats.setAverageVocabularyMastery(vocabMastery != null ? vocabMastery : 0);

        stats.setDailyActiveUsers(userMapper.getDailyActiveUsers(30));
        stats.setLearningByLevel(recordMapper.getLearningByLevel());
        stats.setTestScoreDistribution(testRecordMapper.getScoreDistribution());

        return stats;
    }

    /** 供仪表盘分接口：最近 N 天每日活跃，返回 { dates: [], values: [] } */
    public Map<String, Object> getDailyActive(int days) {
        List<Map<String, Object>> rows = userMapper.getDailyActiveUsers(days <= 0 ? 7 : days);
        List<String> dates = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Object d = row.get("date");
            Object c = row.get("count");
            dates.add(d != null ? d.toString() : "");
            values.add(c instanceof Number ? (Number) c : 0);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("values", values);
        return result;
    }

    /** 供仪表盘分接口：各等级完成数，前端饼图需 [{ name, value }] */
    public List<Map<String, Object>> getLevelCompletion() {
        List<Map<String, Object>> rows = recordMapper.getLearningByLevel();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String name = row.get("level_name") != null ? row.get("level_name").toString() : "";
            Object c = row.get("count");
            int value = c instanceof Number ? ((Number) c).intValue() : 0;
            Map<String, Object> item = new HashMap<>();
            item.put("name", name);
            item.put("value", value);
            list.add(item);
        }
        return list;
    }

    /** 供仪表盘分接口：成绩分布，前端柱状图需 { ranges: [], values: [] } */
    public Map<String, Object> getScoreDistribution() {
        List<Map<String, Object>> rows = testRecordMapper.getScoreDistribution();
        List<String> ranges = new ArrayList<>();
        List<Number> values = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Object r = row.get("score_range");
            Object c = row.get("count");
            ranges.add(r != null ? r.toString() : "");
            values.add(c instanceof Number ? (Number) c : 0);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("ranges", ranges);
        result.put("values", values);
        return result;
    }

    /** 最近活动（占位：暂无活动表时返回空列表） */
    public List<Map<String, Object>> getRecentActivities(int size) {
        return new ArrayList<>();
    }

    public Map<String, Object> getTodayCheckinCount() {
        Map<String, Object> result = new HashMap<>();
        result.put("todayCheckinCount", checkinService.getTodayCheckinCount());
        return result;
    }
}
