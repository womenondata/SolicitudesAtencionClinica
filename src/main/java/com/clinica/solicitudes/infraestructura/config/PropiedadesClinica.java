package com.clinica.solicitudes.infraestructura.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Set;

/**
 * Configuracion externa: terminos de la politica de prioridad y medicos de carga inicial (solo demo/local).
 */
@ConfigurationProperties(prefix = "clinica")
public record PropiedadesClinica(Prioridad prioridad, List<MedicoInicial> medicosIniciales) {

    public PropiedadesClinica {
        prioridad = prioridad == null ? new Prioridad(Set.of(), Set.of()) : prioridad;
        medicosIniciales = medicosIniciales == null ? List.of() : List.copyOf(medicosIniciales);
    }

    public record Prioridad(Set<String> terminosAlta, Set<String> terminosMedia) {

        public Prioridad {
            terminosAlta = terminosAlta == null ? Set.of() : Set.copyOf(terminosAlta);
            terminosMedia = terminosMedia == null ? Set.of() : Set.copyOf(terminosMedia);
        }
    }

    public record MedicoInicial(String nombre, String especialidad) {
    }
}
