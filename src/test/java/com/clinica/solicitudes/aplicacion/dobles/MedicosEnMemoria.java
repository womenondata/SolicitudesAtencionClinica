package com.clinica.solicitudes.aplicacion.dobles;

import com.clinica.solicitudes.aplicacion.puerto.salida.MedicoRepositorio;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Medico;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class MedicosEnMemoria implements MedicoRepositorio {

    private final Map<UUID, Medico> datos = new LinkedHashMap<>();
    public int guardados;

    @Override
    public void guardar(Medico medico) {
        guardados++;
        datos.put(medico.id(), copia(medico));
    }

    @Override
    public Optional<Medico> buscarPorId(UUID id) {
        return Optional.ofNullable(datos.get(id)).map(MedicosEnMemoria::copia);
    }

    @Override
    public List<Medico> buscarDisponiblesParaAsignar(Especialidad especialidad) {
        return datos.values().stream().filter(m -> m.puedeAtender(especialidad))
                .sorted(Comparator.comparing(Medico::nombre)).map(MedicosEnMemoria::copia).toList();
    }

    @Override
    public List<Medico> listar(Optional<Especialidad> especialidad) {
        return datos.values().stream()
                .filter(m -> especialidad.map(e -> e.equals(m.especialidad())).orElse(true))
                .sorted(Comparator.comparing(Medico::nombre)).map(MedicosEnMemoria::copia).toList();
    }

    private static Medico copia(Medico m) {
        return Medico.reconstituir(m.id(), m.nombre(), m.especialidad(), m.disponible());
    }
}
