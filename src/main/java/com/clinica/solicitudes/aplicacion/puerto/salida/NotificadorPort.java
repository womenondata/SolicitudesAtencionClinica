package com.clinica.solicitudes.aplicacion.puerto.salida;

import com.clinica.solicitudes.dominio.EventoSolicitud;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

/**
 * Aviso de un cambio de estado (correo, SMS, cola de mensajes...). Se invoca despues de confirmar la
 * transaccion; una falla del aviso no revierte el cambio de estado.
 */
public interface NotificadorPort {

    void notificar(SolicitudAtencion solicitud, EventoSolicitud evento);
}
