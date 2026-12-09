package com.grupo10.tareas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grupo10.tareas.controlador.TareaControlador;
import com.grupo10.tareas.modelo.Tarea;
import com.grupo10.tareas.repositorio.TareaRepositorio;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Pruebas del controlador y del repositorio contra H2 (TAR-RF-01 a 06). */
@SpringBootTest
class TareaControladorTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TareaControlador controlador;

    @BeforeEach
    void limpiar() {
        jdbc.update("DELETE FROM tarea");
        jdbc.execute("ALTER TABLE tarea ALTER COLUMN id RESTART WITH 1");
    }

    private ArrayList<Integer> ids(ArrayList<Tarea> tareas) {
        ArrayList<Integer> ids = new ArrayList<>();
        for (int i = 0; i < tareas.size(); i++) {
            ids.add(tareas.get(i).getId());
        }
        return ids;
    }

    private void cargarTresTareas() {
        controlador.registrar("A", "Ana");
        controlador.registrar("B", "Luis");
        controlador.registrar("C", "Eva");
        controlador.cambiarEstado(2);
    }

    @Test
    void registrarGuardaComoPendiente() {
        controlador.registrar("  Diagrama de clases ", "Ana");
        ArrayList<Tarea> tareas = controlador.listar("Todos");
        assertEquals(1, tareas.size());
        assertEquals("Diagrama de clases", tareas.get(0).getNombreTarea());
        assertEquals("Ana", tareas.get(0).getResponsable());
        assertEquals("PENDIENTE", tareas.get(0).getEstado());
    }

    @Test
    void registrarExigeLosDosCampos() {
        assertThrows(IllegalArgumentException.class, () -> controlador.registrar("", "Ana"));
        assertThrows(IllegalArgumentException.class, () -> controlador.registrar("Tarea", "   "));
        assertThrows(IllegalArgumentException.class, () -> controlador.registrar(null, "Ana"));
        assertThrows(IllegalArgumentException.class, () -> controlador.registrar("x".repeat(101), "Ana"));
        assertEquals(0, controlador.listar("Todos").size());
    }

    @Test
    void cambiarEstadoDevuelveTrueSiActualizoLaFila() {
        controlador.registrar("Script SQL", "Luis");
        assertTrue(controlador.cambiarEstado(1));
        assertEquals("TERMINADA", jdbc.queryForObject("SELECT estado FROM tarea WHERE id = 1", String.class));
    }

    @Test
    void cambiarEstadoDevuelveFalseSiNoExisteOYaEstabaTerminada() {
        assertFalse(controlador.cambiarEstado(99));
        controlador.registrar("Script SQL", "Luis");
        assertTrue(controlador.cambiarEstado(1));
        assertFalse(controlador.cambiarEstado(1));
    }

    @Test
    void filtroTodosDevuelveLaListaCompleta() {
        cargarTresTareas();
        assertEquals(java.util.List.of(1, 2, 3), ids(controlador.listar("Todos")));
    }

    @Test
    void filtroPendiente() {
        cargarTresTareas();
        assertEquals(java.util.List.of(1, 3), ids(controlador.listar("PENDIENTE")));
    }

    @Test
    void filtroTerminada() {
        cargarTresTareas();
        assertEquals(java.util.List.of(2), ids(controlador.listar("TERMINADA")));
    }

    @Test
    void filtroRechazaUnEstadoDesconocido() {
        assertThrows(IllegalArgumentException.class, () -> controlador.listar("BORRADA"));
    }

    @Test
    void repositorioUsaParametrosYNoArmaElSqlConTexto() {
        controlador.registrar("x'); DROP TABLE tarea; --", "Ana");
        assertEquals("x'); DROP TABLE tarea; --", controlador.listar("Todos").get(0).getNombreTarea());
        assertEquals(TareaRepositorio.PENDIENTE, controlador.listar("Todos").get(0).getEstado());
    }
}
