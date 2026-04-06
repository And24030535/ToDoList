package org.example.todolist.DAO;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.example.todolist.config.FireBase;
import org.example.todolist.models.Tarea;
import java.util.ArrayList;
import java.util.List;

public class TareaDAOImpl implements TareaDAO {
    private final Firestore db;
    private final String COLLECTION_NAME = "tareas";

    public TareaDAOImpl() {
        this.db = FireBase.getInstance().getDb();
    }

    @Override
    public void save(Tarea tarea) throws Exception {
        // Firebase genera un ID automáticamente si usamos un DocumentReference vacío
        DocumentReference docRef = db.collection(COLLECTION_NAME).document();
        tarea.setId(docRef.getId()); // Asignamos el ID generado al modelo

        ApiFuture<WriteResult> result = docRef.set(tarea);
        result.get();
    }

    @Override
    public void update(Tarea tarea) throws Exception {
        DocumentReference docRef = db.collection(COLLECTION_NAME).document(tarea.getId());
        ApiFuture<WriteResult> result = docRef.set(tarea);
        result.get();
    }

    @Override
    public void delete(String id) throws Exception {
        ApiFuture<WriteResult> result = db.collection(COLLECTION_NAME).document(id).delete();
        result.get();
    }

    @Override
    public List<Tarea> encontrarPorId(String userId) throws Exception {
        List<Tarea> listaTareas = new ArrayList<>();

        // Traer solo las tareas de este usuario en específico
        ApiFuture<QuerySnapshot> future = db.collection(COLLECTION_NAME)
                .whereEqualTo("idUsuario", userId)
                .get();

        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        for (QueryDocumentSnapshot document : documents) {
            listaTareas.add(document.toObject(Tarea.class));
        }
        return listaTareas;
    }
}
