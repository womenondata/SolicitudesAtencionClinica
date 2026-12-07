package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.puerto.entrada.NuevaSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RegistrarSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.salida.NotificadorPort;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.Transacciones;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Paciente;
import com.clinica.solicitudes.dominio.PoliticaPrioridad;
import com.clinica.solicitudes.dominio.ReglaNegocioException;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.time.Clock;
import java.util.UUID;
import java.util.function.Supplier;

public class RegistrarSolicitudServicio implements RegistrarSolicitud {

    private final SolicitudRepositorio repositorio;
    private final PoliticaPrioridad politica;
    private final Transacciones transacciones;
    private final Notificaciones notificaciones;
    private final Clock reloj;
    private final Supplier<UUID> generadorIds;

    public RegistrarSolicitudServicio(SolicitudRepositorio repositorio, PoliticaPrioridad politica,
                                      Transacciones transacciones, NotificadorPort notificador,
                                      Clock reloj, Supplier<UUID> generadorIds) {
        this.repositorio = repositorio;
        this.politica = politica;
        this.transacciones = transacciones;
        this.notificaciones = new Notificaciones(notificador);
        this.reloj = reloj;
        this.generadorIds = generadorIds;
    }

    @Override
    public SolicitudAtencion registrar(NuevaSolicitud datos) {
        if (datos == null) {
            throw new ReglaNegocioException("Los datos de la solicitud son obligatorios");
        }
        Paciente paciente = new Paciente(datos.nombrePaciente(), datos.documentoPaciente());
        Especialidad especialidad = new Especialidad(datos.especialidad());
        SolicitudAtencion solicitud = SolicitudAtencion.crear(generadorIds.get(), paciente, especialidad,
                datos.descripcion(), politica, reloj.instant());
        transacciones.ejecutar(() -> {
            repositorio.guardar(solicitud);
            return solicitud;
        });
        return notificaciones.avisarUltimoCambio(solicitud);
    }
}
