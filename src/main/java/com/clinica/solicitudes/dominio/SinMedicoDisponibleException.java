package com.clinica.solicitudes.dominio;

/** No hay ningun medico disponible en la especialidad requerida. */
public class SinMedicoDisponibleException extends ReglaNegocioException {

    public SinMedicoDisponibleException(Especialidad especialidad) {
        super("No hay medicos disponibles en la especialidad " + especialidad.codigo());
    }
}
