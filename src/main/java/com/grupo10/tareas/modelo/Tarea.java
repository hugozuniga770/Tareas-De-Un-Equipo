package com.grupo10.tareas.modelo;

/**
 * Una tarea del trabajo en grupo (diagrama de clases: Tarea).
 */
public class Tarea {

    private int id;
    private String nombreTarea;
    private String responsable;
    private String estado;

    public Tarea(int id, String nombreTarea, String responsable, String estado) {
        this.id = id;
        this.nombreTarea = nombreTarea;
        this.responsable = responsable;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public String getNombreTarea() {
        return nombreTarea;
    }

    public String getResponsable() {
        return responsable;
    }

    public String getEstado() {
        return estado;
    }
}
