package com.clinica.solicitudes.infraestructura.persistencia;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Modelo de tabla de la solicitud. Separado del dominio para que el dominio no dependa de JPA. */
@Entity
@Table(name = "solicitud_atencion", indexes = {
        @Index(name = "ix_solicitud_estado", columnList = "estado"),
        @Index(name = "ix_solicitud_especialidad", columnList = "especialidad")
})
public class SolicitudEntidad {

    @Id
    private UUID id;

    @Column(name = "nombre_paciente", nullable = false, length = 150)
    private String nombrePaciente;

    @Column(name = "documento_paciente", nullable = false, length = 20)
    private String documentoPaciente;

    @Column(nullable = false, length = 60)
    private String especialidad;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(nullable = false, length = 10)
    private String prioridad;

    @Column(name = "fecha_creacion", nullable = false)
    private Instant fechaCreacion;

    @Column(nullable = false, length = 15)
    private String estado;

    @Column(name = "medico_asignado_id")
    private UUID medicoAsignadoId;

    @Version
    private Long version;

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("fecha ASC")
    @BatchSize(size = 50)
    private List<EventoEntidad> historial = new ArrayList<>();

    protected SolicitudEntidad() {
    }

    SolicitudEntidad(UUID id) {
        this.id = id;
    }

    void actualizar(String nombrePaciente, String documentoPaciente, String especialidad, String descripcion,
                    String prioridad, Instant fechaCreacion, String estado, UUID medicoAsignadoId) {
        this.nombrePaciente = nombrePaciente;
        this.documentoPaciente = documentoPaciente;
        this.especialidad = especialidad;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.fechaCreacion = fechaCreacion;
        this.estado = estado;
        this.medicoAsignadoId = medicoAsignadoId;
    }

    UUID getId() {
        return id;
    }

    String getNombrePaciente() {
        return nombrePaciente;
    }

    String getDocumentoPaciente() {
        return documentoPaciente;
    }

    String getEspecialidad() {
        return especialidad;
    }

    String getDescripcion() {
        return descripcion;
    }

    String getPrioridad() {
        return prioridad;
    }

    Instant getFechaCreacion() {
        return fechaCreacion;
    }

    String getEstado() {
        return estado;
    }

    UUID getMedicoAsignadoId() {
        return medicoAsignadoId;
    }

    List<EventoEntidad> getHistorial() {
        return historial;
    }
}
