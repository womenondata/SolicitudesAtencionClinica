package com.clinica.solicitudes.infraestructura.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Forma del cuerpo del POST. Las reglas de negocio (longitud minima, formato de documento) las valida el dominio. */
public record SolicitudPeticion(
        @NotBlank @Size(max = 150) String nombrePaciente,
        @NotBlank @Size(max = 20) String documentoPaciente,
        @NotBlank @Size(max = 60) String especialidad,
        @NotBlank @Size(max = 1000) String descripcion) {
}
