package com.dataflare.event.application;

import java.util.UUID;

public class EventReferenceMismatchException extends RuntimeException {

    public EventReferenceMismatchException(UUID unitId, UUID equipmentId) {
        super("Equipment '%s' does not belong to operational unit '%s'.".formatted(equipmentId, unitId));
    }
}