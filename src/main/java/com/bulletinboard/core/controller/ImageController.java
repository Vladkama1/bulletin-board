package com.bulletinboard.core.controller;

import com.bulletinboard.core.entity.Image;
import com.bulletinboard.core.service.ImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Изображения", description = "Управление изображениями объявлений")
@Slf4j
public class ImageController {

    private final ImageService imageService;

    @PostMapping(value = "/bulletin/{bulletinId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Загрузить изображения", description = "Загрузка одного или нескольких изображений для объявления")
    public ResponseEntity<?> uploadImages(
            @Parameter(description = "ID объявления", required = true, example = "1")
            @PathVariable Long bulletinId,

            @Parameter(description = "Файлы изображений (jpg, png, etc)", required = true)
            @RequestParam("files") List<MultipartFile> files,

            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            List<Image> images = imageService.uploadImages(bulletinId, files, userDetails.getUsername());
            return ResponseEntity.ok(images.stream().map(Image::getId).collect(Collectors.toList()));
        } catch (AccessDeniedException e) {
            log.warn("Access denied: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            log.error("Error uploading images: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error uploading images: " + e.getMessage());
        }
    }

    @GetMapping("/{imageId}")
    @Operation(summary = "Получить изображение public", description = "Публичный доступ к файлу изображения")
    public ResponseEntity<byte[]> getImage(
            @Parameter(description = "ID изображения", required = true, example = "1")
            @PathVariable Long imageId) {

        try {
            byte[] imageBytes = imageService.getImageBytes(imageId);
            Image image = imageService.findById(imageId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(image.getFileType()));
            headers.setContentLength(image.getFileSize());

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(imageBytes);
        } catch (Exception e) {
            log.error("Error getting image: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @DeleteMapping("/{imageId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Удалить изображение", description = "Только для автора объявления или администратора")
    public ResponseEntity<?> deleteImage(
            @Parameter(description = "ID изображения", required = true, example = "1")
            @PathVariable Long imageId,

            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            imageService.deleteImage(imageId, userDetails.getUsername());
            return ResponseEntity.ok("Image deleted successfully");
        } catch (AccessDeniedException e) {
            log.warn("Access denied: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            log.error("Error deleting image: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting image: " + e.getMessage());
        }
    }
}