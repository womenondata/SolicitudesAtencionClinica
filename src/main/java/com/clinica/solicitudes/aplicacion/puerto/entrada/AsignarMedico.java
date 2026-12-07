package com.clinica.solicitudes.aplicacion.puerto.entrada;

import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.UUID;

public interface AsignarMedico {

    /** Asigna un medico disponible de la especialidad requerida. */
    SolicitudAtencion asignar(UUID solicitudId);
}
