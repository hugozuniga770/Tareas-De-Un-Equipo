package com.grupo10.tareas.controlador;

import com.grupo10.tareas.modelo.Tarea;
import com.grupo10.tareas.repositorio.TareaRepositorio;
import java.util.ArrayList;
import org.springframework.stereotype.Component;

/**
 * Valida los datos y llama al repositorio (diagrama: TareaControlador).
 */
@Component
public class TareaControlador {

    public static final String TODOS = "Todos";

    private TareaRepositorio repositorio;

    public TareaControlador(TareaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /** Con «Todos» devuelve la lista completa; con un estado, solo las que coinciden. */
    public ArrayList<Tarea> listar(String estado) {
        ArrayList<Tarea> registros = repositorio.listar();
        if (estado == null || estado.equals(TODOS)) {
            return registros;
        }
        if (!estado.equals(TareaRepositorio.PENDIENTE) && !estado.equals(TareaRepositorio.TERMINADA)) {
            throw new IllegalArgumentException("Estado desconocido: " + estado + ". Use Todos, PENDIENTE o TERMINADA.");
        }
        return filtrarPorEstado(registros, estado);
    }

    /** Valida que los dos campos estén llenos y guarda la tarea como PENDIENTE. */
    public void registrar(String nombreTarea, String responsable) {
        if (nombreTarea == null || nombreTarea.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la tarea es obligatorio.");
        }
        if (responsable == null || responsable.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del responsable es obligatorio.");
        }
        if (nombreTarea.trim().length() > 100 || responsable.trim().length() > 100) {
            throw new IllegalArgumentException("Cada campo admite hasta 100 caracteres.");
        }
        repositorio.insertar(nombreTarea.trim(), responsable.trim());
    }

    /** Marca la tarea como TERMINADA. Devuelve true si se actualizó. */
    public boolean cambiarEstado(int id) {
        if (id <= 0) {
            return false;
        }
        return repositorio.cambiarEstado(id);
    }

    /** Recorre el ArrayList del repositorio con un for con índice y copia las coincidencias a otro ArrayList. */
    private ArrayList<Tarea> filtrarPorEstado(ArrayList<Tarea> registros, String estado) {
        ArrayList<Tarea> coincidencias = new ArrayList<>();      // el otro ArrayList, vacío
        for (int i = 0; i < registros.size(); i++) {             // i va de 0 a size() - 1
            Tarea tarea = registros.get(i);                      // la tarea en la posición i
            if (tarea.getEstado().equals(estado)) {              // ¿tiene el estado elegido?
                coincidencias.add(tarea);                        // se copia al ArrayList nuevo
            }
        }
        return coincidencias;
    }
}
