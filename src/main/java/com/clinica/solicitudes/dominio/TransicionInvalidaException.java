package com.clinica.solicitudes.dominio;

/** El cambio de estado pedido no es valido desde el estado actual de la solicitud. */
public class TransicionInvalidaException extends ReglaNegocioException {

    public TransicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
