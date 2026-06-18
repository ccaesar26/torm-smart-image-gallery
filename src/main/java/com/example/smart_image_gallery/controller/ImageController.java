package com.example.smart_image_gallery.controller;

import com.example.smart_image_gallery.model.ImageRecord;
import com.example.smart_image_gallery.service.ImageProcessingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageProcessingService imageService;

    public ImageController(ImageProcessingService imageService) {
        this.imageService = imageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<ImageRecord> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            ImageRecord record = imageService.processAndSaveImage(file);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}