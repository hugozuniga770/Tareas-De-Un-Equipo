package com.grupo10.tareas.web;

import com.grupo10.tareas.controlador.TareaControlador;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * La pantalla web. Solo recibe lo que escribe el usuario, llama a TareaControlador y
 * muestra el resultado; no decide reglas ni toca la base.
 */
@Controller
public class TareaWeb {

    private final TareaControlador controlador;

    public TareaWeb(TareaControlador controlador) {
        this.controlador = controlador;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(defaultValue = TareaControlador.TODOS) String estado, Model modelo) {
        try {
            modelo.addAttribute("tareas", controlador.listar(estado));
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            estado = TareaControlador.TODOS;
            modelo.addAttribute("tareas", controlador.listar(estado));
        }
        modelo.addAttribute("estado", estado);
        modelo.addAttribute("total", controlador.listar(TareaControlador.TODOS).size());
        modelo.addAttribute("pendientes", controlador.listar("PENDIENTE").size());
        modelo.addAttribute("terminadas", controlador.listar("TERMINADA").size());
        modelo.addAttribute("estados", new String[] {TareaControlador.TODOS, "PENDIENTE", "TERMINADA"});
        return "index";
    }

    @PostMapping("/tareas")
    public String registrar(@RequestParam(required = false) String nombreTarea,
                            @RequestParam(required = false) String responsable,
                            RedirectAttributes avisos) {
        try {
            controlador.registrar(nombreTarea, responsable);
            avisos.addFlashAttribute("ok", "Tarea guardada como PENDIENTE.");
        } catch (IllegalArgumentException e) {
            avisos.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/tareas/{id}/terminar")
    public String terminar(@PathVariable int id,
                           @RequestParam(defaultValue = TareaControlador.TODOS) String estado,
                           RedirectAttributes avisos) {
        if (controlador.cambiarEstado(id)) {
            avisos.addFlashAttribute("ok", "Tarea marcada como TERMINADA.");
        } else {
            avisos.addFlashAttribute("error", "No se cambió: la tarea no existe o ya estaba terminada.");
        }
        avisos.addAttribute("estado", estado);
        return "redirect:/";
    }
}
