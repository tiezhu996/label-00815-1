package com.english.learning.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.english.learning.common.BusinessException;
import com.english.learning.entity.ListeningMaterial;
import com.english.learning.mapper.ListeningMaterialMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ListeningService {

    private final ListeningMaterialMapper listeningMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.allowed-types}")
    private String allowedTypes;

    private static final List<String> AUDIO_EXTENSIONS = Arrays.asList("mp3", "wav", "ogg", "m4a");

    public ListeningService(ListeningMaterialMapper listeningMapper) {
        this.listeningMapper = listeningMapper;
    }

    public IPage<ListeningMaterial> page(int current, int size, String keyword, Long levelId, Long categoryId, Integer status) {
        return listeningMapper.selectPageWithDetails(new Page<>(current, size), keyword, levelId, categoryId, status);
    }

    public ListeningMaterial getById(Long id) {
        ListeningMaterial material = listeningMapper.selectById(id);
        if (material == null) {
            throw new BusinessException("听力材料不存在");
        }
        return material;
    }

    public ListeningMaterial getDetailForListen(Long id) {
        ListeningMaterial material = getById(id);
        ListeningMaterial update = new ListeningMaterial();
        update.setId(id);
        update.setViewCount(material.getViewCount() + 1);
        listeningMapper.updateById(update);
        material.setViewCount(material.getViewCount() + 1);
        return material;
    }

    public String uploadAudio(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename).toLowerCase();

        if (!AUDIO_EXTENSIONS.contains(extension)) {
            throw new BusinessException("不支持的音频格式，仅支持: " + String.join(", ", AUDIO_EXTENSIONS));
        }

        String filename = UUID.randomUUID().toString() + "." + extension;
        String audioDir = uploadPath + "/audio";
        File dir = new File(audioDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            File dest = new File(audioDir, filename);
            file.transferTo(dest);
            log.info("音频上传成功: {}", filename);
            return "/uploads/audio/" + filename;
        } catch (IOException e) {
            log.error("音频上传失败: {}", e.getMessage());
            throw new BusinessException("音频上传失败");
        }
    }

    public void save(ListeningMaterial material) {
        listeningMapper.insert(material);
        log.info("听力材料新增: title={}", material.getTitle());
    }

    public void update(ListeningMaterial material) {
        listeningMapper.updateById(material);
        log.info("听力材料更新: id={}", material.getId());
    }

    public void delete(Long id) {
        listeningMapper.deleteById(id);
        log.info("听力材料删除: id={}", id);
    }

    public void updateStatus(Long id, Integer status) {
        ListeningMaterial material = new ListeningMaterial();
        material.setId(id);
        material.setStatus(status);
        listeningMapper.updateById(material);
        log.info("听力材料状态更新: id={}, status={}", id, status);
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
