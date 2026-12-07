package com.clinica.solicitudes.dominio;

/** Una regla de negocio fue incumplida. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
