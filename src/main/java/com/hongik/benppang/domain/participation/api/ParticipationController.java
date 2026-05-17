package com.hongik.benppang.domain.participation.api;

import com.hongik.benppang.domain.participation.dto.response.ParticipationCreateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Participation", description = "공동구매 참여 API")
@RestController
@RequestMapping("/posts/{postId}/participations")
public class ParticipationController {

    @Operation(summary = "공동구매 참여")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ParticipationCreateResponse participate(@PathVariable Long postId) {
        return ParticipationCreateResponse.of(1L);
    }

    @Operation(summary = "공동구매 참여 취소")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping
    public void cancelParticipation(@PathVariable Long postId) {}
}
