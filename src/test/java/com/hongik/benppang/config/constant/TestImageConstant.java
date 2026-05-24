package com.hongik.benppang.config.constant;

public final class TestImageConstant {

    public static final String JPEG_CONTENT_TYPE = "image/jpeg";
    public static final String PNG_CONTENT_TYPE = "image/png";
    public static final String GIF_CONTENT_TYPE = "image/gif";

    public static final String JPG_FILENAME = "sample.jpg";
    public static final String JPEG_FILENAME = "sample.jpeg";
    public static final String PNG_FILENAME = "sample.png";
    public static final String GIF_FILENAME = "sample.gif";

    public static final int MAX_BYTES = 5 * 1024 * 1024;

    public static final byte[] SMALL_JPEG_BYTES = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};
    public static final byte[] SMALL_PNG_BYTES = new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

    private TestImageConstant() {}
}
