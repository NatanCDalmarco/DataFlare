package com.dataflare.event.infrastructure;

import com.dataflare.event.domain.AttachmentObjectStorage;
import com.dataflare.event.domain.StoreAttachmentRequest;
import com.dataflare.event.domain.StoredAttachmentObject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("test")
public class InMemoryAttachmentObjectStorage implements AttachmentObjectStorage {

    private final Map<String, byte[]> objects = new ConcurrentHashMap<>();

    @Override
    public StoredAttachmentObject store(StoreAttachmentRequest request) {
        objects.put(request.objectKey(), request.content().clone());
        return new StoredAttachmentObject(request.objectKey());
    }
}