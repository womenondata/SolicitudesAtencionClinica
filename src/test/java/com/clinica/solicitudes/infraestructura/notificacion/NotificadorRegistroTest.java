package com.clinica.solicitudes.infraestructura.notificacion;

import com.clinica.solicitudes.dominio.Especialidad;
import com.clinica.solicitudes.dominio.Paciente;
import com.clinica.solicitudes.dominio.Prioridad;
import com.clinica.solicitudes.dominio.SolicitudAtencion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class NotificadorRegistroTest {

    @Test
    void registra_el_cambio_sin_datos_personales_completos(CapturedOutput salida) {
        SolicitudAtencion s = SolicitudAtencion.crear(UUID.randomUUID(), new Paciente("Maria Perez", "12345678"),
                Especialidad.de("CARDIOLOGIA"), "Control anual de rutina con examenes", (e, d) -> Prioridad.BAJA,
                Instant.parse("2026-01-10T14:00:00Z"));

        new NotificadorRegistro().notificar(s, s.ultimoEvento());

        assertThat(salida.getOut()).contains(s.id().toString()).contains("****5678").contains("CREADA")
                .doesNotContain("12345678").doesNotContain("Maria Perez");
    }
}
