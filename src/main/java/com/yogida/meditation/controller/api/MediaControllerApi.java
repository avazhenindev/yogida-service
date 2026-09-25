package com.yogida.meditation.controller.api;

import com.yogida.meditation.dto.MediaDto;
import com.yogida.meditation.dto.S3ObjectDto;
import com.yogida.meditation.enums.MediaLanguage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Media", description = "Public endpoints for browsing and streaming meditation media")
@RequestMapping("/media")
public interface MediaControllerApi {

    @Operation(summary = "List all active media",
            description = "Returns the media catalog entries with ACTIVE status recorded in the requested language.",
            operationId = "listActiveMedia")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Media list retrieved"),
        @ApiResponse(responseCode = "400", description = "Unsupported language")
    })
    @GetMapping
    ResponseEntity<List<MediaDto>> getAll(
        // Defaults to ru rather than "every language": app builds released before this
        // parameter existed send none and render a Russian UI, so they must keep getting
        // exactly the catalogue they always did.
        @Parameter(description = "Catalogue language (ISO 639-1). Defaults to ru.",
                   schema = @Schema(implementation = MediaLanguage.class, defaultValue = "ru"))
        @RequestParam(name = "language", required = false, defaultValue = "ru") MediaLanguage language);

    @Operation(summary = "Get media by ID", description = "Returns a single media item by its database ID.",
            operationId = "getMediaById")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Media found"),
        @ApiResponse(responseCode = "404", description = "Media not found")
    })
    @GetMapping("/{id}")
    ResponseEntity<MediaDto> getById(
        @Parameter(description = "Media ID", required = true) @PathVariable Long id);

    @Operation(summary = "Get presigned streaming URL", description = "Returns a time-limited presigned URL for streaming the media object.",
            operationId = "getMediaStreamUrl")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Presigned URL generated",
            content = @Content(mediaType = "application/json",
                schema = @Schema(type = "object", example = """
                    {"url": "https://r2.example.com/bucket/media.mp3?X-Amz-Signature=..."}"""))),
        @ApiResponse(responseCode = "403", description = "User is not entitled to access this media",
            content = @Content(mediaType = "application/json",
                schema = @Schema(type = "object", example = """
                    {"timestamp": "2026-07-24T10:00:00", "status": 403, "error": "Forbidden", "message": "Not entitled to access this media", "path": "/api/media/stream"}"""))),
        @ApiResponse(responseCode = "404", description = "Media not found")
    })
    @PostMapping("/stream")
    ResponseEntity<Map<String, String>> getStreamUrl(@RequestBody S3ObjectDto s3ObjectDto);
}

