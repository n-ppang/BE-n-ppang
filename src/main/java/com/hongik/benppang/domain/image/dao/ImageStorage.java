package com.hongik.benppang.domain.image.dao;

public interface ImageStorage {

    String upload(String key, byte[] bytes, String contentType);
}
