package com.clinica.solicitudes.aplicacion.dobles;

import com.clinica.solicitudes.aplicacion.puerto.salida.NotificadorPort;
import com.clinica.solicitudes.dominio.EventoSolicitud;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.ArrayList;
import java.util.List;

public class NotificadorEspia implements NotificadorPort {

    public final List<EventoSolicitud> eventos = new ArrayList<>();
    public boolean fallar;

    @Override
    public void notificar(SolicitudAtencion solicitud, EventoSolicitud evento) {
        if (fallar) {
            throw new IllegalStateException("canal caido");
        }
        eventos.add(evento);
    }
}
