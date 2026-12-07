package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.puerto.entrada.RecursoNoEncontradoException;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RevisarSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.salida.NotificadorPort;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.Transacciones;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import java.util.function.BiConsumer;

public class RevisarSolicitudServicio implements RevisarSolicitud {

    private final SolicitudRepositorio repositorio;
    private final Transacciones transacciones;
    private final Notificaciones notificaciones;
    private final Clock reloj;

    public RevisarSolicitudServicio(SolicitudRepositorio repositorio, Transacciones transacciones,
                                    NotificadorPort notificador, Clock reloj) {
        this.repositorio = repositorio;
        this.transacciones = transacciones;
        this.notificaciones = new Notificaciones(notificador);
        this.reloj = reloj;
    }

    @Override
    public SolicitudAtencion iniciarRevision(UUID solicitudId, String observacion) {
        return modificar(solicitudId, (solicitud, ahora) -> solicitud.iniciarRevision(observacion, ahora));
    }

    @Override
    public SolicitudAtencion rechazar(UUID solicitudId, String motivo) {
        return modificar(solicitudId, (solicitud, ahora) -> solicitud.rechazar(motivo, ahora));
    }

    private SolicitudAtencion modificar(UUID solicitudId, BiConsumer<SolicitudAtencion, Instant> cambio) {
        SolicitudAtencion solicitud = transacciones.ejecutar(() -> {
            SolicitudAtencion encontrada = repositorio.buscarParaActualizar(solicitudId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud", solicitudId));
            cambio.accept(encontrada, reloj.instant());
            repositorio.guardar(encontrada);
            return encontrada;
        });
        return notificaciones.avisarUltimoCambio(solicitud);
    }
}
