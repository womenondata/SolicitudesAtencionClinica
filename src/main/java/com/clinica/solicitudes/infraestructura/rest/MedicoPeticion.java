package com.clinica.solicitudes.infraestructura.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MedicoPeticion(@NotBlank @Size(max = 150) String nombre,
                             @NotBlank @Size(max = 60) String especialidad) {
}
