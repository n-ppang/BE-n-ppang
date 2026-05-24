package com.hongik.benppang.domain.image.infra;

public interface ImageStorage {

    String upload(String key, byte[] bytes, String contentType);
}
