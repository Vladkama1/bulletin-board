package com.bulletinboard.core.service;

import com.bulletinboard.core.entity.Bulletin;
import com.bulletinboard.core.entity.Image;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.exception.ResourceNotFoundException;
import com.bulletinboard.core.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageService {

    private final ImageRepository imageRepository;
    private final BulletinService bulletinService;
    private final UserService userService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Transactional
    public List<Image> uploadImages(Long bulletinId, List<MultipartFile> files, String userEmail) {
        Bulletin bulletin = bulletinService.findById(bulletinId);
        User user = userService.findByEmail(userEmail);

        if (!bulletin.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You don't have permission to add images to this bulletin");
        }

        List<Image> uploadedImages = new ArrayList<>();

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            for (MultipartFile file : files) {
                if (file.isEmpty()) {
                    continue;
                }

                String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);

                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                Image image = new Image();
                image.setFileName(fileName);
                image.setFilePath(filePath.toString());
                image.setFileType(file.getContentType());
                image.setFileSize(file.getSize());
                image.setBulletin(bulletin);

                uploadedImages.add(imageRepository.save(image));
            }
        } catch (IOException e) {
            log.error("Failed to upload images", e);
            throw new RuntimeException("Failed to upload images: " + e.getMessage());
        }

        return uploadedImages;
    }

    @Transactional
    public void deleteImage(Long imageId, String userEmail) {
        try {
            Image image = findById(imageId);
            Bulletin bulletin = image.getBulletin();
            User user = userService.findByEmail(userEmail);

            log.info("User {} with role {} attempting to delete image {}",
                    userEmail, user.getRole(), imageId);

            if (!bulletin.getUser().getId().equals(user.getId()) &&
                    !user.getRole().equals(User.Role.ADMIN)) {
                log.warn("Access denied: User {} is not owner of bulletin {} and is not admin",
                        userEmail, bulletin.getId());
                throw new AccessDeniedException("You don't have permission to delete this image");
            }

            try {
                Path filePath = Paths.get(image.getFilePath());
                Files.deleteIfExists(filePath);
                log.info("Deleted image file: {}", filePath);
            } catch (IOException e) {
                log.error("Failed to delete image file: {}", image.getFilePath(), e);
            }

            imageRepository.delete(image);
            log.info("Deleted image record with id: {}", imageId);

        } catch (ResourceNotFoundException e) {
            log.error("Image not found: {}", imageId);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error deleting image: {}", imageId, e);
            throw new RuntimeException("Error deleting image: " + e.getMessage(), e);
        }
    }

    public Image findById(Long id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + id));
    }

    public byte[] getImageBytes(Long id) {
        Image image = findById(id);
        try {
            Path filePath = Paths.get(image.getFilePath());
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            log.error("Failed to read image file: {}", image.getFilePath(), e);
            throw new RuntimeException("Failed to read image file: " + e.getMessage());
        }
    }
}