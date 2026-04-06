package org.example.todolist.service;


import javafx.concurrent.Task;
import org.example.todolist.DAO.TareaDAO;
import org.example.todolist.models.Tarea;

import java.util.List;

public class TareaService {

    //El Service necesita comunicarse con el DAO
    private final TareaDAO dao;

    public TareaService(TareaDAO dao) {
        this.dao = dao;
    }

    //Tarea asíncrona para guardar una tarea en Firebase
    public Task<Void> addTareaTask(Tarea t) {
        return new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                dao.save(t); // Llama a Firebase
                return null;
            }
        };
    }

    //Tarea asíncrona para cargar todas las tareas
    public Task<List<Tarea>> loadTareasTask(String userId) {
        return new Task<List<Tarea>>() {
            @Override
            protected List<Tarea> call() throws Exception {
                // Llamamos al método nuevo pasándole el ID del usuario
                return dao.encontrarPorId(userId);
            }
        };
    }

    //Tarea asíncrona para eliminar una tarea
    public Task<Void> deleteTareaTask(String id) {
        return new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                dao.delete(id);
                return null;
            }
        };
    }

    public Task<Void> updateTareaTask(Tarea t) {
        return new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                dao.update(t);
                return null;
            }
        };
    }
}
