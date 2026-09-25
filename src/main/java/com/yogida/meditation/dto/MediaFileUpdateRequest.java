package com.yogida.meditation.dto;

import com.yogida.meditation.enums.MediaLanguage;
import com.yogida.meditation.enums.MediaStatus;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Multipart request for updating a media catalog entry.
 * If {@code file} is non-null a new object is uploaded under a server-generated key,
 * a new S3 object is uploaded and the old one is deleted.
 * If {@code status} is {@code null}, the existing status is preserved.
 * If {@code picture} is provided, it replaces the existing picture object and stores
 * the configured public picture URL when available.
 * If {@code durationSeconds} is omitted and a new file is provided, duration is extracted automatically.
 * If {@code language} is {@code null}, the existing language is preserved.
 */
public record MediaFileUpdateRequest(
        @NotBlank String name,
        @NotBlank String bucketName,
        MultipartFile file,
        String description,
        Long categoryId,
        MediaStatus status,
        MultipartFile picture,
        Integer durationSeconds,
        List<Long> tagIds,
        boolean requiresPremiumSubscription,
        MediaLanguage language
) implements MediaWriteRequest {}

