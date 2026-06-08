package com.english.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.common.BusinessException;
import com.english.learning.entity.ReadingMaterial;
import com.english.learning.mapper.ReadingMaterialMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ReadingService {

    private final ReadingMaterialMapper readingMapper;

    public ReadingService(ReadingMaterialMapper readingMapper) {
        this.readingMapper = readingMapper;
    }

    public IPage<ReadingMaterial> page(int current, int size, String keyword, Long levelId, Long categoryId, Integer status) {
        return readingMapper.selectPageWithDetails(new Page<>(current, size), keyword, levelId, categoryId, status);
    }

    public ReadingMaterial getById(Long id) {
        ReadingMaterial material = readingMapper.selectById(id);
        if (material == null) {
            throw new BusinessException("阅读材料不存在");
        }
        return material;
    }

    public ReadingMaterial getDetailForRead(Long id) {
        ReadingMaterial material = getById(id);
        // 增加浏览次数
        ReadingMaterial update = new ReadingMaterial();
        update.setId(id);
        update.setViewCount(material.getViewCount() + 1);
        readingMapper.updateById(update);
        material.setViewCount(material.getViewCount() + 1);
        return material;
    }

    public void save(ReadingMaterial material) {
        if (material.getWordCount() == null || material.getWordCount() == 0) {
            material.setWordCount(countWords(material.getContent()));
        }
        if (material.getEstimatedTime() == null || material.getEstimatedTime() == 0) {
            material.setEstimatedTime(Math.max(1, material.getWordCount() / 200));
        }
        readingMapper.insert(material);
        log.info("阅读材料新增: title={}", material.getTitle());
    }

    public void update(ReadingMaterial material) {
        if (material.getContent() != null) {
            material.setWordCount(countWords(material.getContent()));
            material.setEstimatedTime(Math.max(1, material.getWordCount() / 200));
        }
        readingMapper.updateById(material);
        log.info("阅读材料更新: id={}", material.getId());
    }

    public void delete(Long id) {
        readingMapper.deleteById(id);
        log.info("阅读材料删除: id={}", id);
    }

    public void updateStatus(Long id, Integer status) {
        ReadingMaterial material = new ReadingMaterial();
        material.setId(id);
        material.setStatus(status);
        readingMapper.updateById(material);
        log.info("阅读材料状态更新: id={}, status={}", id, status);
    }

    private int countWords(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        String[] words = text.trim().split("\\s+");
        return words.length;
    }
}
