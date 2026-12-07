package com.clinica.solicitudes.aplicacion.puerto.entrada;

/** Datos para registrar una solicitud. La prioridad no se recibe: la clasifica la politica del dominio. */
public record NuevaSolicitud(String nombrePaciente, String documentoPaciente, String especialidad,
                             String descripcion) {
}
