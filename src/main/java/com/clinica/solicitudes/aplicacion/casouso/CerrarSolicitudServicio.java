package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.puerto.entrada.CerrarSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RecursoNoEncontradoException;
import com.clinica.solicitudes.aplicacion.puerto.salida.MedicoRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.NotificadorPort;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.Transacciones;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.time.Clock;
import java.util.UUID;

public class CerrarSolicitudServicio implements CerrarSolicitud {

    private final SolicitudRepositorio solicitudes;
    private final MedicoRepositorio medicos;
    private final Transacciones transacciones;
    private final Notificaciones notificaciones;
    private final Clock reloj;

    public CerrarSolicitudServicio(SolicitudRepositorio solicitudes, MedicoRepositorio medicos,
                                   Transacciones transacciones, NotificadorPort notificador, Clock reloj) {
        this.solicitudes = solicitudes;
        this.medicos = medicos;
        this.transacciones = transacciones;
        this.notificaciones = new Notificaciones(notificador);
        this.reloj = reloj;
    }

    @Override
    public SolicitudAtencion cerrar(UUID solicitudId, String observacion) {
        SolicitudAtencion solicitud = transacciones.ejecutar(() -> {
            SolicitudAtencion encontrada = solicitudes.buscarParaActualizar(solicitudId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud", solicitudId));
            encontrada.cerrar(observacion, reloj.instant());
            encontrada.medicoAsignadoId()
                    .flatMap(medicos::buscarPorId)
                    .ifPresent(medico -> {
                        medico.liberar();
                        medicos.guardar(medico);
                    });
            solicitudes.guardar(encontrada);
            return encontrada;
        });
        return notificaciones.avisarUltimoCambio(solicitud);
    }
}
