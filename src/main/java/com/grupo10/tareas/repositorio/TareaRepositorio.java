package com.grupo10.tareas.repositorio;

import com.grupo10.tareas.modelo.Tarea;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Habla con la tabla tarea de MariaDB usando JdbcTemplate (diagrama: TareaRepositorio).
 */
@Repository
public class TareaRepositorio {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String TERMINADA = "TERMINADA";

    private JdbcTemplate jdbc;

    public TareaRepositorio(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Guarda una tarea nueva, siempre con estado PENDIENTE. */
    public void insertar(String nombreTarea, String responsable) {
        jdbc.update("INSERT INTO tarea (nombre_tarea, responsable, estado) VALUES (?, ?, ?)",
                nombreTarea, responsable, PENDIENTE);
    }

    /** Devuelve todas las tareas. Por cada fila «crea» un objeto Tarea. */
    public ArrayList<Tarea> listar() {
        List<Tarea> filas = jdbc.query(
                "SELECT id, nombre_tarea, responsable, estado FROM tarea ORDER BY id",
                (rs, numeroFila) -> new Tarea(
                        rs.getInt("id"),
                        rs.getString("nombre_tarea"),
                        rs.getString("responsable"),
                        rs.getString("estado")));
        return new ArrayList<>(filas);
    }

    /** Pasa la tarea de PENDIENTE a TERMINADA. Devuelve true si actualizó la fila. */
    public boolean cambiarEstado(int id) {
        int filasActualizadas = jdbc.update(
                "UPDATE tarea SET estado = ? WHERE id = ? AND estado = ?",
                TERMINADA, id, PENDIENTE);
        return filasActualizadas > 0;
    }
}
