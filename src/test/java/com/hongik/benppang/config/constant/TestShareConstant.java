package com.hongik.benppang.config.constant;

import java.time.LocalDate;

public final class TestShareConstant {

    public static final Long AUTHOR_ID = 1L;
    public static final String TITLE = "유통기한 임박 우유 나눔";
    public static final String CONTENT = "내일까지 드실 분 가져가세요.";
    public static final String IMAGE_URL = "https://s3.url/milk.jpg";
    public static final LocalDate EXPIRATION_DATE = LocalDate.of(2026, 6, 5);

    private TestShareConstant() {}
}
