package com.dataflare.event.domain;

public interface AttachmentObjectStorage {

    StoredAttachmentObject store(StoreAttachmentRequest request);
}