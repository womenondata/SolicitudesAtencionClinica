package com.clinica.solicitudes.aplicacion.puerto.entrada;

import java.util.UUID;

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, UUID id) {
        super(recurso + " no encontrado: " + id);
    }
}
