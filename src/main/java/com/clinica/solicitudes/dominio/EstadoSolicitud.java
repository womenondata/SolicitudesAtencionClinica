package com.clinica.solicitudes.dominio;

import java.util.EnumSet;
import java.util.Set;

/**
 * Estados del ciclo de vida y transiciones permitidas.
 * <pre>
 * CREADA -> EN_REVISION | RECHAZADA
 * EN_REVISION -> ASIGNADA | RECHAZADA
 * ASIGNADA -> CERRADA
 * RECHAZADA y CERRADA son finales
 * </pre>
 */
public enum EstadoSolicitud {
    CREADA,
    EN_REVISION,
    ASIGNADA,
    RECHAZADA,
    CERRADA;

    public Set<EstadoSolicitud> siguientes() {
        return switch (this) {
            case CREADA -> EnumSet.of(EN_REVISION, RECHAZADA);
            case EN_REVISION -> EnumSet.of(ASIGNADA, RECHAZADA);
            case ASIGNADA -> EnumSet.of(CERRADA);
            case RECHAZADA, CERRADA -> EnumSet.noneOf(EstadoSolicitud.class);
        };
    }

    public boolean puedeCambiarA(EstadoSolicitud nuevo) {
        return siguientes().contains(nuevo);
    }

    public boolean esFinal() {
        return siguientes().isEmpty();
    }
}
