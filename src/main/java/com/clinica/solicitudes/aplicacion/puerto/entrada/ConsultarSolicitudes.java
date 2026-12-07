package com.clinica.solicitudes.aplicacion.puerto.entrada;

import com.clinica.solicitudes.dominio.EventoSolicitud;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.List;
import java.util.UUID;

public interface ConsultarSolicitudes {

    SolicitudAtencion porId(UUID solicitudId);

    List<SolicitudAtencion> listar(FiltroSolicitudes filtro);

    List<EventoSolicitud> historial(UUID solicitudId);
}
