package com.clinica.solicitudes.infraestructura.persistencia;

import com.clinica.solicitudes.aplicacion.puerto.salida.MedicoRepositorio;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Medico;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public class MedicoRepositorioJpa implements MedicoRepositorio {

    private final MedicoJpaRepository jpa;

    public MedicoRepositorioJpa(MedicoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardar(Medico medico) {
        MedicoEntidad entidad = jpa.findById(medico.id()).orElseGet(() -> new MedicoEntidad(medico.id()));
        entidad.actualizar(medico.nombre(), medico.especialidad().codigo(), medico.disponible());
        jpa.save(entidad);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Medico> buscarPorId(UUID id) {
        return jpa.findById(id).map(MedicoRepositorioJpa::aDominio);
    }

    @Override
    public List<Medico> buscarDisponiblesParaAsignar(Especialidad especialidad) {
        return jpa.disponiblesConBloqueo(especialidad.codigo()).stream().map(MedicoRepositorioJpa::aDominio).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Medico> listar(Optional<Especialidad> especialidad) {
        List<MedicoEntidad> entidades = especialidad
                .map(e -> jpa.findByEspecialidadOrderByNombreAsc(e.codigo()))
                .orElseGet(jpa::findAllByOrderByNombreAsc);
        return entidades.stream().map(MedicoRepositorioJpa::aDominio).toList();
    }

    private static Medico aDominio(MedicoEntidad e) {
        return Medico.reconstituir(e.getId(), e.getNombre(), new Especialidad(e.getEspecialidad()), e.isDisponible());
    }
}
