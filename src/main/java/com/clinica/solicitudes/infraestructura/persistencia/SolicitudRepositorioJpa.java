package com.clinica.solicitudes.infraestructura.persistencia;

import com.clinica.solicitudes.aplicacion.puerto.entrada.FiltroSolicitudes;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.EstadoSolicitud;
import com.clinica.solicitudes.dominio.EventoSolicitud;
import com.clinica.solicitudes.dominio.Paciente;
import com.clinica.solicitudes.dominio.Prioridad;
import com.clinica.solicitudes.dominio.SolicitudAtencion;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Adaptador de persistencia: traduce entre el agregado y las tablas. Los eventos ya guardados no se tocan. */
@Transactional
public class SolicitudRepositorioJpa implements SolicitudRepositorio {

    private final SolicitudJpaRepository jpa;

    public SolicitudRepositorioJpa(SolicitudJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardar(SolicitudAtencion solicitud) {
        SolicitudEntidad entidad = jpa.findById(solicitud.id()).orElseGet(() -> new SolicitudEntidad(solicitud.id()));
        entidad.actualizar(solicitud.paciente().nombre(), solicitud.paciente().documento(),
                solicitud.especialidad().codigo(), solicitud.descripcion(), solicitud.prioridad().name(),
                solicitud.fechaCreacion(), solicitud.estado().name(), solicitud.medicoAsignadoId().orElse(null));
        Set<UUID> guardados = entidad.getHistorial().stream().map(EventoEntidad::getId).collect(Collectors.toSet());
        solicitud.historial().stream()
                .filter(evento -> !guardados.contains(evento.id()))
                .map(evento -> new EventoEntidad(evento.id(), entidad,
                        evento.estadoAnterior() == null ? null : evento.estadoAnterior().name(),
                        evento.estadoNuevo().name(), evento.fecha(), evento.observacion()))
                .forEach(entidad.getHistorial()::add);
        jpa.save(entidad);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SolicitudAtencion> buscarPorId(UUID id) {
        return jpa.findById(id).map(SolicitudRepositorioJpa::aDominio);
    }

    @Override
    public Optional<SolicitudAtencion> buscarParaActualizar(UUID id) {
        return jpa.buscarConBloqueo(id).map(SolicitudRepositorioJpa::aDominio);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudAtencion> buscar(FiltroSolicitudes filtro) {
        String estado = filtro.estado().map(Enum::name).orElse(null);
        String especialidad = filtro.especialidad().map(Especialidad::codigo).orElse(null);
        return jpa.filtrar(estado, especialidad).stream().map(SolicitudRepositorioJpa::aDominio).toList();
    }

    static SolicitudAtencion aDominio(SolicitudEntidad e) {
        List<EventoSolicitud> historial = e.getHistorial().stream()
                .map(ev -> new EventoSolicitud(ev.getId(), e.getId(),
                        ev.getEstadoAnterior() == null ? null : EstadoSolicitud.valueOf(ev.getEstadoAnterior()),
                        EstadoSolicitud.valueOf(ev.getEstadoNuevo()), ev.getFecha(), ev.getObservacion()))
                .toList();
        return SolicitudAtencion.reconstituir(e.getId(),
                new Paciente(e.getNombrePaciente(), e.getDocumentoPaciente()),
                new Especialidad(e.getEspecialidad()), e.getDescripcion(), Prioridad.valueOf(e.getPrioridad()),
                e.getFechaCreacion(), EstadoSolicitud.valueOf(e.getEstado()), e.getMedicoAsignadoId(), historial);
    }
}
