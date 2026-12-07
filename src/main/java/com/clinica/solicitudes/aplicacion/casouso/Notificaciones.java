package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.puerto.salida.NotificadorPort;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.Objects;

/** Envia el aviso del ultimo cambio sin dejar que una falla del canal afecte el resultado del caso de uso. */
final class Notificaciones {

    private static final System.Logger LOG = System.getLogger(Notificaciones.class.getName());

    private final NotificadorPort notificador;

    Notificaciones(NotificadorPort notificador) {
        this.notificador = Objects.requireNonNull(notificador, "notificador");
    }

    SolicitudAtencion avisarUltimoCambio(SolicitudAtencion solicitud) {
        try {
            notificador.notificar(solicitud, solicitud.ultimoEvento());
        } catch (RuntimeException e) {
            LOG.log(System.Logger.Level.WARNING, "No se pudo notificar el cambio de la solicitud "
                    + solicitud.id() + ": " + e.getClass().getSimpleName());
        }
        return solicitud;
    }
}
