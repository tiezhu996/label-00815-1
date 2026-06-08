package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.entity.Vocabulary;
import com.english.learning.entity.VocabularyLevel;
import com.english.learning.mapper.VocabularyLevelMapper;
import com.english.learning.mapper.VocabularyMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class VocabularyService {

    private final VocabularyMapper vocabularyMapper;
    private final VocabularyLevelMapper levelMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String VOCAB_CACHE_KEY = "vocab:";
    private static final long CACHE_TTL = 30;

    public VocabularyService(VocabularyMapper vocabularyMapper, VocabularyLevelMapper levelMapper,
                             RedisTemplate<String, Object> redisTemplate) {
        this.vocabularyMapper = vocabularyMapper;
        this.levelMapper = levelMapper;
        this.redisTemplate = redisTemplate;
    }

    public IPage<Vocabulary> pageVocabulary(int current, int size, String keyword, Long levelId, Integer status) {
        return vocabularyMapper.selectPageWithLevel(new Page<>(current, size), keyword, levelId, status);
    }

    public Vocabulary getById(Long id) {
        String cacheKey = VOCAB_CACHE_KEY + id;
        try {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return (Vocabulary) cached;
            }
        } catch (Exception e) {
            log.warn("Redis缓存读取失败: {}", e.getMessage());
        }

        Vocabulary vocab = vocabularyMapper.selectById(id);
        if (vocab != null) {
            try {
                redisTemplate.opsForValue().set(cacheKey, vocab, CACHE_TTL, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.warn("Redis缓存写入失败: {}", e.getMessage());
            }
        }
        return vocab;
    }

    public void save(Vocabulary vocabulary) {
        if (vocabulary.getStatus() == null) {
            vocabulary.setStatus(0);  // 新增默认为待审核
        }
        vocabularyMapper.insert(vocabulary);
        log.info("词汇新增: word={}, status={}", vocabulary.getWord(), vocabulary.getStatus());
    }

    public int batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) return 0;
        int updated = 0;
        List<Vocabulary> vocabularies = vocabularyMapper.selectBatchIds(ids);
        for (Vocabulary item : vocabularies) {
            if (item == null || item.getId() == null) continue;
            // 仅允许从“待审核”流转到“通过/拒绝”
            if (!Integer.valueOf(0).equals(item.getStatus())) continue;
            Vocabulary vocab = new Vocabulary();
            vocab.setId(item.getId());
            vocab.setStatus(status);
            vocabularyMapper.updateById(vocab);
            clearCache(item.getId());
            updated++;
        }
        log.info("批量审核: ids={}, status={}, updated={}", ids, status, updated);
        return updated;
    }

    public void update(Vocabulary vocabulary) {
        vocabularyMapper.updateById(vocabulary);
        clearCache(vocabulary.getId());
        log.info("词汇更新: id={}", vocabulary.getId());
    }

    public void delete(Long id) {
        vocabularyMapper.deleteById(id);
        clearCache(id);
        log.info("词汇删除: id={}", id);
    }

    public void updateStatus(Long id, Integer status) {
        Vocabulary vocab = new Vocabulary();
        vocab.setId(id);
        vocab.setStatus(status);
        vocabularyMapper.updateById(vocab);
        clearCache(id);
        log.info("词汇状态更新: id={}, status={}", id, status);
    }

    public List<VocabularyLevel> getAllLevels() {
        return levelMapper.selectList(
                new LambdaQueryWrapper<VocabularyLevel>().orderByAsc(VocabularyLevel::getSortOrder));
    }

    public Vocabulary searchWord(String word) {
        return vocabularyMapper.selectOne(
                new LambdaQueryWrapper<Vocabulary>()
                        .apply("LOWER(word) = LOWER({0})", word)
                        .eq(Vocabulary::getStatus, 1));
    }

    public List<Vocabulary> fuzzySearch(String keyword) {
        return vocabularyMapper.selectList(
                new LambdaQueryWrapper<Vocabulary>()
                        .like(Vocabulary::getWord, keyword)
                        .eq(Vocabulary::getStatus, 1)
                        .last("LIMIT 20"));
    }

    private void clearCache(Long id) {
        try {
            redisTemplate.delete(VOCAB_CACHE_KEY + id);
        } catch (Exception e) {
            log.warn("Redis缓存删除失败: {}", e.getMessage());
        }
    }
}
