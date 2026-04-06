package org.example.todolist.DAO;

import org.example.todolist.models.Tarea;

import java.time.LocalDate;
import java.util.List;

public interface TareaDAO {
    void save(Tarea tarea) throws Exception;
    void update(Tarea tarea) throws Exception;
    void delete(String id) throws Exception; // En Firebase los IDs suelen ser alfanuméricos (String)

    //Búsqueda
    List<Tarea> encontrarPorId(String userId) throws Exception;

}
