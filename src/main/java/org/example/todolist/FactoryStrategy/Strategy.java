package org.example.todolist.FactoryStrategy;

import org.example.todolist.models.Tarea;

import java.util.List;

public interface Strategy {
    void exportar(List<Tarea> tareas, String ruta) throws Exception;
}
