package com.grupo10.tareas;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** La pantalla de punta a punta: formulario, listado, botón y filtro (TAR-RF-01 a 06). */
@SpringBootTest
class TareaWebTest {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private JdbcTemplate jdbc;

    private MockMvc web;

    @BeforeEach
    void preparar() {
        jdbc.update("DELETE FROM tarea");
        jdbc.execute("ALTER TABLE tarea ALTER COLUMN id RESTART WITH 1");
        web = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @Test
    void flujoDeLaDefensa() throws Exception {
        web.perform(post("/tareas").param("nombreTarea", "Informe").param("responsable", "Ana"))
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute("ok", "Tarea guardada como PENDIENTE."));
        web.perform(post("/tareas").param("nombreTarea", "Diapositivas").param("responsable", "Luis"));

        web.perform(get("/"))
                .andExpect(content().string(containsString("Informe")))
                .andExpect(content().string(containsString("PENDIENTE")))
                .andExpect(content().string(containsString("Marcar como terminada")));

        web.perform(post("/tareas/1/terminar").param("estado", "Todos"))
                .andExpect(redirectedUrl("/?estado=Todos"));

        web.perform(get("/").param("estado", "TERMINADA"))
                .andExpect(content().string(containsString("Informe")))
                .andExpect(content().string(not(containsString("Diapositivas"))));

        web.perform(get("/").param("estado", "PENDIENTE"))
                .andExpect(content().string(containsString("Diapositivas")))
                .andExpect(content().string(not(containsString("Informe"))));
    }

    @Test
    void avisaSiFaltaUnCampo() throws Exception {
        web.perform(post("/tareas").param("nombreTarea", "").param("responsable", "Ana"))
                .andExpect(flash().attribute("error", "El nombre de la tarea es obligatorio."));
    }

    @Test
    void filtroVacioMuestraMensaje() throws Exception {
        web.perform(get("/").param("estado", "TERMINADA"))
                .andExpect(content().string(containsString("No hay tareas con estado TERMINADA.")));
    }
}
