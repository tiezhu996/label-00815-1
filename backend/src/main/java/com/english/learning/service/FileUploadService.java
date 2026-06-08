package com.english.learning.service;

import com.english.learning.common.BusinessException;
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
public class FileUploadService {

    @Value("${file.upload.path}")
    private String uploadPath;

    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList("png", "jpg", "jpeg", "gif", "webp");

    public String uploadImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename).toLowerCase();

        if (!IMAGE_EXTENSIONS.contains(extension)) {
            throw new BusinessException("不支持的图片格式，仅支持: " + String.join(", ", IMAGE_EXTENSIONS));
        }

        String filename = UUID.randomUUID().toString() + "." + extension;
        String imageDir = uploadPath + "/images";
        File dir = new File(imageDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            File dest = new File(imageDir, filename);
            file.transferTo(dest);
            log.info("图片上传成功: {}", filename);
            return "/uploads/images/" + filename;
        } catch (IOException e) {
            log.error("图片上传失败: {}", e.getMessage());
            throw new BusinessException("图片上传失败");
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
