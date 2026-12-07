package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.puerto.entrada.ConsultarSolicitudes;
import com.clinica.solicitudes.aplicacion.puerto.entrada.FiltroSolicitudes;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RecursoNoEncontradoException;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import com.clinica.solicitudes.dominio.EventoSolicitud;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.List;
import java.util.UUID;

public class ConsultarSolicitudesServicio implements ConsultarSolicitudes {

    private final SolicitudRepositorio repositorio;

    public ConsultarSolicitudesServicio(SolicitudRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public SolicitudAtencion porId(UUID solicitudId) {
        return repositorio.buscarPorId(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud", solicitudId));
    }

    @Override
    public List<SolicitudAtencion> listar(FiltroSolicitudes filtro) {
        return repositorio.buscar(filtro == null ? FiltroSolicitudes.todas() : filtro);
    }

    @Override
    public List<EventoSolicitud> historial(UUID solicitudId) {
        return porId(solicitudId).historial();
    }
}
