package com.dataflare.catalog.application;

public class CatalogItemAlreadyExistsException extends RuntimeException {

public CatalogItemAlreadyExistsException(String itemType, String fieldName, String fieldValue) {
super("Catalog %s with %s '%s' already exists.".formatted(itemType, fieldName, fieldValue));
}
}