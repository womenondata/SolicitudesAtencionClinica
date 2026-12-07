package com.clinica.solicitudes.aplicacion.puerto.entrada;

import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.UUID;

/** Evaluacion de la solicitud: pasarla a revision o rechazarla. */
public interface RevisarSolicitud {

    SolicitudAtencion iniciarRevision(UUID solicitudId, String observacion);

    SolicitudAtencion rechazar(UUID solicitudId, String motivo);
}
