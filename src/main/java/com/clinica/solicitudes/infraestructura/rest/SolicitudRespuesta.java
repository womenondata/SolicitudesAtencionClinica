package com.clinica.solicitudes.infraestructura.rest;

import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.time.Instant;
import java.util.UUID;

public record SolicitudRespuesta(UUID id, String nombrePaciente, String documentoPaciente, String especialidad,
                                 String descripcion, String prioridad, Instant fechaCreacion, String estado,
                                 UUID medicoAsignadoId) {

    static SolicitudRespuesta de(SolicitudAtencion s) {
        return new SolicitudRespuesta(s.id(), s.paciente().nombre(), s.paciente().documento(),
                s.especialidad().codigo(), s.descripcion(), s.prioridad().name(), s.fechaCreacion(),
                s.estado().name(), s.medicoAsignadoId().orElse(null));
    }
}
