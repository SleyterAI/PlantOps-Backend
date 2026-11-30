package com.CV.PlantOps.Quality.Service;

import com.CV.PlantOps.Quality.Dto.Request.ImageRequest;
import com.CV.PlantOps.Quality.Dto.Response.ImageResponse;
import com.CV.PlantOps.Quality.Mapper.ImageMapper;
import com.CV.PlantOps.Quality.Repository.ImageRepository;
import com.CV.PlantOps.Quality.Service.Interface.IImageService;
import com.CV.PlantOps.Quality.Entity.Image;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ImageService implements IImageService {

    private final ImageRepository imageRepository;
    private final ImageMapper imageMapper;

    @Override
    public Image create(ImageRequest request) {
        MultipartFile file = request.file();

        // 1. Validar archivo vacío
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Debe adjuntar una imagen");
        }

        // 2. Validar tipo de archivo
        String contentType = file.getContentType();
        if (contentType == null ||
                !Set.of("image/jpeg", "image/png", "image/webp")
                        .contains(contentType)) {
            throw new IllegalArgumentException(
                    "Formato de imagen no permitido. Use JPG, PNG o WEBP"
            );
        }

        try {
            Image image = Image.builder()
                    .fileName("control de calidad")
                    .contentType(contentType)
                    .data(file.getBytes())
                    .createdAt(LocalDate.now())
                    .build();

            // 4. Guardar
            return imageRepository.save(image);

        } catch (IOException ex) {
            throw new IllegalStateException("Error al procesar la imagen", ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ImageResponse findById(Long id) {
        Image image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada: " + id));
        return imageMapper.toResponse(image);
    }
}
