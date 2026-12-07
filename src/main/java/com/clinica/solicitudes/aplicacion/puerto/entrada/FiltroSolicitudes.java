package com.clinica.solicitudes.aplicacion.puerto.entrada;

import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.EstadoSolicitud;

import java.util.Optional;

/** Criterios opcionales de consulta. Sin criterios se listan todas las solicitudes. */
public record FiltroSolicitudes(Optional<EstadoSolicitud> estado, Optional<Especialidad> especialidad) {

    public static FiltroSolicitudes todas() {
        return new FiltroSolicitudes(Optional.empty(), Optional.empty());
    }

    public static FiltroSolicitudes de(EstadoSolicitud estado, Especialidad especialidad) {
        return new FiltroSolicitudes(Optional.ofNullable(estado), Optional.ofNullable(especialidad));
    }
}
