package com.clinica.solicitudes.dominio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static com.clinica.solicitudes.dominio.Fixtures.AHORA;
import static com.clinica.solicitudes.dominio.Fixtures.MOTIVO;
import static com.clinica.solicitudes.dominio.Fixtures.SIEMPRE_MEDIA;
import static com.clinica.solicitudes.dominio.Fixtures.cardiologia;
import static com.clinica.solicitudes.dominio.Fixtures.paciente;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SolicitudAtencionTest {

    @Nested
    @DisplayName("Registro")
    class Registro {

        @Test
        void crea_en_estado_creada_con_prioridad_clasificada_y_evento_inicial() {
            UUID id = UUID.randomUUID();
            SolicitudAtencion s = SolicitudAtencion.crear(id, paciente(), cardiologia(), "  " + MOTIVO + "  ",
                    (e, d) -> Prioridad.ALTA, AHORA);

            assertThat(s.id()).isEqualTo(id);
            assertThat(s.estado()).isEqualTo(EstadoSolicitud.CREADA);
            assertThat(s.prioridad()).isEqualTo(Prioridad.ALTA);
            assertThat(s.descripcion()).isEqualTo(MOTIVO);
            assertThat(s.fechaCreacion()).isEqualTo(AHORA);
            assertThat(s.paciente()).isEqualTo(paciente());
            assertThat(s.especialidad()).isEqualTo(cardiologia());
            assertThat(s.medicoAsignadoId()).isEmpty();
            assertThat(s.historial()).singleElement().satisfies(evento -> {
                assertThat(evento.solicitudId()).isEqualTo(id);
                assertThat(evento.estadoAnterior()).isNull();
                assertThat(evento.estadoNuevo()).isEqualTo(EstadoSolicitud.CREADA);
                assertThat(evento.fecha()).isEqualTo(AHORA);
                assertThat(evento.observacion()).isEqualTo("Solicitud registrada con prioridad ALTA");
            });
        }

        @Test
        void la_politica_recibe_la_especialidad_y_el_motivo_sin_espacios() {
            SolicitudAtencion.crear(UUID.randomUUID(), paciente(), cardiologia(), " " + MOTIVO, (e, d) -> {
                assertThat(e).isEqualTo(cardiologia());
                assertThat(d).isEqualTo(MOTIVO);
                return Prioridad.BAJA;
            }, AHORA);
        }

        @Test
        void no_se_puede_crear_sin_paciente() {
            assertThatThrownBy(() -> SolicitudAtencion.crear(UUID.randomUUID(), null, cardiologia(), MOTIVO,
                    SIEMPRE_MEDIA, AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("No se puede crear una solicitud sin paciente");
        }

        @Test
        void no_se_puede_crear_sin_especialidad() {
            assertThatThrownBy(() -> SolicitudAtencion.crear(UUID.randomUUID(), paciente(), null, MOTIVO,
                    SIEMPRE_MEDIA, AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("No se puede crear una solicitud sin especialidad");
        }

        @Test
        void la_descripcion_debe_tener_la_longitud_minima() {
            String diecinueve = "a".repeat(SolicitudAtencion.LONGITUD_MINIMA_DESCRIPCION - 1);
            assertThatThrownBy(() -> SolicitudAtencion.crear(UUID.randomUUID(), paciente(), cardiologia(),
                    diecinueve, SIEMPRE_MEDIA, AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("al menos 20");
            assertThatThrownBy(() -> SolicitudAtencion.crear(UUID.randomUUID(), paciente(), cardiologia(),
                    null, SIEMPRE_MEDIA, AHORA))
                    .isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> SolicitudAtencion.crear(UUID.randomUUID(), paciente(), cardiologia(),
                    "   " + diecinueve + "   ", SIEMPRE_MEDIA, AHORA))
                    .isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void acepta_exactamente_la_longitud_minima_y_la_maxima() {
            String veinte = "a".repeat(SolicitudAtencion.LONGITUD_MINIMA_DESCRIPCION);
            String mil = "a".repeat(SolicitudAtencion.LONGITUD_MAXIMA_DESCRIPCION);
            assertThat(SolicitudAtencion.crear(UUID.randomUUID(), paciente(), cardiologia(), veinte,
                    SIEMPRE_MEDIA, AHORA).descripcion()).hasSize(20);
            assertThat(SolicitudAtencion.crear(UUID.randomUUID(), paciente(), cardiologia(), mil,
                    SIEMPRE_MEDIA, AHORA).descripcion()).hasSize(1000);
        }

        @Test
        void la_descripcion_no_puede_superar_la_longitud_maxima() {
            String largo = "a".repeat(SolicitudAtencion.LONGITUD_MAXIMA_DESCRIPCION + 1);
            assertThatThrownBy(() -> SolicitudAtencion.crear(UUID.randomUUID(), paciente(), cardiologia(),
                    largo, SIEMPRE_MEDIA, AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("1000");
        }
    }

    @Nested
    @DisplayName("Revision y rechazo")
    class RevisionYRechazo {

        @Test
        void inicia_revision_y_registra_el_cambio() {
            SolicitudAtencion s = Fixtures.creada();
            s.iniciarRevision("  Datos completos ", AHORA.plusSeconds(5));

            assertThat(s.estado()).isEqualTo(EstadoSolicitud.EN_REVISION);
            EventoSolicitud evento = s.ultimoEvento();
            assertThat(evento.estadoAnterior()).isEqualTo(EstadoSolicitud.CREADA);
            assertThat(evento.estadoNuevo()).isEqualTo(EstadoSolicitud.EN_REVISION);
            assertThat(evento.fecha()).isEqualTo(AHORA.plusSeconds(5));
            assertThat(evento.observacion()).isEqualTo("Datos completos");
            assertThat(s.historial()).hasSize(2);
        }

        @Test
        void sin_observacion_usa_el_texto_por_defecto() {
            SolicitudAtencion s = Fixtures.creada();
            s.iniciarRevision("  ", AHORA);
            assertThat(s.ultimoEvento().observacion()).isEqualTo("Solicitud en revision");
        }

        @Test
        void no_se_puede_revisar_dos_veces() {
            SolicitudAtencion s = Fixtures.enRevision();
            assertThatThrownBy(() -> s.iniciarRevision(null, AHORA))
                    .isInstanceOf(TransicionInvalidaException.class)
                    .hasMessage("Transicion no permitida: EN_REVISION -> EN_REVISION");
        }

        @Test
        void rechaza_desde_creada_o_en_revision_con_motivo() {
            SolicitudAtencion creada = Fixtures.creada();
            creada.rechazar(" Paciente duplicado ", AHORA);
            assertThat(creada.estado()).isEqualTo(EstadoSolicitud.RECHAZADA);
            assertThat(creada.ultimoEvento().observacion()).isEqualTo("Paciente duplicado");

            SolicitudAtencion enRevision = Fixtures.enRevision();
            enRevision.rechazar("Especialidad no ofrecida", AHORA);
            assertThat(enRevision.estado()).isEqualTo(EstadoSolicitud.RECHAZADA);
            assertThat(enRevision.ultimoEvento().estadoAnterior()).isEqualTo(EstadoSolicitud.EN_REVISION);
        }

        @Test
        void el_rechazo_exige_motivo() {
            SolicitudAtencion s = Fixtures.creada();
            assertThatThrownBy(() -> s.rechazar(" ", AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("El motivo del rechazo es obligatorio");
            assertThatThrownBy(() -> s.rechazar(null, AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThat(s.estado()).isEqualTo(EstadoSolicitud.CREADA);
            assertThat(s.historial()).hasSize(1);
        }

        @Test
        void no_se_puede_rechazar_una_asignada() {
            SolicitudAtencion s = Fixtures.asignada();
            assertThatThrownBy(() -> s.rechazar("motivo", AHORA)).isInstanceOf(TransicionInvalidaException.class);
        }
    }

    @Nested
    @DisplayName("Asignacion")
    class Asignacion {

        @Test
        void asigna_medico_disponible_de_la_especialidad_y_lo_ocupa() {
            SolicitudAtencion s = Fixtures.enRevision();
            Medico medico = Fixtures.medicoCardiologia();

            s.asignar(medico, AHORA.plusSeconds(300));

            assertThat(s.estado()).isEqualTo(EstadoSolicitud.ASIGNADA);
            assertThat(s.medicoAsignadoId()).contains(medico.id());
            assertThat(medico.disponible()).isFalse();
            assertThat(s.ultimoEvento().estadoAnterior()).isEqualTo(EstadoSolicitud.EN_REVISION);
            assertThat(s.ultimoEvento().observacion()).contains("Ana Rojas").contains(medico.id().toString());
        }

        @Test
        void no_se_puede_asignar_una_rechazada() {
            SolicitudAtencion s = Fixtures.creada();
            s.rechazar("Duplicada", AHORA);
            assertThatThrownBy(() -> s.asignar(Fixtures.medicoCardiologia(), AHORA))
                    .isInstanceOf(TransicionInvalidaException.class)
                    .hasMessage("No se puede asignar una solicitud RECHAZADA");
        }

        @Test
        void no_se_puede_asignar_una_cerrada() {
            SolicitudAtencion s = Fixtures.asignada();
            s.cerrar(null, AHORA);
            assertThatThrownBy(s::verificarAsignable)
                    .isInstanceOf(TransicionInvalidaException.class)
                    .hasMessage("No se puede asignar una solicitud CERRADA");
        }

        @Test
        void no_se_puede_asignar_sin_revision_previa() {
            SolicitudAtencion s = Fixtures.creada();
            Medico medico = Fixtures.medicoCardiologia();
            assertThatThrownBy(() -> s.asignar(medico, AHORA))
                    .isInstanceOf(TransicionInvalidaException.class)
                    .hasMessage("Solo se puede asignar una solicitud EN_REVISION; estado actual: CREADA");
            assertThat(medico.disponible()).isTrue();
        }

        @Test
        void no_se_puede_reasignar_una_asignada() {
            SolicitudAtencion s = Fixtures.asignada();
            assertThatThrownBy(s::verificarAsignable).isInstanceOf(TransicionInvalidaException.class)
                    .hasMessageContaining("ASIGNADA");
        }

        @Test
        void el_medico_debe_ser_de_la_especialidad_requerida() {
            SolicitudAtencion s = Fixtures.enRevision();
            Medico pediatra = Medico.nuevo(UUID.randomUUID(), "Carla Vargas", Especialidad.de("PEDIATRIA"));
            assertThatThrownBy(() -> s.asignar(pediatra, AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("El medico no pertenece a la especialidad CARDIOLOGIA");
            assertThat(s.estado()).isEqualTo(EstadoSolicitud.EN_REVISION);
            assertThat(pediatra.disponible()).isTrue();
        }

        @Test
        void el_medico_debe_estar_disponible() {
            SolicitudAtencion s = Fixtures.enRevision();
            Medico ocupado = Medico.reconstituir(UUID.randomUUID(), "Luis Mendoza", cardiologia(), false);
            assertThatThrownBy(() -> s.asignar(ocupado, AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessage("El medico Luis Mendoza no esta disponible");
            assertThat(s.estado()).isEqualTo(EstadoSolicitud.EN_REVISION);
            assertThat(s.medicoAsignadoId()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Cierre")
    class Cierre {

        @Test
        void cierra_una_asignada() {
            SolicitudAtencion s = Fixtures.asignada();
            s.cerrar(" Atendido ", AHORA.plusSeconds(900));
            assertThat(s.estado()).isEqualTo(EstadoSolicitud.CERRADA);
            assertThat(s.ultimoEvento().estadoAnterior()).isEqualTo(EstadoSolicitud.ASIGNADA);
            assertThat(s.ultimoEvento().observacion()).isEqualTo("Atendido");
            assertThat(s.historial()).extracting(EventoSolicitud::estadoNuevo).containsExactly(
                    EstadoSolicitud.CREADA, EstadoSolicitud.EN_REVISION, EstadoSolicitud.ASIGNADA,
                    EstadoSolicitud.CERRADA);
        }

        @Test
        void sin_observacion_usa_texto_por_defecto() {
            SolicitudAtencion s = Fixtures.asignada();
            s.cerrar(null, AHORA);
            assertThat(s.ultimoEvento().observacion()).isEqualTo("Atencion finalizada");
        }

        @Test
        void no_se_puede_cerrar_una_que_no_fue_asignada() {
            for (SolicitudAtencion s : List.of(Fixtures.creada(), Fixtures.enRevision())) {
                EstadoSolicitud antes = s.estado();
                assertThatThrownBy(() -> s.cerrar("x", AHORA))
                        .isInstanceOf(TransicionInvalidaException.class)
                        .hasMessage("No se puede cerrar una solicitud que no haya sido asignada; estado actual: " + antes);
            }
        }
    }

    @Test
    void reconstituir_conserva_estado_e_historial_sin_generar_eventos() {
        SolicitudAtencion original = Fixtures.asignada();
        SolicitudAtencion copia = SolicitudAtencion.reconstituir(original.id(), original.paciente(),
                original.especialidad(), original.descripcion(), original.prioridad(), original.fechaCreacion(),
                original.estado(), original.medicoAsignadoId().orElseThrow(), original.historial());

        assertThat(copia.estado()).isEqualTo(EstadoSolicitud.ASIGNADA);
        assertThat(copia.historial()).isEqualTo(original.historial());
        assertThat(copia.medicoAsignadoId()).isEqualTo(original.medicoAsignadoId());
        copia.cerrar(null, AHORA);
        assertThat(copia.historial()).hasSize(original.historial().size() + 1);
    }

    @Test
    void el_historial_no_se_puede_modificar_desde_afuera() {
        SolicitudAtencion s = Fixtures.creada();
        assertThatThrownBy(() -> s.historial().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
}
