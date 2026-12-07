package com.clinica.solicitudes.infraestructura.persistencia;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SolicitudJpaRepository extends JpaRepository<SolicitudEntidad, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SolicitudEntidad s where s.id = :id")
    Optional<SolicitudEntidad> buscarConBloqueo(@Param("id") UUID id);

    @Query("""
            select s from SolicitudEntidad s
            where (:estado is null or s.estado = :estado)
              and (:especialidad is null or s.especialidad = :especialidad)
            order by s.fechaCreacion desc, s.id
            """)
    List<SolicitudEntidad> filtrar(@Param("estado") String estado, @Param("especialidad") String especialidad);
}
