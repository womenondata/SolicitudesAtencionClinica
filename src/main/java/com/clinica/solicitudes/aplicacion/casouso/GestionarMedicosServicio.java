package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.puerto.entrada.GestionarMedicos;
import com.clinica.solicitudes.aplicacion.puerto.entrada.NuevoMedico;
import com.clinica.solicitudes.aplicacion.puerto.salida.MedicoRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.Transacciones;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Medico;
import com.clinica.solicitudes.dominio.ReglaNegocioException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public class GestionarMedicosServicio implements GestionarMedicos {

    private final MedicoRepositorio repositorio;
    private final Transacciones transacciones;
    private final Supplier<UUID> generadorIds;

    public GestionarMedicosServicio(MedicoRepositorio repositorio, Transacciones transacciones,
                                    Supplier<UUID> generadorIds) {
        this.repositorio = repositorio;
        this.transacciones = transacciones;
        this.generadorIds = generadorIds;
    }

    @Override
    public Medico registrar(NuevoMedico datos) {
        if (datos == null) {
            throw new ReglaNegocioException("Los datos del medico son obligatorios");
        }
        Medico medico = Medico.nuevo(generadorIds.get(), datos.nombre(), new Especialidad(datos.especialidad()));
        return transacciones.ejecutar(() -> {
            repositorio.guardar(medico);
            return medico;
        });
    }

    @Override
    public List<Medico> listar(Optional<Especialidad> especialidad) {
        return repositorio.listar(especialidad == null ? Optional.empty() : especialidad);
    }
}
