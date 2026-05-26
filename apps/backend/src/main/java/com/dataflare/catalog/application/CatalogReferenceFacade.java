package com.dataflare.catalog.application;

import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class CatalogReferenceFacade {

private final OperationalUnitService operationalUnitService;
private final EquipmentService equipmentService;
private final ReasonCatalogService reasonCatalogService;

public CatalogReferenceFacade(
OperationalUnitService operationalUnitService,
EquipmentService equipmentService,
ReasonCatalogService reasonCatalogService
) {
this.operationalUnitService = operationalUnitService;
this.equipmentService = equipmentService;
this.reasonCatalogService = reasonCatalogService;
}

public OperationalUnitSummary getOperationalUnit(UUID unitId) {
return operationalUnitService.getUnit(unitId);
}

public EquipmentSummary getEquipment(UUID equipmentId) {
return equipmentService.getEquipment(equipmentId);
}

public ReasonSummary getReason(UUID reasonId) {
return reasonCatalogService.getReason(reasonId);
}

public OperationalUnitSummary requireActiveOperationalUnit(UUID unitId) {
return operationalUnitService.requireActiveUnit(unitId);
}

public EquipmentSummary requireActiveEquipment(UUID equipmentId) {
return equipmentService.requireActiveEquipment(equipmentId);
}

public ReasonSummary requireActiveReason(UUID reasonId) {
return reasonCatalogService.requireActiveReason(reasonId);
}
}