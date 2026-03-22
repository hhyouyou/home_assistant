package com.home.recipe.controller;

import com.home.recipe.common.Result;
import com.home.recipe.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = fileStorageService.uploadRecipeImage(file);
        Map<String, String> data = new HashMap<>();
        data.put("url", imageUrl);
        return Result.success("Upload successful", data);
    }
}
