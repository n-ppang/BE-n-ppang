package com.hongik.benppang.domain.image.api;

import com.hongik.benppang.domain.image.application.ImageService;
import com.hongik.benppang.domain.image.domain.ImageType;
import com.hongik.benppang.domain.image.dto.response.ImageUploadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Image", description = "이미지 업로드 API")
@RestController
@RequestMapping("/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @Operation(summary = "이미지 업로드 (S3)", description = "jpg/png, 최대 5MB. 응답으로 받은 URL을 게시글/인증 API 본문에 사용한다.")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageUploadResponse> uploadImage(
            @Parameter(description = "업로드할 이미지 파일") @RequestParam("file") @NotNull MultipartFile file,
            @Parameter(description = "이미지 사용처 (POST: 게시글, VERIFICATION: 기숙사 인증)") @RequestParam("type") @NotNull ImageType type) {
        return ResponseEntity.status(HttpStatus.CREATED).body(imageService.upload(file, type));
    }
}
