package com.clinica.solicitudes.infraestructura.rest;

import com.clinica.solicitudes.aplicacion.puerto.entrada.AsignarMedico;
import com.clinica.solicitudes.aplicacion.puerto.entrada.CerrarSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.entrada.ConsultarSolicitudes;
import com.clinica.solicitudes.aplicacion.puerto.entrada.FiltroSolicitudes;
import com.clinica.solicitudes.aplicacion.puerto.entrada.NuevaSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RegistrarSolicitud;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RevisarSolicitud;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.EstadoSolicitud;
import com.clinica.solicitudes.dominio.SolicitudAtencion;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/** Adaptador de entrada HTTP. Solo traduce: no contiene reglas de negocio. */
@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private final RegistrarSolicitud registrar;
    private final RevisarSolicitud revisar;
    private final AsignarMedico asignar;
    private final CerrarSolicitud cerrar;
    private final ConsultarSolicitudes consultar;

    public SolicitudController(RegistrarSolicitud registrar, RevisarSolicitud revisar, AsignarMedico asignar,
                               CerrarSolicitud cerrar, ConsultarSolicitudes consultar) {
        this.registrar = registrar;
        this.revisar = revisar;
        this.asignar = asignar;
        this.cerrar = cerrar;
        this.consultar = consultar;
    }

    @PostMapping
    ResponseEntity<SolicitudRespuesta> registrar(@Valid @RequestBody SolicitudPeticion peticion) {
        SolicitudAtencion creada = registrar.registrar(new NuevaSolicitud(peticion.nombrePaciente(),
                peticion.documentoPaciente(), peticion.especialidad(), peticion.descripcion()));
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(SolicitudRespuesta.de(creada));
    }

    @GetMapping("/{id}")
    SolicitudRespuesta porId(@PathVariable UUID id) {
        return SolicitudRespuesta.de(consultar.porId(id));
    }

    @GetMapping
    List<SolicitudRespuesta> listar(@RequestParam(required = false) EstadoSolicitud estado,
                                    @RequestParam(required = false) String especialidad) {
        Especialidad filtroEspecialidad = especialidad == null || especialidad.isBlank()
                ? null : new Especialidad(especialidad);
        return consultar.listar(FiltroSolicitudes.de(estado, filtroEspecialidad)).stream()
                .map(SolicitudRespuesta::de).toList();
    }

    @GetMapping("/{id}/historial")
    List<EventoRespuesta> historial(@PathVariable UUID id) {
        return consultar.historial(id).stream().map(EventoRespuesta::de).toList();
    }

    @PostMapping("/{id}/revision")
    SolicitudRespuesta iniciarRevision(@PathVariable UUID id,
                                       @Valid @RequestBody(required = false) ObservacionPeticion peticion) {
        return SolicitudRespuesta.de(revisar.iniciarRevision(id, ObservacionPeticion.de(peticion)));
    }

    @PostMapping("/{id}/asignacion")
    SolicitudRespuesta asignar(@PathVariable UUID id) {
        return SolicitudRespuesta.de(asignar.asignar(id));
    }

    @PostMapping("/{id}/rechazo")
    SolicitudRespuesta rechazar(@PathVariable UUID id, @Valid @RequestBody ObservacionPeticion peticion) {
        return SolicitudRespuesta.de(revisar.rechazar(id, ObservacionPeticion.de(peticion)));
    }

    @PostMapping("/{id}/cierre")
    SolicitudRespuesta cerrar(@PathVariable UUID id,
                              @Valid @RequestBody(required = false) ObservacionPeticion peticion) {
        return SolicitudRespuesta.de(cerrar.cerrar(id, ObservacionPeticion.de(peticion)));
    }
}
