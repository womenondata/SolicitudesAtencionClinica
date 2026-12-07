package com.clinica.solicitudes.dominio;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Registro de un cambio de estado. estadoAnterior es null en el evento de creacion. */
public record EventoSolicitud(UUID id, UUID solicitudId, EstadoSolicitud estadoAnterior,
                              EstadoSolicitud estadoNuevo, Instant fecha, String observacion) {

    public EventoSolicitud {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(solicitudId, "solicitudId");
        Objects.requireNonNull(estadoNuevo, "estadoNuevo");
        Objects.requireNonNull(fecha, "fecha");
    }
}
