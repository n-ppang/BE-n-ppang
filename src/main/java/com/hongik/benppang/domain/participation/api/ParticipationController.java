package com.hongik.benppang.domain.participation.api;

import com.hongik.benppang.domain.participation.application.ParticipationService;
import com.hongik.benppang.domain.participation.dto.response.ParticipationCreateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Participation", description = "공동구매 참여 API")
@RestController
@RequestMapping("/posts/{postId}/participations")
@RequiredArgsConstructor
public class ParticipationController {

    private final ParticipationService participationService;

    @Operation(summary = "공동구매 참여")
    @PostMapping
    public ResponseEntity<ParticipationCreateResponse> participate(@PathVariable Long postId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(participationService.participate(postId));
    }

    @Operation(summary = "공동구매 참여 취소")
    @DeleteMapping
    public ResponseEntity<Void> cancelParticipation(@PathVariable Long postId) {
        participationService.cancelParticipation(postId);
        return ResponseEntity.noContent().build();
    }
}
