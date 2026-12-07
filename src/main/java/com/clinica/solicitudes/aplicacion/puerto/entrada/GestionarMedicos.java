package com.clinica.solicitudes.aplicacion.puerto.entrada;

import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Medico;

import java.util.List;
import java.util.Optional;

public interface GestionarMedicos {

    Medico registrar(NuevoMedico datos);

    List<Medico> listar(Optional<Especialidad> especialidad);
}
