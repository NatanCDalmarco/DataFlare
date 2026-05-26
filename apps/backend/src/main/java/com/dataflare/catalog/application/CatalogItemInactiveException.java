package com.dataflare.catalog.application;

import java.util.UUID;

public class CatalogItemInactiveException extends RuntimeException {

public CatalogItemInactiveException(String itemType, UUID itemId) {
super("Catalog %s '%s' is inactive.".formatted(itemType, itemId));
}
}