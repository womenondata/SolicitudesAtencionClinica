package com.clinica.solicitudes.dominio;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Clasifica por terminos presentes en el motivo de consulta: si aparece un termino de prioridad alta,
 * ALTA; si no, uno de prioridad media, MEDIA; en otro caso, BAJA. Los terminos son configurables.
 */
public final class PoliticaPrioridadPorSintomas implements PoliticaPrioridad {

    private final Set<String> terminosAlta;
    private final Set<String> terminosMedia;

    public PoliticaPrioridadPorSintomas(Set<String> terminosAlta, Set<String> terminosMedia) {
        this.terminosAlta = normalizar(Objects.requireNonNull(terminosAlta));
        this.terminosMedia = normalizar(Objects.requireNonNull(terminosMedia));
    }

    @Override
    public Prioridad clasificar(Especialidad especialidad, String descripcion) {
        String texto = normalizar(descripcion);
        if (contieneAlguno(texto, terminosAlta)) {
            return Prioridad.ALTA;
        }
        if (contieneAlguno(texto, terminosMedia)) {
            return Prioridad.MEDIA;
        }
        return Prioridad.BAJA;
    }

    private static boolean contieneAlguno(String texto, Set<String> terminos) {
        return terminos.stream().anyMatch(texto::contains);
    }

    private static Set<String> normalizar(Set<String> terminos) {
        return terminos.stream()
                .map(PoliticaPrioridadPorSintomas::normalizar)
                .filter(t -> !t.isBlank())
                .collect(Collectors.toUnmodifiableSet());
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).strip();
    }
}
