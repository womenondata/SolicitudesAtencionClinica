package com.clinica.solicitudes.dominio;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Agregado raiz: una solicitud de atencion clinica y su historial de cambios de estado.
 * Todo cambio de estado pasa por {@link #cambiarEstado}, que valida la transicion y deja el evento
 * en el historial; asi la trazabilidad no depende de que el caso de uso se acuerde de registrarla.
 */
public final class SolicitudAtencion {

    public static final int LONGITUD_MINIMA_DESCRIPCION = 20;
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 1000;

    private final UUID id;
    private final Paciente paciente;
    private final Especialidad especialidad;
    private final String descripcion;
    private final Prioridad prioridad;
    private final Instant fechaCreacion;
    private EstadoSolicitud estado;
    private UUID medicoAsignadoId;
    private final List<EventoSolicitud> historial;

    private SolicitudAtencion(UUID id, Paciente paciente, Especialidad especialidad, String descripcion,
                              Prioridad prioridad, Instant fechaCreacion, EstadoSolicitud estado,
                              UUID medicoAsignadoId, List<EventoSolicitud> historial) {
        this.id = Objects.requireNonNull(id, "id");
        this.paciente = paciente;
        this.especialidad = especialidad;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.fechaCreacion = Objects.requireNonNull(fechaCreacion, "fechaCreacion");
        this.estado = Objects.requireNonNull(estado, "estado");
        this.medicoAsignadoId = medicoAsignadoId;
        this.historial = new ArrayList<>(historial);
    }

    /** Registra una solicitud nueva en estado CREADA, validando la informacion minima. */
    public static SolicitudAtencion crear(UUID id, Paciente paciente, Especialidad especialidad,
                                          String descripcion, PoliticaPrioridad politica, Instant ahora) {
        if (paciente == null) {
            throw new ReglaNegocioException("No se puede crear una solicitud sin paciente");
        }
        if (especialidad == null) {
            throw new ReglaNegocioException("No se puede crear una solicitud sin especialidad");
        }
        String motivo = validarDescripcion(descripcion);
        Prioridad prioridad = Objects.requireNonNull(politica, "politica").clasificar(especialidad, motivo);
        SolicitudAtencion solicitud = new SolicitudAtencion(id, paciente, especialidad, motivo,
                Objects.requireNonNull(prioridad, "prioridad"), ahora, EstadoSolicitud.CREADA, null, List.of());
        solicitud.registrarEvento(null, EstadoSolicitud.CREADA, ahora,
                "Solicitud registrada con prioridad " + prioridad);
        return solicitud;
    }

    /** Reconstruye una solicitud guardada; no valida transiciones ni genera eventos. */
    public static SolicitudAtencion reconstituir(UUID id, Paciente paciente, Especialidad especialidad,
                                                 String descripcion, Prioridad prioridad, Instant fechaCreacion,
                                                 EstadoSolicitud estado, UUID medicoAsignadoId,
                                                 List<EventoSolicitud> historial) {
        return new SolicitudAtencion(id, paciente, especialidad, descripcion, prioridad, fechaCreacion,
                estado, medicoAsignadoId, historial);
    }

    public void iniciarRevision(String observacion, Instant ahora) {
        cambiarEstado(EstadoSolicitud.EN_REVISION, ahora, textoOPorDefecto(observacion, "Solicitud en revision"));
    }

    /** Falla si la solicitud no puede recibir medico. Permite validar el estado antes de buscar medicos. */
    public void verificarAsignable() {
        if (estado == EstadoSolicitud.RECHAZADA || estado == EstadoSolicitud.CERRADA) {
            throw new TransicionInvalidaException("No se puede asignar una solicitud " + estado);
        }
        if (!estado.puedeCambiarA(EstadoSolicitud.ASIGNADA)) {
            throw new TransicionInvalidaException(
                    "Solo se puede asignar una solicitud EN_REVISION; estado actual: " + estado);
        }
    }

    public void asignar(Medico medico, Instant ahora) {
        verificarAsignable();
        Objects.requireNonNull(medico, "medico");
        if (!medico.especialidad().equals(especialidad)) {
            throw new ReglaNegocioException("El medico no pertenece a la especialidad " + especialidad.codigo());
        }
        medico.ocupar();
        cambiarEstado(EstadoSolicitud.ASIGNADA, ahora,
                "Asignada al medico " + medico.nombre() + " (" + medico.id() + ")");
        medicoAsignadoId = medico.id();
    }

    public void rechazar(String motivo, Instant ahora) {
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("El motivo del rechazo es obligatorio");
        }
        cambiarEstado(EstadoSolicitud.RECHAZADA, ahora, motivo.strip());
    }

    public void cerrar(String observacion, Instant ahora) {
        if (estado != EstadoSolicitud.ASIGNADA) {
            throw new TransicionInvalidaException(
                    "No se puede cerrar una solicitud que no haya sido asignada; estado actual: " + estado);
        }
        cambiarEstado(EstadoSolicitud.CERRADA, ahora, textoOPorDefecto(observacion, "Atencion finalizada"));
    }

    private void cambiarEstado(EstadoSolicitud nuevo, Instant ahora, String observacion) {
        if (!estado.puedeCambiarA(nuevo)) {
            throw new TransicionInvalidaException("Transicion no permitida: " + estado + " -> " + nuevo);
        }
        EstadoSolicitud anterior = estado;
        estado = nuevo;
        registrarEvento(anterior, nuevo, ahora, observacion);
    }

    private void registrarEvento(EstadoSolicitud anterior, EstadoSolicitud nuevo, Instant ahora, String observacion) {
        historial.add(new EventoSolicitud(UUID.randomUUID(), id, anterior, nuevo,
                Objects.requireNonNull(ahora, "ahora"), observacion));
    }

    private static String validarDescripcion(String descripcion) {
        String texto = descripcion == null ? "" : descripcion.strip();
        if (texto.length() < LONGITUD_MINIMA_DESCRIPCION) {
            throw new ReglaNegocioException("La descripcion del motivo debe tener al menos "
                    + LONGITUD_MINIMA_DESCRIPCION + " caracteres");
        }
        if (texto.length() > LONGITUD_MAXIMA_DESCRIPCION) {
            throw new ReglaNegocioException("La descripcion del motivo no puede superar "
                    + LONGITUD_MAXIMA_DESCRIPCION + " caracteres");
        }
        return texto;
    }

    private static String textoOPorDefecto(String texto, String porDefecto) {
        return texto == null || texto.isBlank() ? porDefecto : texto.strip();
    }

    public UUID id() {
        return id;
    }

    public Paciente paciente() {
        return paciente;
    }

    public Especialidad especialidad() {
        return especialidad;
    }

    public String descripcion() {
        return descripcion;
    }

    public Prioridad prioridad() {
        return prioridad;
    }

    public Instant fechaCreacion() {
        return fechaCreacion;
    }

    public EstadoSolicitud estado() {
        return estado;
    }

    public Optional<UUID> medicoAsignadoId() {
        return Optional.ofNullable(medicoAsignadoId);
    }

    public List<EventoSolicitud> historial() {
        return Collections.unmodifiableList(historial);
    }

    /** Ultimo evento registrado: el que corresponde al cambio de estado mas reciente. */
    public EventoSolicitud ultimoEvento() {
        return historial.getLast();
    }
}
