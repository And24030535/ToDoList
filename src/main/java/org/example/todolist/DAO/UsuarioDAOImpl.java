package org.example.todolist.DAO;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import org.example.todolist.config.FireBase;
import org.example.todolist.models.Usuario;

import java.util.List;

public class UsuarioDAOImpl implements UsuarioDAO {
    private final Firestore db;

    public UsuarioDAOImpl() {
        this.db = FireBase.getInstance().getDb();
    }

    @Override
    public Usuario autenticar(String username, String password) throws Exception {
        //buscamos en la colección "usuarios"
        ApiFuture<QuerySnapshot> future = db.collection("usuarios")
                .whereEqualTo("user", username)
                .whereEqualTo("password", password)
                .get();

        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        //Si la lista no está vacía, los datos son correctas
        if (!documents.isEmpty()) {
            // Convertimos el primer documento encontrado al modelo Usuario
            Usuario usuarioLogueado = documents.get(0).toObject(Usuario.class);
            // Aseguramos de setearle el ID del documento
            usuarioLogueado.setId(documents.get(0).getId());
            return usuarioLogueado;
        }

        //si no encontró nada, datos incorrectas
        return null;
    }
}
