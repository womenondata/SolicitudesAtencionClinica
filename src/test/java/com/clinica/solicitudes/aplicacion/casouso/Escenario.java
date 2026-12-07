package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.dobles.MedicosEnMemoria;
import com.clinica.solicitudes.aplicacion.dobles.NotificadorEspia;
import com.clinica.solicitudes.aplicacion.dobles.SolicitudesEnMemoria;
import com.clinica.solicitudes.aplicacion.dobles.TransaccionesFalsas;
import com.clinica.solicitudes.aplicacion.puerto.entrada.NuevaSolicitud;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Medico;
import com.clinica.solicitudes.dominio.PoliticaPrioridadPorSintomas;
import com.clinica.solicitudes.dominio.SolicitudAtencion;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;

/** Arma los casos de uso con dobles en memoria, como lo haria la raiz de composicion. */
class Escenario {

    static final Instant AHORA = Instant.parse("2026-01-10T14:00:00Z");

    final SolicitudesEnMemoria solicitudes = new SolicitudesEnMemoria();
    final MedicosEnMemoria medicos = new MedicosEnMemoria();
    final TransaccionesFalsas transacciones = new TransaccionesFalsas();
    final NotificadorEspia notificador = new NotificadorEspia();
    final Clock reloj = Clock.fixed(AHORA, ZoneOffset.UTC);

    final RegistrarSolicitudServicio registrar = new RegistrarSolicitudServicio(solicitudes,
            new PoliticaPrioridadPorSintomas(Set.of("sangrado"), Set.of("fiebre")), transacciones, notificador,
            reloj, UUID::randomUUID);
    final RevisarSolicitudServicio revisar = new RevisarSolicitudServicio(solicitudes, transacciones, notificador, reloj);
    final AsignarMedicoServicio asignar = new AsignarMedicoServicio(solicitudes, medicos, transacciones, notificador, reloj);
    final CerrarSolicitudServicio cerrar = new CerrarSolicitudServicio(solicitudes, medicos, transacciones, notificador, reloj);
    final ConsultarSolicitudesServicio consultar = new ConsultarSolicitudesServicio(solicitudes);
    final GestionarMedicosServicio gestionarMedicos = new GestionarMedicosServicio(medicos, transacciones, UUID::randomUUID);

    static NuevaSolicitud datos(String especialidad, String descripcion) {
        return new NuevaSolicitud("Maria Perez", "12345678", especialidad, descripcion);
    }

    SolicitudAtencion registrada(String especialidad) {
        return registrar.registrar(datos(especialidad, "Control con fiebre leve desde hace dos dias"));
    }

    SolicitudAtencion enRevision(String especialidad) {
        return revisar.iniciarRevision(registrada(especialidad).id(), null);
    }

    Medico medico(String nombre, String especialidad, boolean disponible) {
        Medico m = Medico.reconstituir(UUID.randomUUID(), nombre, Especialidad.de(especialidad), disponible);
        medicos.guardar(m);
        return m;
    }
}
