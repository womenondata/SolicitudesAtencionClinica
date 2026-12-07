package com.clinica.solicitudes.aplicacion.dobles;

import com.clinica.solicitudes.aplicacion.puerto.entrada.FiltroSolicitudes;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Doble del puerto de persistencia. Guarda copias para detectar cambios no guardados. */
public class SolicitudesEnMemoria implements SolicitudRepositorio {

    private final Map<UUID, SolicitudAtencion> datos = new LinkedHashMap<>();
    public final List<UUID> bloqueadas = new ArrayList<>();
    public int guardados;

    @Override
    public void guardar(SolicitudAtencion solicitud) {
        guardados++;
        datos.put(solicitud.id(), copia(solicitud));
    }

    @Override
    public Optional<SolicitudAtencion> buscarPorId(UUID id) {
        return Optional.ofNullable(datos.get(id)).map(SolicitudesEnMemoria::copia);
    }

    @Override
    public Optional<SolicitudAtencion> buscarParaActualizar(UUID id) {
        bloqueadas.add(id);
        return buscarPorId(id);
    }

    @Override
    public List<SolicitudAtencion> buscar(FiltroSolicitudes filtro) {
        return datos.values().stream()
                .filter(s -> filtro.estado().map(e -> e == s.estado()).orElse(true))
                .filter(s -> filtro.especialidad().map(e -> e.equals(s.especialidad())).orElse(true))
                .sorted(Comparator.comparing(SolicitudAtencion::fechaCreacion).reversed())
                .map(SolicitudesEnMemoria::copia)
                .toList();
    }

    private static SolicitudAtencion copia(SolicitudAtencion s) {
        return SolicitudAtencion.reconstituir(s.id(), s.paciente(), s.especialidad(), s.descripcion(), s.prioridad(),
                s.fechaCreacion(), s.estado(), s.medicoAsignadoId().orElse(null), s.historial());
    }
}
