package com.clinica.solicitudes.infraestructura.persistencia;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MedicoJpaRepository extends JpaRepository<MedicoEntidad, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MedicoEntidad m where m.especialidad = :especialidad and m.disponible = true order by m.nombre, m.id")
    List<MedicoEntidad> disponiblesConBloqueo(@Param("especialidad") String especialidad);

    List<MedicoEntidad> findAllByOrderByNombreAsc();

    List<MedicoEntidad> findByEspecialidadOrderByNombreAsc(String especialidad);
}
