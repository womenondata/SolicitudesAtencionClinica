package com.clinica.solicitudes.dominio;

import java.util.regex.Pattern;

/** Paciente que solicita la atencion. El documento es dato personal: usar {@link #documentoEnmascarado()} en logs. */
public record Paciente(String nombre, String documento) {

    private static final Pattern FORMATO_DOCUMENTO = Pattern.compile("[A-Za-z0-9-]{5,20}");

    public Paciente {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre del paciente es obligatorio");
        }
        if (documento == null || documento.isBlank()) {
            throw new ReglaNegocioException("El documento del paciente es obligatorio");
        }
        nombre = nombre.strip();
        documento = documento.strip();
        if (!FORMATO_DOCUMENTO.matcher(documento).matches()) {
            throw new ReglaNegocioException("El documento del paciente debe tener entre 5 y 20 letras, numeros o guiones");
        }
    }

    /** Deja visibles solo los ultimos 4 caracteres: 12345678 -> ****5678. */
    public String documentoEnmascarado() {
        return "****" + documento.substring(documento.length() - 4);
    }

    /** Evita que el documento completo termine en logs por un toString implicito. */
    @Override
    public String toString() {
        return "Paciente[" + documentoEnmascarado() + "]";
    }
}
