package com.clinica.solicitudes.infraestructura.notificacion;

import com.clinica.solicitudes.aplicacion.puerto.salida.NotificadorPort;
import com.clinica.solicitudes.dominio.EventoSolicitud;
import com.clinica.solicitudes.dominio.SolicitudAtencion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Adaptador inicial de notificacion: deja el aviso en el log de la aplicacion. Un adaptador de correo,
 * SMS o cola de mensajes implementa el mismo puerto sin cambiar los casos de uso.
 * No registra nombre ni documento completo del paciente.
 */
public class NotificadorRegistro implements NotificadorPort {

    private static final Logger LOG = LoggerFactory.getLogger(NotificadorRegistro.class);

    @Override
    public void notificar(SolicitudAtencion solicitud, EventoSolicitud evento) {
        LOG.info("Solicitud {} ({}, prioridad {}, paciente {}): {} -> {}",
                solicitud.id(), solicitud.especialidad().codigo(), solicitud.prioridad(),
                solicitud.paciente().documentoEnmascarado(), evento.estadoAnterior(), evento.estadoNuevo());
    }
}
