package com.clinica.solicitudes.dominio;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PoliticaPrioridadPorSintomasTest {

    private final PoliticaPrioridad politica = new PoliticaPrioridadPorSintomas(
            Set.of("Dolor Torácico", "sangrado", " "), Set.of("fiebre", "dolor"));
    private final Especialidad especialidad = Especialidad.de("MEDICINA_GENERAL");

    @Test
    void termino_de_prioridad_alta_sin_importar_tildes_ni_mayusculas() {
        assertThat(politica.clasificar(especialidad, "Paciente con DOLOR TORACICO desde ayer"))
                .isEqualTo(Prioridad.ALTA);
        assertThat(politica.clasificar(especialidad, "sangrado nasal persistente y fiebre"))
                .isEqualTo(Prioridad.ALTA);
    }

    @Test
    void termino_de_prioridad_media() {
        assertThat(politica.clasificar(especialidad, "Fiebre de 38 grados por dos dias"))
                .isEqualTo(Prioridad.MEDIA);
        assertThat(politica.clasificar(especialidad, "Dolor de espalda al levantarse"))
                .isEqualTo(Prioridad.MEDIA);
    }

    @Test
    void sin_terminos_es_baja() {
        assertThat(politica.clasificar(especialidad, "Control anual de rutina y examenes"))
                .isEqualTo(Prioridad.BAJA);
        assertThat(politica.clasificar(especialidad, null)).isEqualTo(Prioridad.BAJA);
    }

    @Test
    void sin_terminos_configurados_todo_es_baja() {
        PoliticaPrioridad vacia = new PoliticaPrioridadPorSintomas(Set.of(), Set.of());
        assertThat(vacia.clasificar(especialidad, "sangrado y fiebre")).isEqualTo(Prioridad.BAJA);
    }
}
