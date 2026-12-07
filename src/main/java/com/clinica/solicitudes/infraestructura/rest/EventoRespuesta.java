package com.clinica.solicitudes.infraestructura.rest;

import com.clinica.solicitudes.dominio.EventoSolicitud;

import java.time.Instant;
import java.util.UUID;

public record EventoRespuesta(UUID id, UUID solicitudId, String estadoAnterior, String estadoNuevo,
                              Instant fecha, String observacion) {

    static EventoRespuesta de(EventoSolicitud e) {
        return new EventoRespuesta(e.id(), e.solicitudId(),
                e.estadoAnterior() == null ? null : e.estadoAnterior().name(),
                e.estadoNuevo().name(), e.fecha(), e.observacion());
    }
}
