package com.clinica.solicitudes.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MedicoTest {

    private final Especialidad cardiologia = Especialidad.de("CARDIOLOGIA");

    @Test
    void nuevo_medico_queda_disponible() {
        UUID id = UUID.randomUUID();
        Medico m = Medico.nuevo(id, "  Ana Rojas ", cardiologia);
        assertThat(m.id()).isEqualTo(id);
        assertThat(m.nombre()).isEqualTo("Ana Rojas");
        assertThat(m.especialidad()).isEqualTo(cardiologia);
        assertThat(m.disponible()).isTrue();
    }

    @Test
    void puede_atender_solo_si_esta_disponible_y_es_de_la_especialidad() {
        Medico m = Medico.nuevo(UUID.randomUUID(), "Ana", cardiologia);
        assertThat(m.puedeAtender(cardiologia)).isTrue();
        assertThat(m.puedeAtender(Especialidad.de("PEDIATRIA"))).isFalse();
        m.ocupar();
        assertThat(m.disponible()).isFalse();
        assertThat(m.puedeAtender(cardiologia)).isFalse();
        m.liberar();
        assertThat(m.disponible()).isTrue();
    }

    @Test
    void no_se_puede_ocupar_dos_veces() {
        Medico m = Medico.reconstituir(UUID.randomUUID(), "Ana", cardiologia, false);
        assertThatThrownBy(m::ocupar).isInstanceOf(ReglaNegocioException.class)
                .hasMessage("El medico Ana no esta disponible");
    }

    @Test
    void nombre_y_especialidad_obligatorios() {
        assertThatThrownBy(() -> Medico.nuevo(UUID.randomUUID(), " ", cardiologia))
                .isInstanceOf(ReglaNegocioException.class).hasMessage("El nombre del medico es obligatorio");
        assertThatThrownBy(() -> Medico.nuevo(UUID.randomUUID(), null, cardiologia))
                .isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> Medico.nuevo(UUID.randomUUID(), "Ana", null))
                .isInstanceOf(ReglaNegocioException.class).hasMessage("La especialidad del medico es obligatoria");
        assertThatThrownBy(() -> Medico.nuevo(null, "Ana", cardiologia)).isInstanceOf(NullPointerException.class);
    }
}
