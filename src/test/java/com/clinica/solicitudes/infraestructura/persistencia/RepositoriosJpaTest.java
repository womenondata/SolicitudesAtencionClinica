package com.clinica.solicitudes.infraestructura.persistencia;

import com.clinica.solicitudes.aplicacion.puerto.entrada.FiltroSolicitudes;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.EstadoSolicitud;
import com.clinica.solicitudes.dominio.Medico;
import com.clinica.solicitudes.dominio.Paciente;
import com.clinica.solicitudes.dominio.Prioridad;
import com.clinica.solicitudes.dominio.SolicitudAtencion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.clinica.solicitudes.aplicacion.puerto.salida.MedicoRepositorio;
import com.clinica.solicitudes.aplicacion.puerto.salida.SolicitudRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Adaptadores de persistencia contra H2: mapeo ida y vuelta, historial acumulado, filtros y bloqueo. */
@SpringBootTest
@Transactional
class RepositoriosJpaTest {

    private static final Instant T0 = Instant.parse("2026-01-10T14:00:00Z");

    @Autowired
    private SolicitudRepositorio solicitudRepositorio;

    @Autowired
    private MedicoRepositorio medicoRepositorio;

    @Autowired
    private SolicitudJpaRepository solicitudJpa;

    @Autowired
    private MedicoJpaRepository medicoJpa;

    @BeforeEach
    void limpiar() {
        solicitudJpa.deleteAll();
        medicoJpa.deleteAll();
    }

    private SolicitudRepositorio solicitudes() {
        return solicitudRepositorio;
    }

    private MedicoRepositorio medicos() {
        return medicoRepositorio;
    }

    private static SolicitudAtencion nueva(String especialidad, Instant cuando) {
        return SolicitudAtencion.crear(UUID.randomUUID(), new Paciente("Maria Perez", "12345678"),
                Especialidad.de(especialidad), "Control anual de rutina con examenes", (e, d) -> Prioridad.BAJA, cuando);
    }

    @Test
    void guarda_y_recupera_la_solicitud_con_historial_acumulado() {
        SolicitudRepositorio repo = solicitudes();
        MedicoRepositorio medicos = medicos();
        Medico medico = Medico.nuevo(UUID.randomUUID(), "Ana Rojas", Especialidad.de("CARDIOLOGIA"));
        medicos.guardar(medico);
        SolicitudAtencion s = nueva("CARDIOLOGIA", T0);
        repo.guardar(s);

        SolicitudAtencion leida = repo.buscarParaActualizar(s.id()).orElseThrow();
        leida.iniciarRevision("ok", T0.plusSeconds(10));
        leida.asignar(medico, T0.plusSeconds(20));
        repo.guardar(leida);
        medicos.guardar(medico);

        SolicitudAtencion final_ = repo.buscarPorId(s.id()).orElseThrow();
        assertThat(final_.estado()).isEqualTo(EstadoSolicitud.ASIGNADA);
        assertThat(final_.paciente()).isEqualTo(s.paciente());
        assertThat(final_.prioridad()).isEqualTo(Prioridad.BAJA);
        assertThat(final_.descripcion()).isEqualTo(s.descripcion());
        assertThat(final_.fechaCreacion()).isEqualTo(T0);
        assertThat(final_.medicoAsignadoId()).contains(medico.id());
        assertThat(final_.historial()).hasSize(3);
        assertThat(final_.historial().get(0).estadoAnterior()).isNull();
        assertThat(final_.historial().get(2).estadoAnterior()).isEqualTo(EstadoSolicitud.EN_REVISION);
        assertThat(medicos.buscarPorId(medico.id()).orElseThrow().disponible()).isFalse();
        assertThat(repo.buscarPorId(UUID.randomUUID())).isEmpty();
    }

    @Test
    void filtra_por_estado_y_especialidad_de_la_mas_reciente_a_la_mas_antigua() {
        SolicitudRepositorio repo = solicitudes();
        SolicitudAtencion vieja = nueva("CARDIOLOGIA", T0);
        SolicitudAtencion reciente = nueva("CARDIOLOGIA", T0.plusSeconds(60));
        SolicitudAtencion pediatria = nueva("PEDIATRIA", T0.plusSeconds(30));
        pediatria.rechazar("duplicada", T0.plusSeconds(40));
        repo.guardar(vieja);
        repo.guardar(reciente);
        repo.guardar(pediatria);

        assertThat(repo.buscar(FiltroSolicitudes.todas())).extracting(SolicitudAtencion::id)
                .containsExactly(reciente.id(), pediatria.id(), vieja.id());
        assertThat(repo.buscar(FiltroSolicitudes.de(null, Especialidad.de("CARDIOLOGIA"))))
                .extracting(SolicitudAtencion::id).containsExactly(reciente.id(), vieja.id());
        assertThat(repo.buscar(FiltroSolicitudes.de(EstadoSolicitud.RECHAZADA, null)))
                .extracting(SolicitudAtencion::id).containsExactly(pediatria.id());
        assertThat(repo.buscar(FiltroSolicitudes.de(EstadoSolicitud.RECHAZADA, Especialidad.de("CARDIOLOGIA"))))
                .isEmpty();
    }

    @Test
    void medicos_disponibles_por_especialidad_en_orden_de_nombre() {
        MedicoRepositorio repo = medicos();
        Especialidad cardio = Especialidad.de("CARDIOLOGIA");
        repo.guardar(Medico.nuevo(UUID.randomUUID(), "Zoe Ortiz", cardio));
        repo.guardar(Medico.nuevo(UUID.randomUUID(), "Ana Rojas", cardio));
        repo.guardar(Medico.reconstituir(UUID.randomUUID(), "Beto Ocupado", cardio, false));
        repo.guardar(Medico.nuevo(UUID.randomUUID(), "Carla Vargas", Especialidad.de("PEDIATRIA")));

        assertThat(repo.buscarDisponiblesParaAsignar(cardio)).extracting(Medico::nombre)
                .containsExactly("Ana Rojas", "Zoe Ortiz");
        assertThat(repo.listar(Optional.of(cardio))).hasSize(3);
        assertThat(repo.listar(Optional.empty())).extracting(Medico::nombre)
                .containsExactly("Ana Rojas", "Beto Ocupado", "Carla Vargas", "Zoe Ortiz");
    }
}
