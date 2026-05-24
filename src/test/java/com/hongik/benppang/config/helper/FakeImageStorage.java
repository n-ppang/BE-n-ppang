package com.hongik.benppang.config.helper;

import com.hongik.benppang.domain.image.infra.ImageStorage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "image.storage", havingValue = "fake")
public class FakeImageStorage implements ImageStorage {

    private static final String BASE_URL = "https://fake.s3/";

    private final List<String> uploadedKeys = new ArrayList<>();

    @Override
    public synchronized String upload(String key, byte[] bytes, String contentType) {
        uploadedKeys.add(key);
        return BASE_URL + key;
    }

    public synchronized List<String> getUploadedKeys() {
        return Collections.unmodifiableList(new ArrayList<>(uploadedKeys));
    }

    public synchronized void clear() {
        uploadedKeys.clear();
    }
}
