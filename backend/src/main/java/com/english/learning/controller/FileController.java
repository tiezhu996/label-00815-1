package com.english.learning.controller;

import com.english.learning.common.Result;
import com.english.learning.service.FileUploadService;
import com.english.learning.service.ListeningService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/upload")
public class FileController {

    private final FileUploadService fileUploadService;
    private final ListeningService listeningService;

    public FileController(FileUploadService fileUploadService, ListeningService listeningService) {
        this.fileUploadService = fileUploadService;
        this.listeningService = listeningService;
    }

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = fileUploadService.uploadImage(file);
        return Result.success("上传成功", url);
    }

    @PostMapping("/audio")
    public Result<String> uploadAudio(@RequestParam("file") MultipartFile file) {
        String url = listeningService.uploadAudio(file);
        return Result.success("上传成功", url);
    }
}
