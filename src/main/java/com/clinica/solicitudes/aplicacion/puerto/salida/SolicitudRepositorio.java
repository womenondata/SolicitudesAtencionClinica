package com.clinica.solicitudes.aplicacion.puerto.salida;

import com.clinica.solicitudes.aplicacion.puerto.entrada.FiltroSolicitudes;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Persistencia de solicitudes con su historial. Guardar es atomico: solicitud y eventos nuevos juntos. */
public interface SolicitudRepositorio {

    void guardar(SolicitudAtencion solicitud);

    Optional<SolicitudAtencion> buscarPorId(UUID id);

    /** Igual que buscarPorId, pero bloquea la solicitud hasta el fin de la transaccion para modificarla. */
    Optional<SolicitudAtencion> buscarParaActualizar(UUID id);

    /** Resultado ordenado de la mas reciente a la mas antigua. */
    List<SolicitudAtencion> buscar(FiltroSolicitudes filtro);
}
