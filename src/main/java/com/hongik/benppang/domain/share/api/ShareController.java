package com.hongik.benppang.domain.share.api;

import com.hongik.benppang.domain.share.application.ShareService;
import com.hongik.benppang.domain.share.dto.request.ShareCreateRequest;
import com.hongik.benppang.domain.share.dto.request.ShareUpdateRequest;
import com.hongik.benppang.domain.share.dto.response.ShareCreateResponse;
import com.hongik.benppang.domain.share.dto.response.ShareDetailResponse;
import com.hongik.benppang.domain.share.dto.response.ShareListResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Share", description = "유통기한 임박 제품 나눔 API")
@RestController
@RequestMapping("/shares")
@RequiredArgsConstructor
public class ShareController {

    private final ShareService shareService;

    @Operation(summary = "나눔 목록 조회", description = "항상 최신순으로 정렬되며 정렬 파라미터는 무시됩니다.")
    @GetMapping
    public ResponseEntity<ShareListResponse> getShares(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(shareService.getShares(pageable));
    }

    @Operation(summary = "나눔 글 생성")
    @PostMapping
    public ResponseEntity<ShareCreateResponse> createShare(@Valid @RequestBody ShareCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shareService.createShare(request));
    }

    @Operation(summary = "나눔 상세 조회")
    @GetMapping("/{shareId}")
    public ResponseEntity<ShareDetailResponse> getShare(@PathVariable Long shareId) {
        return ResponseEntity.ok(shareService.getShare(shareId));
    }

    @Operation(summary = "나눔 글 수정")
    @PutMapping("/{shareId}")
    public ResponseEntity<Void> updateShare(
            @PathVariable Long shareId, @Valid @RequestBody ShareUpdateRequest request) {
        shareService.updateShare(shareId, request);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "나눔 글 삭제")
    @DeleteMapping("/{shareId}")
    public ResponseEntity<Void> deleteShare(@PathVariable Long shareId) {
        shareService.deleteShare(shareId);
        return ResponseEntity.noContent().build();
    }
}
