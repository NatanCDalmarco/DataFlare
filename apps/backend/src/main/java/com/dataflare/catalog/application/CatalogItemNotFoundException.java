package com.dataflare.catalog.application;

import java.util.UUID;

public class CatalogItemNotFoundException extends RuntimeException {

public CatalogItemNotFoundException(String itemType, UUID itemId) {
super("Catalog %s '%s' was not found.".formatted(itemType, itemId));
}
}