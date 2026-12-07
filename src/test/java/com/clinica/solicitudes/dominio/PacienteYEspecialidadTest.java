package com.clinica.solicitudes.dominio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PacienteYEspecialidadTest {

    @Test
    void paciente_valido_se_normaliza_y_enmascara() {
        Paciente p = new Paciente("  Maria Perez ", " 12345678 ");
        assertThat(p.nombre()).isEqualTo("Maria Perez");
        assertThat(p.documento()).isEqualTo("12345678");
        assertThat(p.documentoEnmascarado()).isEqualTo("****5678");
        assertThat(p.toString()).isEqualTo("Paciente[****5678]").doesNotContain("1234");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void paciente_sin_nombre(String nombre) {
        assertThatThrownBy(() -> new Paciente(nombre, "12345678"))
                .isInstanceOf(ReglaNegocioException.class).hasMessage("El nombre del paciente es obligatorio");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void paciente_sin_documento(String documento) {
        assertThatThrownBy(() -> new Paciente("Maria", documento))
                .isInstanceOf(ReglaNegocioException.class).hasMessage("El documento del paciente es obligatorio");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234", "123456789012345678901", "12 345 678", "12345678;"})
    void documento_con_formato_invalido(String documento) {
        assertThatThrownBy(() -> new Paciente("Maria", documento))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("entre 5 y 20");
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "12345678901234567890", "CI-4567890-LP"})
    void documento_con_formato_valido(String documento) {
        assertThat(new Paciente("Maria", documento).documento()).isEqualTo(documento);
    }

    @Test
    void especialidad_se_normaliza() {
        assertThat(Especialidad.de("  Pediatría ").codigo()).isEqualTo("PEDIATRIA");
        assertThat(Especialidad.de("medicina   general").codigo()).isEqualTo("MEDICINA_GENERAL");
        assertThat(Especialidad.de("cardiologia")).isEqualTo(Especialidad.de("CARDIOLOGÍA"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void especialidad_obligatoria(String codigo) {
        assertThatThrownBy(() -> new Especialidad(codigo))
                .isInstanceOf(ReglaNegocioException.class).hasMessage("La especialidad es obligatoria");
    }
}
