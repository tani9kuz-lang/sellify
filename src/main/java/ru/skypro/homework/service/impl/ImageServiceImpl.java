package ru.skypro.homework.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.exception.NotFoundException;
import ru.skypro.homework.service.ImageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ImageServiceImpl implements ImageService {

    @Value("${path.to.images.folder}")
    private String imagesFolder;

    @Override
    public String saveImage(MultipartFile file) {
        try {
            Path directory = Paths.get(imagesFolder);
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
            }
            String extension = "";
            String originalFilename = file.getOriginalFilename();
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID() + extension;
            Path filePath = directory.resolve(fileName);
            Files.write(filePath, file.getBytes());
            return "/images/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении изображения", e);
        }
    }

    @Override
    public byte[] getImage(String fileName) {
        try {
            Path filePath = Paths.get(imagesFolder).resolve(fileName);
            if (!Files.exists(filePath)) {
                throw new NotFoundException("Изображение не найдено");
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении изображения", e);
        }
    }

    @Override
    public void deleteImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return;
        }
        try {
            String fileName = imageUrl.replace("/images/", "");
            Files.deleteIfExists(Paths.get(imagesFolder).resolve(fileName));
        } catch (IOException ignored) {
        }
    }
}
