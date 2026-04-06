package org.example.todolist.config;

import com.google.cloud.firestore.Firestore;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.google.firebase.auth.FirebaseAuth;
import java.io.InputStream;

public final class FireBase {

    private static volatile FireBase instance;
    private Firestore db;
    private FirebaseAuth auth;

    private FireBase() {
        try {

            InputStream serviceAccount = getClass().getResourceAsStream("/org/example/todolist/todolist-5bb87-firebase-adminsdk-fbsvc-5b6e239f69.json");

            if (serviceAccount == null) {
                throw new RuntimeException("No se encontró el archivo JSON en la carpeta resources.");
            }

            //Configurar las credenciales para la conexión
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            // inicializar la App si no ha sido inicializada aún
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }

            this.db = FirestoreClient.getFirestore();
            this.auth = FirebaseAuth.getInstance();

        } catch (Exception e) {
            System.err.println("Error al conectar con Firebase: " + e.getMessage());
        }
    }

    public static FireBase getInstance() {
        if (instance == null) {
            synchronized (FireBase.class) {
                if (instance == null) instance = new FireBase();
            }
        }
        return instance;
    }

    public Firestore getDb() { return db; }
    public FirebaseAuth getAuth() { return auth; }
}