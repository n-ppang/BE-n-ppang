package com.hongik.benppang.domain.participation.api;

import com.hongik.benppang.domain.participation.dto.response.ParticipationCreateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Participation", description = "공동구매 참여 API")
@RestController
@RequestMapping("/posts/{postId}/participations")
public class ParticipationController {

    @Operation(summary = "공동구매 참여")
    @PreAuthorize("hasAuthority('APPROVED') or hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ParticipationCreateResponse> participate(@PathVariable Long postId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ParticipationCreateResponse.of(1L));
    }

    @Operation(summary = "공동구매 참여 취소")
    @PreAuthorize("hasAuthority('APPROVED') or hasRole('ADMIN')")
    @DeleteMapping
    public ResponseEntity<Void> cancelParticipation(@PathVariable Long postId) {
        return ResponseEntity.noContent().build();
    }
}
