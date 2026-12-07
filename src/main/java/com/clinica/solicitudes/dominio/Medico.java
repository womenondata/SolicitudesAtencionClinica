package com.clinica.solicitudes.dominio;

import java.util.Objects;
import java.util.UUID;

/** Medico que atiende solicitudes de su especialidad. Queda no disponible mientras tiene una solicitud asignada. */
public final class Medico {

    private final UUID id;
    private final String nombre;
    private final Especialidad especialidad;
    private boolean disponible;

    private Medico(UUID id, String nombre, Especialidad especialidad, boolean disponible) {
        this.id = Objects.requireNonNull(id, "id");
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre del medico es obligatorio");
        }
        if (especialidad == null) {
            throw new ReglaNegocioException("La especialidad del medico es obligatoria");
        }
        this.nombre = nombre.strip();
        this.especialidad = especialidad;
        this.disponible = disponible;
    }

    public static Medico nuevo(UUID id, String nombre, Especialidad especialidad) {
        return new Medico(id, nombre, especialidad, true);
    }

    public static Medico reconstituir(UUID id, String nombre, Especialidad especialidad, boolean disponible) {
        return new Medico(id, nombre, especialidad, disponible);
    }

    public boolean puedeAtender(Especialidad requerida) {
        return disponible && especialidad.equals(requerida);
    }

    void ocupar() {
        if (!disponible) {
            throw new ReglaNegocioException("El medico " + nombre + " no esta disponible");
        }
        disponible = false;
    }

    public void liberar() {
        disponible = true;
    }

    public UUID id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }

    public Especialidad especialidad() {
        return especialidad;
    }

    public boolean disponible() {
        return disponible;
    }
}
