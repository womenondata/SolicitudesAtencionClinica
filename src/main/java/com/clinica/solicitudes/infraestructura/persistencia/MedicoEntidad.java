package com.clinica.solicitudes.infraestructura.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.UUID;

@Entity
@Table(name = "medico", indexes = @Index(name = "ix_medico_especialidad", columnList = "especialidad, disponible"))
public class MedicoEntidad {

    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String especialidad;

    @Column(nullable = false)
    private boolean disponible;

    @Version
    private Long version;

    protected MedicoEntidad() {
    }

    MedicoEntidad(UUID id) {
        this.id = id;
    }

    void actualizar(String nombre, String especialidad, boolean disponible) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.disponible = disponible;
    }

    UUID getId() {
        return id;
    }

    String getNombre() {
        return nombre;
    }

    String getEspecialidad() {
        return especialidad;
    }

    boolean isDisponible() {
        return disponible;
    }
}
