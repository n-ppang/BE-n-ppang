package com.hongik.benppang.domain.participation.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ParticipationCreateResponse(@Schema(description = "생성된 참여 ID", example = "1") Long participationId) {

    public static ParticipationCreateResponse of(Long participationId) {
        return new ParticipationCreateResponse(participationId);
    }
}
