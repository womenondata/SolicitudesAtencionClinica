package com.clinica.solicitudes.aplicacion.puerto.entrada;

import java.util.UUID;

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, UUID id) {
        super("No se encontro " + recurso.toLowerCase(java.util.Locale.ROOT) + " con id " + id);
    }
}
