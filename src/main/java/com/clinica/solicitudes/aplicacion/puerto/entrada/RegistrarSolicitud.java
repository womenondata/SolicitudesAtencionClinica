package com.clinica.solicitudes.aplicacion.puerto.entrada;

import com.clinica.solicitudes.dominio.SolicitudAtencion;

public interface RegistrarSolicitud {

    SolicitudAtencion registrar(NuevaSolicitud datos);
}
