package com.clinica.solicitudes.infraestructura.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** Historial de cambios de estado. Solo se insertan filas: no se actualizan ni se borran. */
@Entity
@Table(name = "evento_solicitud")
public class EventoEntidad {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false, updatable = false)
    private SolicitudEntidad solicitud;

    @Column(name = "estado_anterior", length = 15, updatable = false)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false, length = 15, updatable = false)
    private String estadoNuevo;

    @Column(nullable = false, updatable = false)
    private Instant fecha;

    @Column(length = 500, updatable = false)
    private String observacion;

    protected EventoEntidad() {
    }

    EventoEntidad(UUID id, SolicitudEntidad solicitud, String estadoAnterior, String estadoNuevo,
                  Instant fecha, String observacion) {
        this.id = id;
        this.solicitud = solicitud;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fecha = fecha;
        this.observacion = observacion;
    }

    UUID getId() {
        return id;
    }

    String getEstadoAnterior() {
        return estadoAnterior;
    }

    String getEstadoNuevo() {
        return estadoNuevo;
    }

    Instant getFecha() {
        return fecha;
    }

    String getObservacion() {
        return observacion;
    }
}
