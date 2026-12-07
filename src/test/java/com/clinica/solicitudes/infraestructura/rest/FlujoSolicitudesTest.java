package com.clinica.solicitudes.infraestructura.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import com.clinica.solicitudes.infraestructura.persistencia.MedicoJpaRepository;
import com.clinica.solicitudes.infraestructura.persistencia.SolicitudJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba de punta a punta del adaptador REST con la base H2 real y todos los adaptadores conectados. */
@SpringBootTest
@AutoConfigureMockMvc
class FlujoSolicitudesTest {

    private static final String SOLICITUD = """
            {"nombrePaciente":"Maria Perez","documentoPaciente":"12345678","especialidad":"Cardiología",
             "descripcion":"Paciente con dolor toracico al subir escaleras"}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private SolicitudJpaRepository solicitudes;

    @Autowired
    private MedicoJpaRepository medicos;

    @BeforeEach
    void limpiar() {
        solicitudes.deleteAll();
        medicos.deleteAll();
    }

    @Test
    void ciclo_de_vida_completo_con_trazabilidad() throws Exception {
        String medicoId = idDe(postJson("/api/medicos", "{\"nombre\":\"Ana Rojas\",\"especialidad\":\"CARDIOLOGIA\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.disponible").value(true)));

        String id = idDe(postJson("/api/solicitudes", SOLICITUD)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("http://localhost/api/solicitudes/")))
                .andExpect(jsonPath("$.estado").value("CREADA"))
                .andExpect(jsonPath("$.prioridad").value("ALTA"))
                .andExpect(jsonPath("$.especialidad").value("CARDIOLOGIA"))
                .andExpect(jsonPath("$.medicoAsignadoId").value(nullValue())));

        postJson("/api/solicitudes/" + id + "/revision", "{\"observacion\":\"Datos completos\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("EN_REVISION"));

        mvc.perform(post("/api/solicitudes/" + id + "/asignacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADA"))
                .andExpect(jsonPath("$.medicoAsignadoId").value(medicoId));

        mvc.perform(get("/api/medicos").param("especialidad", "cardiologia"))
                .andExpect(jsonPath("$[0].disponible").value(false));

        mvc.perform(post("/api/solicitudes/" + id + "/cierre"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CERRADA"));

        mvc.perform(get("/api/medicos"))
                .andExpect(jsonPath("$[0].disponible").value(true));

        mvc.perform(get("/api/solicitudes/" + id + "/historial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].estadoAnterior").value(nullValue()))
                .andExpect(jsonPath("$[0].estadoNuevo").value("CREADA"))
                .andExpect(jsonPath("$[1].observacion").value("Datos completos"))
                .andExpect(jsonPath("$[2].estadoNuevo").value("ASIGNADA"))
                .andExpect(jsonPath("$[3].estadoAnterior").value("ASIGNADA"))
                .andExpect(jsonPath("$[3].estadoNuevo").value("CERRADA"))
                .andExpect(jsonPath("$[3].solicitudId").value(id));

        mvc.perform(get("/api/solicitudes/" + id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CERRADA"));
    }

    @Test
    void listado_y_filtros_por_estado_y_especialidad() throws Exception {
        String cardio = idDe(postJson("/api/solicitudes", SOLICITUD));
        postJson("/api/solicitudes", SOLICITUD.replace("Cardiología", "Pediatria"));
        postJson("/api/solicitudes/" + cardio + "/rechazo", "{\"observacion\":\"Duplicada\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("RECHAZADA"));

        mvc.perform(get("/api/solicitudes")).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/solicitudes").param("estado", "RECHAZADA"))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].id").value(cardio));
        mvc.perform(get("/api/solicitudes").param("especialidad", "pediatría"))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].especialidad").value("PEDIATRIA"));
        mvc.perform(get("/api/solicitudes").param("estado", "CREADA").param("especialidad", "CARDIOLOGIA"))
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/solicitudes").param("estado", "INEXISTENTE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void errores_se_traducen_a_codigos_http() throws Exception {
        postJson("/api/solicitudes", "{\"documentoPaciente\":\"12345678\",\"especialidad\":\"X\",\"descripcion\":\"y\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("nombrePaciente"));
        postJson("/api/solicitudes", "{no es json").andExpect(status().isBadRequest());
        postJson("/api/solicitudes", SOLICITUD.replace("Paciente con dolor toracico al subir escaleras", "corto"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("La descripcion del motivo debe tener al menos 20 caracteres"));

        mvc.perform(get("/api/solicitudes/" + UUID.randomUUID())).andExpect(status().isNotFound());
        mvc.perform(get("/api/solicitudes/no-es-uuid")).andExpect(status().isBadRequest());

        String id = idDe(postJson("/api/solicitudes", SOLICITUD));
        mvc.perform(post("/api/solicitudes/" + id + "/asignacion"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(startsWith("Solo se puede asignar una solicitud EN_REVISION")));
        mvc.perform(post("/api/solicitudes/" + id + "/cierre")).andExpect(status().isConflict());
        postJson("/api/solicitudes/" + id + "/rechazo", "{}").andExpect(status().isUnprocessableEntity());

        mvc.perform(post("/api/solicitudes/" + id + "/revision")).andExpect(status().isOk());
        mvc.perform(post("/api/solicitudes/" + id + "/asignacion"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No hay medicos disponibles en la especialidad CARDIOLOGIA"));
    }

    @Test
    void la_respuesta_de_error_no_devuelve_datos_del_paciente() throws Exception {
        postJson("/api/solicitudes", SOLICITUD.replace("12345678", "12 345"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("12 345"))));
    }

    private ResultActions postJson(String url, String cuerpo) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private String idDe(ResultActions resultado) throws Exception {
        JsonNode nodo = json.readTree(resultado.andReturn().getResponse().getContentAsString());
        return nodo.get("id").asText();
    }
}
