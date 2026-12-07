package com.clinica.solicitudes.dominio;

import java.time.Instant;
import java.util.UUID;

/** Datos de prueba ficticios. */
public final class Fixtures {

    public static final Instant AHORA = Instant.parse("2026-01-10T14:00:00Z");
    public static final String MOTIVO = "Control anual con dolor leve en la rodilla derecha";
    public static final PoliticaPrioridad SIEMPRE_MEDIA = (especialidad, descripcion) -> Prioridad.MEDIA;

    private Fixtures() {
    }

    public static Paciente paciente() {
        return new Paciente("Maria Perez", "12345678");
    }

    public static Especialidad cardiologia() {
        return Especialidad.de("CARDIOLOGIA");
    }

    public static SolicitudAtencion creada() {
        return SolicitudAtencion.crear(UUID.randomUUID(), paciente(), cardiologia(), MOTIVO, SIEMPRE_MEDIA, AHORA);
    }

    public static SolicitudAtencion enRevision() {
        SolicitudAtencion solicitud = creada();
        solicitud.iniciarRevision(null, AHORA.plusSeconds(60));
        return solicitud;
    }

    public static Medico medicoCardiologia() {
        return Medico.nuevo(UUID.randomUUID(), "Ana Rojas", cardiologia());
    }

    public static SolicitudAtencion asignada() {
        SolicitudAtencion solicitud = enRevision();
        solicitud.asignar(medicoCardiologia(), AHORA.plusSeconds(120));
        return solicitud;
    }
}
