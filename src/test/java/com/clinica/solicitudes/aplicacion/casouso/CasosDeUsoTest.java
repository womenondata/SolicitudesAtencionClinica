package com.clinica.solicitudes.aplicacion.casouso;

import com.clinica.solicitudes.aplicacion.puerto.entrada.FiltroSolicitudes;
import com.clinica.solicitudes.aplicacion.puerto.entrada.NuevoMedico;
import com.clinica.solicitudes.aplicacion.puerto.entrada.RecursoNoEncontradoException;
import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.EstadoSolicitud;
import com.clinica.solicitudes.dominio.EventoSolicitud;
import com.clinica.solicitudes.dominio.Medico;
import com.clinica.solicitudes.dominio.Prioridad;
import com.clinica.solicitudes.dominio.ReglaNegocioException;
import com.clinica.solicitudes.dominio.SinMedicoDisponibleException;
import com.clinica.solicitudes.dominio.SolicitudAtencion;
import com.clinica.solicitudes.dominio.TransicionInvalidaException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static com.clinica.solicitudes.aplicacion.casouso.Escenario.AHORA;
import static com.clinica.solicitudes.aplicacion.casouso.Escenario.datos;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CasosDeUsoTest {

    private final Escenario e = new Escenario();

    @Nested
    class Registrar {

        @Test
        void registra_guarda_clasifica_y_notifica() {
            SolicitudAtencion s = e.registrar.registrar(datos("Pediatría", "Sangrado nasal frecuente en la noche"));

            assertThat(s.estado()).isEqualTo(EstadoSolicitud.CREADA);
            assertThat(s.prioridad()).isEqualTo(Prioridad.ALTA);
            assertThat(s.especialidad()).isEqualTo(Especialidad.de("PEDIATRIA"));
            assertThat(s.fechaCreacion()).isEqualTo(AHORA);
            assertThat(e.solicitudes.buscarPorId(s.id())).isPresent();
            assertThat(e.transacciones.ejecutadas).isEqualTo(1);
            assertThat(e.notificador.eventos).extracting(EventoSolicitud::estadoNuevo)
                    .containsExactly(EstadoSolicitud.CREADA);
        }

        @Test
        void datos_invalidos_no_se_guardan_ni_notifican() {
            assertThatThrownBy(() -> e.registrar.registrar(datos("CARDIOLOGIA", "corto")))
                    .isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> e.registrar.registrar(datos(" ", "Descripcion suficientemente larga")))
                    .isInstanceOf(ReglaNegocioException.class).hasMessage("La especialidad es obligatoria");
            assertThatThrownBy(() -> e.registrar.registrar(null))
                    .isInstanceOf(ReglaNegocioException.class);
            assertThat(e.solicitudes.guardados).isZero();
            assertThat(e.notificador.eventos).isEmpty();
        }

        @Test
        void una_falla_del_notificador_no_afecta_el_registro() {
            e.notificador.fallar = true;
            SolicitudAtencion s = e.registrada("CARDIOLOGIA");
            assertThat(e.solicitudes.buscarPorId(s.id())).isPresent();
        }
    }

    @Nested
    class Revisar {

        @Test
        void inicia_revision_con_bloqueo_y_deja_trazabilidad() {
            SolicitudAtencion creada = e.registrada("CARDIOLOGIA");
            SolicitudAtencion revisada = e.revisar.iniciarRevision(creada.id(), "Datos verificados");

            assertThat(revisada.estado()).isEqualTo(EstadoSolicitud.EN_REVISION);
            assertThat(e.solicitudes.bloqueadas).containsExactly(creada.id());
            SolicitudAtencion guardada = e.solicitudes.buscarPorId(creada.id()).orElseThrow();
            assertThat(guardada.estado()).isEqualTo(EstadoSolicitud.EN_REVISION);
            assertThat(guardada.ultimoEvento().observacion()).isEqualTo("Datos verificados");
            assertThat(guardada.ultimoEvento().fecha()).isEqualTo(AHORA);
            assertThat(e.notificador.eventos).extracting(EventoSolicitud::estadoNuevo)
                    .containsExactly(EstadoSolicitud.CREADA, EstadoSolicitud.EN_REVISION);
        }

        @Test
        void rechaza_con_motivo() {
            SolicitudAtencion creada = e.registrada("CARDIOLOGIA");
            SolicitudAtencion rechazada = e.revisar.rechazar(creada.id(), "Solicitud duplicada");
            assertThat(rechazada.estado()).isEqualTo(EstadoSolicitud.RECHAZADA);
            assertThat(e.solicitudes.buscarPorId(creada.id()).orElseThrow().estado())
                    .isEqualTo(EstadoSolicitud.RECHAZADA);
        }

        @Test
        void solicitud_inexistente() {
            UUID id = UUID.randomUUID();
            assertThatThrownBy(() -> e.revisar.iniciarRevision(id, null))
                    .isInstanceOf(RecursoNoEncontradoException.class).hasMessage("No se encontro solicitud con id " + id);
            assertThatThrownBy(() -> e.revisar.rechazar(id, "x")).isInstanceOf(RecursoNoEncontradoException.class);
        }

        @Test
        void transicion_invalida_no_guarda_ni_notifica() {
            SolicitudAtencion revisada = e.enRevision("CARDIOLOGIA");
            int guardadosAntes = e.solicitudes.guardados;
            int avisosAntes = e.notificador.eventos.size();
            assertThatThrownBy(() -> e.revisar.iniciarRevision(revisada.id(), null))
                    .isInstanceOf(TransicionInvalidaException.class);
            assertThat(e.solicitudes.guardados).isEqualTo(guardadosAntes);
            assertThat(e.notificador.eventos).hasSize(avisosAntes);
        }
    }

    @Nested
    class Asignar {

        @Test
        void asigna_el_primer_medico_disponible_por_nombre_y_lo_ocupa() {
            e.medico("Zoe Ortiz", "CARDIOLOGIA", true);
            Medico ana = e.medico("Ana Rojas", "CARDIOLOGIA", true);
            e.medico("Beto Ocupado", "CARDIOLOGIA", false);
            e.medico("Carla Vargas", "PEDIATRIA", true);
            SolicitudAtencion s = e.enRevision("CARDIOLOGIA");

            SolicitudAtencion asignada = e.asignar.asignar(s.id());

            assertThat(asignada.estado()).isEqualTo(EstadoSolicitud.ASIGNADA);
            assertThat(asignada.medicoAsignadoId()).contains(ana.id());
            assertThat(e.solicitudes.buscarPorId(s.id()).orElseThrow().medicoAsignadoId()).contains(ana.id());
            assertThat(e.medicos.buscarPorId(ana.id()).orElseThrow().disponible()).isFalse();
            assertThat(e.solicitudes.bloqueadas).contains(s.id());
            assertThat(e.notificador.eventos.getLast().estadoNuevo()).isEqualTo(EstadoSolicitud.ASIGNADA);
        }

        @Test
        void sin_medico_disponible_en_la_especialidad() {
            e.medico("Beto Ocupado", "CARDIOLOGIA", false);
            e.medico("Carla Vargas", "PEDIATRIA", true);
            SolicitudAtencion s = e.enRevision("CARDIOLOGIA");
            int guardados = e.solicitudes.guardados;

            assertThatThrownBy(() -> e.asignar.asignar(s.id()))
                    .isInstanceOf(SinMedicoDisponibleException.class)
                    .hasMessage("No hay medicos disponibles en la especialidad CARDIOLOGIA");
            assertThat(e.solicitudes.buscarPorId(s.id()).orElseThrow().estado()).isEqualTo(EstadoSolicitud.EN_REVISION);
            assertThat(e.solicitudes.guardados).isEqualTo(guardados);
        }

        @Test
        void el_estado_se_valida_antes_de_buscar_medico() {
            SolicitudAtencion s = e.registrada("CARDIOLOGIA");
            e.revisar.rechazar(s.id(), "Duplicada");
            assertThatThrownBy(() -> e.asignar.asignar(s.id()))
                    .isInstanceOf(TransicionInvalidaException.class)
                    .hasMessage("No se puede asignar una solicitud RECHAZADA");
        }

        @Test
        void solicitud_inexistente() {
            assertThatThrownBy(() -> e.asignar.asignar(UUID.randomUUID()))
                    .isInstanceOf(RecursoNoEncontradoException.class);
        }
    }

    @Nested
    class Cerrar {

        @Test
        void cierra_y_libera_al_medico() {
            Medico ana = e.medico("Ana Rojas", "CARDIOLOGIA", true);
            SolicitudAtencion s = e.enRevision("CARDIOLOGIA");
            e.asignar.asignar(s.id());

            SolicitudAtencion cerrada = e.cerrar.cerrar(s.id(), "Consulta realizada");

            assertThat(cerrada.estado()).isEqualTo(EstadoSolicitud.CERRADA);
            assertThat(e.solicitudes.buscarPorId(s.id()).orElseThrow().estado()).isEqualTo(EstadoSolicitud.CERRADA);
            assertThat(e.medicos.buscarPorId(ana.id()).orElseThrow().disponible()).isTrue();
            assertThat(cerrada.historial()).extracting(EventoSolicitud::estadoNuevo).containsExactly(
                    EstadoSolicitud.CREADA, EstadoSolicitud.EN_REVISION, EstadoSolicitud.ASIGNADA,
                    EstadoSolicitud.CERRADA);
        }

        @Test
        void no_cierra_una_no_asignada_ni_toca_medicos() {
            SolicitudAtencion s = e.enRevision("CARDIOLOGIA");
            int guardadosMedicos = e.medicos.guardados;
            assertThatThrownBy(() -> e.cerrar.cerrar(s.id(), null)).isInstanceOf(TransicionInvalidaException.class);
            assertThat(e.medicos.guardados).isEqualTo(guardadosMedicos);
        }

        @Test
        void solicitud_inexistente() {
            assertThatThrownBy(() -> e.cerrar.cerrar(UUID.randomUUID(), null))
                    .isInstanceOf(RecursoNoEncontradoException.class);
        }
    }

    @Nested
    class Consultar {

        @Test
        void por_id_lista_filtros_e_historial() {
            SolicitudAtencion cardio = e.registrada("CARDIOLOGIA");
            SolicitudAtencion pedia = e.enRevision("PEDIATRIA");

            assertThat(e.consultar.porId(cardio.id()).id()).isEqualTo(cardio.id());
            assertThat(e.consultar.listar(FiltroSolicitudes.todas())).hasSize(2);
            assertThat(e.consultar.listar(null)).hasSize(2);
            assertThat(e.consultar.listar(FiltroSolicitudes.de(EstadoSolicitud.EN_REVISION, null)))
                    .extracting(SolicitudAtencion::id).containsExactly(pedia.id());
            assertThat(e.consultar.listar(FiltroSolicitudes.de(null, Especialidad.de("cardiologia"))))
                    .extracting(SolicitudAtencion::id).containsExactly(cardio.id());
            assertThat(e.consultar.listar(FiltroSolicitudes.de(EstadoSolicitud.CREADA, Especialidad.de("PEDIATRIA"))))
                    .isEmpty();
            assertThat(e.consultar.historial(pedia.id())).extracting(EventoSolicitud::estadoNuevo)
                    .containsExactly(EstadoSolicitud.CREADA, EstadoSolicitud.EN_REVISION);
        }

        @Test
        void inexistente() {
            assertThatThrownBy(() -> e.consultar.porId(UUID.randomUUID()))
                    .isInstanceOf(RecursoNoEncontradoException.class);
            assertThatThrownBy(() -> e.consultar.historial(UUID.randomUUID()))
                    .isInstanceOf(RecursoNoEncontradoException.class);
        }
    }

    @Nested
    class Medicos {

        @Test
        void registra_disponible_y_lista_por_especialidad() {
            Medico m = e.gestionarMedicos.registrar(new NuevoMedico("Ana Rojas", "cardiología"));
            e.gestionarMedicos.registrar(new NuevoMedico("Carla Vargas", "PEDIATRIA"));

            assertThat(m.disponible()).isTrue();
            assertThat(m.especialidad().codigo()).isEqualTo("CARDIOLOGIA");
            assertThat(e.transacciones.ejecutadas).isEqualTo(2);
            assertThat(e.gestionarMedicos.listar(Optional.empty())).hasSize(2);
            assertThat(e.gestionarMedicos.listar(null)).hasSize(2);
            assertThat(e.gestionarMedicos.listar(Optional.of(Especialidad.de("PEDIATRIA"))))
                    .extracting(Medico::nombre).containsExactly("Carla Vargas");
        }

        @Test
        void datos_obligatorios() {
            assertThatThrownBy(() -> e.gestionarMedicos.registrar(null)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> e.gestionarMedicos.registrar(new NuevoMedico(" ", "PEDIATRIA")))
                    .isInstanceOf(ReglaNegocioException.class);
            assertThat(e.medicos.guardados).isZero();
        }
    }
}
