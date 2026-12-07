package com.clinica.solicitudes.infraestructura.rest;

import jakarta.validation.constraints.Size;

public record ObservacionPeticion(@Size(max = 500) String observacion) {

    static String de(ObservacionPeticion peticion) {
        return peticion == null ? null : peticion.observacion();
    }
}
