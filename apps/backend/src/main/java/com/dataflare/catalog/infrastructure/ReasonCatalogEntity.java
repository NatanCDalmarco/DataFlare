package com.dataflare.catalog.infrastructure;

import com.dataflare.catalog.domain.CatalogStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(schema = "catalog", name = "reason_catalog")
public class ReasonCatalogEntity {

@Id
@Column(nullable = false, updatable = false)
private UUID id;

@Column(nullable = false, unique = true, length = 60)
private String code;

@Column(nullable = false, unique = true, length = 150)
private String name;

@Column(length = 500)
private String description;

@Enumerated(EnumType.STRING)
@Column(nullable = false, length = 32)
private CatalogStatus status;

@Column(name = "created_at", nullable = false)
private Instant createdAt;

@Column(name = "updated_at", nullable = false)
private Instant updatedAt;

@PrePersist
void onCreate() {
Instant now = Instant.now();
if (id == null) {
id = UUID.randomUUID();
}
createdAt = now;
updatedAt = now;
}

@PreUpdate
void onUpdate() {
updatedAt = Instant.now();
}
}