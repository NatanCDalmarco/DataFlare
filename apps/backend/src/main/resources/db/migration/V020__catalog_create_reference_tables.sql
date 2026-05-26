CREATE TABLE IF NOT EXISTS catalog.operational_unit (
    id UUID PRIMARY KEY,
    code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL UNIQUE,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS catalog.equipment (
    id UUID PRIMARY KEY,
    unit_id UUID NOT NULL,
    code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_catalog_equipment_unit
        FOREIGN KEY (unit_id) REFERENCES catalog.operational_unit (id),
    CONSTRAINT uk_catalog_equipment_unit_name UNIQUE (unit_id, name)
);

CREATE TABLE IF NOT EXISTS catalog.reason_catalog (
    id UUID PRIMARY KEY,
    code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL UNIQUE,
    description VARCHAR(500),
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_catalog_operational_unit_status ON catalog.operational_unit (status);
CREATE INDEX IF NOT EXISTS idx_catalog_equipment_status ON catalog.equipment (status);
CREATE INDEX IF NOT EXISTS idx_catalog_equipment_unit_id ON catalog.equipment (unit_id);
CREATE INDEX IF NOT EXISTS idx_catalog_reason_status ON catalog.reason_catalog (status);