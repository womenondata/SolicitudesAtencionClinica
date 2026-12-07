package com.clinica.solicitudes.infraestructura.rest;

import com.clinica.solicitudes.dominio.Medico;

import java.util.UUID;

public record MedicoRespuesta(UUID id, String nombre, String especialidad, boolean disponible) {

    static MedicoRespuesta de(Medico m) {
        return new MedicoRespuesta(m.id(), m.nombre(), m.especialidad().codigo(), m.disponible());
    }
}
