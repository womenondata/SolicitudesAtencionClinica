package com.clinica.solicitudes.infraestructura.rest;

import com.clinica.solicitudes.aplicacion.puerto.entrada.GestionarMedicos;
import com.clinica.solicitudes.aplicacion.puerto.entrada.NuevoMedico;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Medico;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    private final GestionarMedicos medicos;

    public MedicoController(GestionarMedicos medicos) {
        this.medicos = medicos;
    }

    @PostMapping
    ResponseEntity<MedicoRespuesta> registrar(@Valid @RequestBody MedicoPeticion peticion) {
        Medico medico = medicos.registrar(new NuevoMedico(peticion.nombre(), peticion.especialidad()));
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(medico.id()).toUri()).body(MedicoRespuesta.de(medico));
    }

    @GetMapping
    List<MedicoRespuesta> listar(@RequestParam(required = false) String especialidad) {
        Optional<Especialidad> filtro = especialidad == null || especialidad.isBlank()
                ? Optional.empty() : Optional.of(new Especialidad(especialidad));
        return medicos.listar(filtro).stream().map(MedicoRespuesta::de).toList();
    }
}
