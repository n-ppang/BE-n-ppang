package com.hongik.benppang.domain.image.domain;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ImageTypeTest {

    @Test
    void POST는_posts_폴더_prefix를_가진다() {
        assertThat(ImageType.POST.getFolderPrefix()).isEqualTo("posts");
    }

    @Test
    void VERIFICATION은_verifications_폴더_prefix를_가진다() {
        assertThat(ImageType.VERIFICATION.getFolderPrefix()).isEqualTo("verifications");
    }
}
