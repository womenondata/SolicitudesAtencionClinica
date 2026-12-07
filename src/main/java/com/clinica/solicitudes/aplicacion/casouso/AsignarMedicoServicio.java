package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.puerto.entrada.AsignarMedico;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RecursoNoEncontradoException;
import com.clinica.solicitudes.aplicacion.puerto.salida.MedicoRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.NotificadorPort;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.Transacciones;
import com.clinica.solicitudes.dominio.Medico;
import com.clinica.solicitudes.dominio.SinMedicoDisponibleException;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.time.Clock;
import java.util.UUID;

/**
 * Toma el primer medico disponible de la especialidad (orden estable por nombre). Solicitud y medico se
 * actualizan en la misma transaccion: o quedan ambos cambiados o ninguno.
 */
public class AsignarMedicoServicio implements AsignarMedico {

    private final SolicitudRepositorio solicitudes;
    private final MedicoRepositorio medicos;
    private final Transacciones transacciones;
    private final Notificaciones notificaciones;
    private final Clock reloj;

    public AsignarMedicoServicio(SolicitudRepositorio solicitudes, MedicoRepositorio medicos,
                                 Transacciones transacciones, NotificadorPort notificador, Clock reloj) {
        this.solicitudes = solicitudes;
        this.medicos = medicos;
        this.transacciones = transacciones;
        this.notificaciones = new Notificaciones(notificador);
        this.reloj = reloj;
    }

    @Override
    public SolicitudAtencion asignar(UUID solicitudId) {
        SolicitudAtencion solicitud = transacciones.ejecutar(() -> {
            SolicitudAtencion encontrada = solicitudes.buscarParaActualizar(solicitudId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud", solicitudId));
            encontrada.verificarAsignable();
            Medico medico = medicos.buscarDisponiblesParaAsignar(encontrada.especialidad()).stream()
                    .filter(m -> m.puedeAtender(encontrada.especialidad()))
                    .findFirst()
                    .orElseThrow(() -> new SinMedicoDisponibleException(encontrada.especialidad()));
            encontrada.asignar(medico, reloj.instant());
            medicos.guardar(medico);
            solicitudes.guardar(encontrada);
            return encontrada;
        });
        return notificaciones.avisarUltimoCambio(solicitud);
    }
}
