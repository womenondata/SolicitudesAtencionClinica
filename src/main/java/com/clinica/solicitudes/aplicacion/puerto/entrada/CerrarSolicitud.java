package com.clinica.solicitudes.aplicacion.puerto.entrada;

import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.UUID;

public interface CerrarSolicitud {

    /** Cierra la solicitud asignada y deja al medico disponible de nuevo. */
    SolicitudAtencion cerrar(UUID solicitudId, String observacion);
}
