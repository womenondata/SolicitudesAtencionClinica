package com.clinica.solicitudes.dominio;

import org.junit.jupiter.api.Test;

import static com.clinica.solicitudes.dominio.EstadoSolicitud.ASIGNADA;
import static com.clinica.solicitudes.dominio.EstadoSolicitud.CERRADA;
import static com.clinica.solicitudes.dominio.EstadoSolicitud.CREADA;
import static com.clinica.solicitudes.dominio.EstadoSolicitud.EN_REVISION;
import static com.clinica.solicitudes.dominio.EstadoSolicitud.RECHAZADA;
import static org.assertj.core.api.Assertions.assertThat;

class EstadoSolicitudTest {

    @Test
    void transiciones_permitidas() {
        assertThat(CREADA.siguientes()).containsExactlyInAnyOrder(EN_REVISION, RECHAZADA);
        assertThat(EN_REVISION.siguientes()).containsExactlyInAnyOrder(ASIGNADA, RECHAZADA);
        assertThat(ASIGNADA.siguientes()).containsExactly(CERRADA);
        assertThat(RECHAZADA.siguientes()).isEmpty();
        assertThat(CERRADA.siguientes()).isEmpty();
    }

    @Test
    void puede_cambiar_a_solo_a_los_siguientes() {
        assertThat(CREADA.puedeCambiarA(EN_REVISION)).isTrue();
        assertThat(CREADA.puedeCambiarA(ASIGNADA)).isFalse();
        assertThat(ASIGNADA.puedeCambiarA(CERRADA)).isTrue();
        assertThat(RECHAZADA.puedeCambiarA(CERRADA)).isFalse();
    }

    @Test
    void finales() {
        assertThat(RECHAZADA.esFinal()).isTrue();
        assertThat(CERRADA.esFinal()).isTrue();
        assertThat(CREADA.esFinal()).isFalse();
        assertThat(EN_REVISION.esFinal()).isFalse();
        assertThat(ASIGNADA.esFinal()).isFalse();
    }
}
