package com.clinica.solicitudes.aplicacion.puerto.salida;

import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Medico;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicoRepositorio {

    void guardar(Medico medico);

    Optional<Medico> buscarPorId(UUID id);

    /**
     * Medicos disponibles de la especialidad, bloqueados hasta el fin de la transaccion para que dos
     * asignaciones simultaneas no tomen al mismo medico. Orden estable (por nombre).
     */
    List<Medico> buscarDisponiblesParaAsignar(Especialidad especialidad);

    List<Medico> listar(Optional<Especialidad> especialidad);
}
