package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.common.BusinessException;
import com.english.learning.entity.FavoriteWord;
import com.english.learning.mapper.FavoriteWordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class FavoriteService {

    private final FavoriteWordMapper favoriteMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String FAV_CACHE_PREFIX = "fav:user:";

    public FavoriteService(FavoriteWordMapper favoriteMapper, RedisTemplate<String, Object> redisTemplate) {
        this.favoriteMapper = favoriteMapper;
        this.redisTemplate = redisTemplate;
    }

    public void addFavorite(Long userId, Long vocabularyId, String note) {
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<FavoriteWord>()
                        .eq(FavoriteWord::getUserId, userId)
                        .eq(FavoriteWord::getVocabularyId, vocabularyId));
        if (count > 0) {
            throw new BusinessException("该词汇已收藏");
        }

        FavoriteWord fav = new FavoriteWord();
        fav.setUserId(userId);
        fav.setVocabularyId(vocabularyId);
        fav.setNote(note);
        fav.setMastered(false);
        favoriteMapper.insert(fav);

        clearUserCache(userId);
        log.info("词汇收藏: userId={}, vocabId={}", userId, vocabularyId);
    }

    public void removeFavorite(Long userId, Long vocabularyId) {
        favoriteMapper.delete(
                new LambdaQueryWrapper<FavoriteWord>()
                        .eq(FavoriteWord::getUserId, userId)
                        .eq(FavoriteWord::getVocabularyId, vocabularyId));
        clearUserCache(userId);
        log.info("取消收藏: userId={}, vocabId={}", userId, vocabularyId);
    }

    public void toggleMastered(Long id, Boolean mastered) {
        FavoriteWord fav = new FavoriteWord();
        fav.setId(id);
        fav.setMastered(mastered);
        favoriteMapper.updateById(fav);
        log.info("词汇掌握状态更新: id={}, mastered={}", id, mastered);
    }

    public IPage<FavoriteWord> pageFavorites(Long userId, int current, int size, String mastered) {
        return favoriteMapper.selectPageWithWord(new Page<>(current, size), userId, mastered);
    }

    public boolean isFavorited(Long userId, Long vocabularyId) {
        String cacheKey = FAV_CACHE_PREFIX + userId + ":" + vocabularyId;
        try {
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                return (Boolean) cached;
            }
        } catch (Exception e) {
            log.warn("Redis读取失败: {}", e.getMessage());
        }

        boolean result = favoriteMapper.selectCount(
                new LambdaQueryWrapper<FavoriteWord>()
                        .eq(FavoriteWord::getUserId, userId)
                        .eq(FavoriteWord::getVocabularyId, vocabularyId)) > 0;

        try {
            redisTemplate.opsForValue().set(cacheKey, result, 10, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("Redis写入失败: {}", e.getMessage());
        }
        return result;
    }

    private void clearUserCache(Long userId) {
        try {
            // 由于 Redis 的 key 模式匹配可能不可靠, 这里用 TTL 方式让缓存自然过期
            log.debug("收藏缓存将在TTL后自动过期, userId={}", userId);
        } catch (Exception e) {
            log.warn("缓存清理失败: {}", e.getMessage());
        }
    }
}
