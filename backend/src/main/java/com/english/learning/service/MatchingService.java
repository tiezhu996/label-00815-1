package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.english.learning.entity.*;
import com.english.learning.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能匹配算法服务
 * 根据学员词汇水平，匹配适合的阅读/听力材料
 */
@Slf4j
@Service
public class MatchingService {

    private final VocabularyMapper vocabularyMapper;
    private final VocabularyLevelMapper levelMapper;
    private final ReadingMaterialMapper readingMapper;
    private final ListeningMaterialMapper listeningMapper;
    private final LearningRecordMapper recordMapper;

    public MatchingService(VocabularyMapper vocabularyMapper, VocabularyLevelMapper levelMapper,
                           ReadingMaterialMapper readingMapper, ListeningMaterialMapper listeningMapper,
                           LearningRecordMapper recordMapper) {
        this.vocabularyMapper = vocabularyMapper;
        this.levelMapper = levelMapper;
        this.readingMapper = readingMapper;
        this.listeningMapper = listeningMapper;
        this.recordMapper = recordMapper;
    }

    /**
     * 为学员推荐阅读材料
     * 算法: 基于学员词汇等级 + 难度偏好 + 历史记录去重
     */
    public List<ReadingMaterial> recommendReading(Long userId, String vocabularyLevel, int limit) {
        VocabularyLevel level = levelMapper.selectOne(
                new LambdaQueryWrapper<VocabularyLevel>().eq(VocabularyLevel::getCode, vocabularyLevel));
        if (level == null) {
            return Collections.emptyList();
        }

        // 获取用户已学习的材料ID
        Set<Long> learnedIds = getLearnedMaterialIds(userId, "READING");

        // 获取当前等级及相邻等级的材料
        List<Long> targetLevelIds = getTargetLevelIds(level);

        LambdaQueryWrapper<ReadingMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ReadingMaterial::getLevelId, targetLevelIds)
                .eq(ReadingMaterial::getStatus, 1)
                .orderByDesc(ReadingMaterial::getViewCount);

        List<ReadingMaterial> candidates = readingMapper.selectList(wrapper);

        // 优先排列未学习过的材料
        List<ReadingMaterial> result = candidates.stream()
                .sorted((a, b) -> {
                    boolean aLearned = learnedIds.contains(a.getId());
                    boolean bLearned = learnedIds.contains(b.getId());
                    if (aLearned != bLearned) {
                        return aLearned ? 1 : -1;
                    }
                    // 同等级内按难度匹配度排序
                    int aDiff = Math.abs(a.getDifficulty() - level.getSortOrder());
                    int bDiff = Math.abs(b.getDifficulty() - level.getSortOrder());
                    return Integer.compare(aDiff, bDiff);
                })
                .limit(limit)
                .collect(Collectors.toList());

        log.info("用户 {} 推荐阅读材料 {} 篇, 等级: {}", userId, result.size(), vocabularyLevel);
        return result;
    }

    /**
     * 为学员推荐听力材料
     */
    public List<ListeningMaterial> recommendListening(Long userId, String vocabularyLevel, int limit) {
        VocabularyLevel level = levelMapper.selectOne(
                new LambdaQueryWrapper<VocabularyLevel>().eq(VocabularyLevel::getCode, vocabularyLevel));
        if (level == null) {
            return Collections.emptyList();
        }

        Set<Long> learnedIds = getLearnedMaterialIds(userId, "LISTENING");
        List<Long> targetLevelIds = getTargetLevelIds(level);

        LambdaQueryWrapper<ListeningMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ListeningMaterial::getLevelId, targetLevelIds)
                .eq(ListeningMaterial::getStatus, 1)
                .orderByDesc(ListeningMaterial::getViewCount);

        List<ListeningMaterial> candidates = listeningMapper.selectList(wrapper);

        List<ListeningMaterial> result = candidates.stream()
                .sorted((a, b) -> {
                    boolean aLearned = learnedIds.contains(a.getId());
                    boolean bLearned = learnedIds.contains(b.getId());
                    if (aLearned != bLearned) {
                        return aLearned ? 1 : -1;
                    }
                    int aDiff = Math.abs(a.getDifficulty() - level.getSortOrder());
                    int bDiff = Math.abs(b.getDifficulty() - level.getSortOrder());
                    return Integer.compare(aDiff, bDiff);
                })
                .limit(limit)
                .collect(Collectors.toList());

        log.info("用户 {} 推荐听力材料 {} 篇, 等级: {}", userId, result.size(), vocabularyLevel);
        return result;
    }

    /**
     * 分析文本中的词汇难度
     */
    public Map<String, Object> analyzeTextDifficulty(String text) {
        String[] words = text.toLowerCase().replaceAll("[^a-zA-Z\\s]", "").split("\\s+");
        Set<String> uniqueWords = new HashSet<>(Arrays.asList(words));

        int totalWords = words.length;
        int matchedCount = 0;
        Map<String, Integer> levelDistribution = new LinkedHashMap<>();

        for (String word : uniqueWords) {
            Vocabulary vocab = vocabularyMapper.selectOne(
                    new LambdaQueryWrapper<Vocabulary>()
                            .eq(Vocabulary::getWord, word)
                            .eq(Vocabulary::getStatus, 1)
                            .last("LIMIT 1"));
            if (vocab != null) {
                matchedCount++;
                VocabularyLevel level = levelMapper.selectById(vocab.getLevelId());
                if (level != null) {
                    levelDistribution.merge(level.getName(), 1, Integer::sum);
                }
            }
        }

        Map<String, Object> analysis = new HashMap<>();
        analysis.put("totalWords", totalWords);
        analysis.put("uniqueWords", uniqueWords.size());
        analysis.put("matchedVocabulary", matchedCount);
        analysis.put("matchRate", uniqueWords.size() > 0 ? (double) matchedCount / uniqueWords.size() * 100 : 0);
        analysis.put("levelDistribution", levelDistribution);

        return analysis;
    }

    private Set<Long> getLearnedMaterialIds(Long userId, String type) {
        List<LearningRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<LearningRecord>()
                        .eq(LearningRecord::getUserId, userId)
                        .eq(LearningRecord::getMaterialType, type)
                        .select(LearningRecord::getMaterialId));
        return records.stream()
                .map(LearningRecord::getMaterialId)
                .collect(Collectors.toSet());
    }

    private List<Long> getTargetLevelIds(VocabularyLevel currentLevel) {
        List<VocabularyLevel> allLevels = levelMapper.selectList(
                new LambdaQueryWrapper<VocabularyLevel>().orderByAsc(VocabularyLevel::getSortOrder));

        List<Long> targetIds = new ArrayList<>();
        for (VocabularyLevel level : allLevels) {
            int diff = Math.abs(level.getSortOrder() - currentLevel.getSortOrder());
            if (diff <= 1) {
                targetIds.add(level.getId());
            }
        }
        return targetIds;
    }
}
