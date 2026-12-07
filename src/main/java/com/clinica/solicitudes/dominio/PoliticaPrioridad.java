package com.clinica.solicitudes.dominio;

/**
 * Regla que clasifica la prioridad de una solicitud. Es una estrategia para poder cambiar el criterio
 * (por ejemplo, un triaje formal) sin tocar la solicitud ni los casos de uso.
 */
@FunctionalInterface
public interface PoliticaPrioridad {

    Prioridad clasificar(Especialidad especialidad, String descripcion);
}
