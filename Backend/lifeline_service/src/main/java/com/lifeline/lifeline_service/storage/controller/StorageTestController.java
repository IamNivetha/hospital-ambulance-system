package com.lifeline.lifeline_service.storage.controller;

import com.lifeline.lifeline_service.storage.CloudinaryStorageService;
import com.lifeline.lifeline_service.storage.dto.CloudinaryUploadResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/test/storage")
@RequiredArgsConstructor
public class StorageTestController {

    private final CloudinaryStorageService cloudinaryStorageService;

    @PostMapping("/upload")
    public ResponseEntity<CloudinaryUploadResult> upload(
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "OTHER") String documentType
    ) {
        return ResponseEntity.ok(
                cloudinaryStorageService.uploadFile("test", "diagnostic", documentType, file));
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@RequestParam String publicId) {
        cloudinaryStorageService.deleteFile(publicId);
        return ResponseEntity.noContent().build();
    }
}
