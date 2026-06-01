package com.hongik.benppang.domain.post.dto.response;

import static org.assertj.core.api.Assertions.*;

import com.hongik.benppang.config.helper.BaseIntegrationTest;
import com.hongik.benppang.domain.post.dto.response.PostDetailResponse.Author;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.ObjectMapper;

class PostDetailResponseTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void 참여_여부는_isParticipate_키로_직렬화된다() {
        PostDetailResponse response = new PostDetailResponse(
                1L,
                "제목",
                "내용",
                "https://s3.url/img.jpg",
                24000L,
                6000L,
                3,
                4,
                "IN_PROGRESS",
                "https://open.kakao.com/o/token",
                new Author(1L, "닉네임", "101호"),
                true,
                LocalDateTime.of(2026, 5, 13, 12, 0));

        String json = objectMapper.writeValueAsString(response);

        assertThat(json).contains("\"isParticipate\":true").doesNotContain("\"participate\":");
    }
}
