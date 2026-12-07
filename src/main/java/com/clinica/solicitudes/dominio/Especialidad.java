package com.clinica.solicitudes.dominio;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Especialidad medica. Es un valor abierto (no un enum) para que la clinica agregue especialidades
 * sin cambiar codigo. Se normaliza a mayusculas sin tildes: "Pediatría" -> "PEDIATRIA".
 */
public record Especialidad(String codigo) {

    public Especialidad {
        if (codigo == null || codigo.isBlank()) {
            throw new ReglaNegocioException("La especialidad es obligatoria");
        }
        codigo = normalizar(codigo);
    }

    public static Especialidad de(String codigo) {
        return new Especialidad(codigo);
    }

    private static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto.strip(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toUpperCase(Locale.ROOT).replaceAll("\\s+", "_");
    }
}
