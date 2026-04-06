package org.example.todolist;


import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.example.todolist.DAO.TareaDAO;
import org.example.todolist.DAO.TareaDAOImpl;
import org.example.todolist.DAO.UsuarioDAO;
import org.example.todolist.DAO.UsuarioDAOImpl;
import org.example.todolist.FactoryStrategy.Factory;
import org.example.todolist.FactoryStrategy.Strategy;
import org.example.todolist.models.Tarea;
import org.example.todolist.models.Usuario;
import org.example.todolist.service.TareaService;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ToDoController {

    public static final String RUTA_PDF = "results/reporte_tareas.pdf";
    public static final String RUTA_EXCEL = "results/reporte_tareas.xlsx";

    private ObservableList<String> categoriasExistentes = FXCollections.observableArrayList();
    private ObservableList<Tarea> listaTareas = FXCollections.observableArrayList();

    @FXML private VBox panelLogin;
    @FXML private BorderPane panelDashboard;

    @FXML private Label lblBienvenida;
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPassword;
    @FXML private ProgressIndicator progressLogin;
    @FXML private Label lblMensaje;
    @FXML private Button btnLogin;

    @FXML private TextField txtNombre;
    @FXML private TextField txtDescripcion;
    @FXML private ComboBox<String> comboStatus;

    @FXML private DatePicker dateCrea;
    @FXML private Spinner<Integer> spnCreaH;
    @FXML private Spinner<Integer> spnCreaM;

    @FXML private DatePicker dateVen;
    @FXML private Spinner<Integer> spnVenH;
    @FXML private Spinner<Integer> spnVenM;

    @FXML private ComboBox<String> comboFiltroCategoria;

    @FXML private TableView<Tarea> TablaTareas;
    @FXML private TableColumn<Tarea, String> colId;
    @FXML private TableColumn<Tarea, String> colNombre;
    @FXML private TableColumn<Tarea, String> colDesc;
    @FXML private TableColumn<Tarea, String> colStatus;
    @FXML private TableColumn<Tarea, String> colFechaCrea;
    @FXML private TableColumn<Tarea, String> colFechaVen;
    @FXML private TableColumn<Tarea, String> colCategoria;

    @FXML private TextField txtNuevaEtiqueta;
    @FXML
    private FlowPane panelEtiquetas;
    private List<String> listaEtiquetas = new ArrayList<>();
    @FXML private TextField txtBuscador;

    @FXML private ComboBox<String> comboPeriodo;
    @FXML private PieChart chartCompletadas;
    @FXML private BarChart<String, Integer> chartCategorias;

    private String usuarioActual;
    private UsuarioDAO UsuarioDAOImpl = new UsuarioDAOImpl();
    private TareaDAO TareaDAOImpl = new TareaDAOImpl();
    private TareaService tareaService = new TareaService(TareaDAOImpl);

    @FXML
    public void initialize() {

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colFechaCrea.setCellValueFactory(new PropertyValueFactory<>("fechaCreacion"));
        colFechaVen.setCellValueFactory(new PropertyValueFactory<>("fechaVencimiento"));
        spnCreaH.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 0));
        spnCreaM.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));

        spnVenH.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 0));
        spnVenM.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));

        DateTimeFormatter formatofecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        // Formato para Fecha de Creación
        colFechaCrea.setCellFactory(col -> new TableCell<Tarea, String>() { // Ojo al String aquí
            @Override
            protected void updateItem(String fechaTexto, boolean empty) {
                super.updateItem(fechaTexto, empty);
                if (empty || fechaTexto == null || fechaTexto.isEmpty()) {
                    setText(null);
                } else {
                    try {
                        // Leemos el texto de Firebase y le damos el formato bonito
                        LocalDateTime fechaReal = LocalDateTime.parse(fechaTexto);
                        setText(fechaReal.format(formatofecha));
                    } catch (Exception e) {
                        setText("Formato inválido");
                    }
                }
            }
        });

        // Formato para Fecha de Vencimiento
        colFechaVen.setCellFactory(col -> new TableCell<Tarea, String>() {
            @Override
            protected void updateItem(String fechaTexto, boolean empty) {
                super.updateItem(fechaTexto, empty);

                if (empty || fechaTexto == null || fechaTexto.isEmpty()) {
                    setText(null);
                } else {
                    try {
                        LocalDateTime fechaReal = LocalDateTime.parse(fechaTexto);
                        setText(fechaReal.format(formatofecha));
                    } catch (Exception e) {

                        setText(fechaTexto);
                    }
                }
            }
        });

        colCategoria.setCellValueFactory(cellData -> {
            List<String> categorias = cellData.getValue().getCategorias();
            if (categorias == null || categorias.isEmpty()) {
                return new SimpleStringProperty("");
            } else {
                // Une las etiquetas
                return new SimpleStringProperty(String.join(", ", categorias));
            }
        });

        if (categoriasExistentes.isEmpty()) {
            categoriasExistentes.add("Todas");
        }

        comboFiltroCategoria.setItems(categoriasExistentes);
        comboFiltroCategoria.setValue("Todas");

        comboFiltroCategoria.setOnAction(e -> filtrarPorCategoria(comboFiltroCategoria.getValue()));
        comboStatus.setItems(FXCollections.observableArrayList("Pendiente", "En Proceso", "Completada"));
        comboStatus.setValue("Pendiente");

        TablaTareas.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtNombre.setText(newSelection.getNombre());
                txtDescripcion.setText(newSelection.getDescripcion());
                comboStatus.setValue(newSelection.getStatus());

                // Validamos que la fecha no sea nula antes de intentar leerla
                if (newSelection.getFechaVencimiento() != null) {
                    LocalDateTime fechaVen = LocalDateTime.parse(newSelection.getFechaVencimiento());

                    dateVen.setValue(fechaVen.toLocalDate());

                    spnVenH.getValueFactory().setValue(fechaVen.getHour());
                    spnVenM.getValueFactory().setValue(fechaVen.getMinute());
                }

                if (newSelection.getFechaCreacion() != null) {
                    LocalDateTime fechaCrea = LocalDateTime.parse(newSelection.getFechaCreacion());
                    dateCrea.setValue(fechaCrea.toLocalDate());
                    spnCreaH.getValueFactory().setValue(fechaCrea.getHour());
                    spnCreaM.getValueFactory().setValue(fechaCrea.getMinute());
                }

                if (newSelection.getCategorias() != null) {
                    for (String cat : newSelection.getCategorias()) {
                        txtNuevaEtiqueta.setText(cat);
                        agregarEtiquetaVisual();
                    }
                }
            }
        });

        txtBuscador.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarPorTexto();
        });
        TablaTareas.setItems(listaTareas);

        comboPeriodo.setItems(FXCollections.observableArrayList("Todo", "Esta semana", "Este mes", "Este año"));
        comboPeriodo.setValue("Todo");

        comboPeriodo.setOnAction(e -> actualizarGraficosPorPeriodo());

        renderizarGraficos(listaTareas);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String usuario = txtUser.getText().trim();
        String password = txtPassword.getText().trim();

        if (usuario.isEmpty() || password.isEmpty()) {
            lblMensaje.setText("Por favor, ingresa usuario y contraseña.");
            return;
        }

        Task<Usuario> loginTask = new Task<>() {
            @Override
            protected Usuario call() throws Exception {
                updateMessage("Validando...");
                return UsuarioDAOImpl.autenticar(usuario, password);
            }
        };

        btnLogin.disableProperty().bind(loginTask.runningProperty());
        lblMensaje.textProperty().bind(loginTask.messageProperty());
        progressLogin.visibleProperty().bind(loginTask.runningProperty());

        loginTask.setOnSucceeded(e -> {
            btnLogin.disableProperty().unbind();
            lblMensaje.textProperty().unbind();
            progressLogin.visibleProperty().unbind();
            progressLogin.setVisible(false);

            Usuario usuarioAutenticado = loginTask.getValue();
            if (usuarioAutenticado != null) {
                usuarioActual = usuarioAutenticado.getId();
                lblBienvenida.setText("Usuario: " + usuario);
                panelLogin.setVisible(false);
                panelDashboard.setVisible(true);
                loadTasks(usuarioActual);
            } else {
                btnLogin.setDisable(false);
                lblMensaje.setText("Datos incorrectos");
            }
        });

        loginTask.setOnFailed(e -> {
            btnLogin.disableProperty().unbind();
            lblMensaje.textProperty().unbind();
            progressLogin.visibleProperty().unbind();
            progressLogin.setVisible(false);

            btnLogin.setDisable(false);
            lblMensaje.setText("Error de conexión: " + loginTask.getException().getMessage());
        });

        new Thread(loginTask).start();
    }

    private void loadTasks(String usuarioId) {
        Task<List<Tarea>> task = tareaService.loadTareasTask(usuarioId);

        task.setOnSucceeded(e -> {
            List<Tarea> cloudList = task.getValue();
            listaTareas.clear();
            if (cloudList != null && !cloudList.isEmpty()) {
                listaTareas.addAll(cloudList);
                for (Tarea t : cloudList) {
                    if (t.getCategorias() != null) {
                        for (String cat : t.getCategorias()) {
                            if (!categoriasExistentes.contains(cat)) {
                                categoriasExistentes.add(cat);
                            }
                        }
                    }
                }
            }
            renderizarGraficos(listaTareas);
        });

        task.setOnFailed(e -> mostrarAlerta("Error de carga",
                "No se pudieron obtener las tareas",
                task.getException().getMessage()));

        new Thread(task).start();
    }

    @FXML
    private void agregarEtiquetaVisual() {
        String textoEtiqueta = txtNuevaEtiqueta.getText().trim();

        //validamos que no esté vacío y que no se haya agregado ya
        if (!textoEtiqueta.isEmpty() && !listaEtiquetas.contains(textoEtiqueta)) {

            listaEtiquetas.add(textoEtiqueta);

            Label etiquetaVisual = new Label(textoEtiqueta + "  ✖");
            etiquetaVisual.getStyleClass().add("etiqueta-pastilla"); // Clase CSS

            // al darle clic a la etiqueta, se elimine
            etiquetaVisual.setOnMouseClicked(e -> {
                panelEtiquetas.getChildren().remove(etiquetaVisual);
                listaEtiquetas.remove(textoEtiqueta);
            });

            // label a la pantalla
            panelEtiquetas.getChildren().add(etiquetaVisual);

            // limpiamos la caja de texto
            txtNuevaEtiqueta.clear();
        }
    }

    @FXML
    private void handleSave() {
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String status = comboStatus.getValue();

        if (nombre.isEmpty() || descripcion.isEmpty() || status == null || dateVen.getValue() == null) {
            mostrarAlerta("Campos Incompletos", "No se puede guardar", "Rellena todos los campos obligatorios.");
            return;
        }

        Tarea nuevaTarea = new Tarea();
        nuevaTarea.setNombre(nombre);
        nuevaTarea.setDescripcion(descripcion);
        nuevaTarea.setStatus(status);
        nuevaTarea.setFechaCreacion(LocalDateTime.now().toString());
        LocalDateTime fechaVen = LocalDateTime.of(dateVen.getValue(), LocalTime.of(spnVenH.getValue(), spnVenM.getValue()));
        nuevaTarea.setFechaVencimiento(fechaVen.toString());
        nuevaTarea.setCategorias(new ArrayList<>(listaEtiquetas));
        nuevaTarea.setIdUsuario(usuarioActual);

        Task<Void> saveTask = tareaService.addTareaTask(nuevaTarea);

        saveTask.setOnSucceeded(e -> {
            listaTareas.add(nuevaTarea);

            // extraemos las categorías de la nueva tarea y las agregamos al filtro
            if (nuevaTarea.getCategorias() != null) {
                for (String cat : nuevaTarea.getCategorias()) {
                    if (!categoriasExistentes.contains(cat)) {
                        categoriasExistentes.add(cat);
                    }
                }
            }

            limpiarFormulario();
            actualizarGraficosPorPeriodo();
            System.out.println("Guardado exitoso.");
        });

        saveTask.setOnFailed(e -> {
            Throwable error = saveTask.getException();
            mostrarAlerta("Error de Red", "No se pudo guardar en la nube", error.getMessage());
        });

        new Thread(saveTask).start();
    }

    @FXML
    private void handleDelete() {
        Tarea seleccionada = TablaTareas.getSelectionModel().getSelectedItem();

        if (seleccionada != null) {
            Task<Void> deleteTask = tareaService.deleteTareaTask(seleccionada.getId());

            deleteTask.setOnSucceeded(e -> {
                listaTareas.remove(seleccionada);
                actualizarGraficosPorPeriodo();
                System.out.println("Eliminado de Firebase.");
            });

            deleteTask.setOnFailed(e -> {
                System.err.println("Error al eliminar: " + deleteTask.getException().getMessage());
            });

            new Thread(deleteTask).start();
        } else {
            System.out.println("Selecciona una tarea para borrar.");
        }
    }

    @FXML
    private void handleUpdate() {
        Tarea seleccionada = TablaTareas.getSelectionModel().getSelectedItem();

        if (seleccionada != null) {
            seleccionada.setNombre(txtNombre.getText());
            seleccionada.setDescripcion(txtDescripcion.getText());
            seleccionada.setStatus(comboStatus.getValue());
            seleccionada.setCategorias(new ArrayList<>(listaEtiquetas));

            Task<Void> updateTask = tareaService.updateTareaTask(seleccionada);

            updateTask.setOnSucceeded(e -> {
                TablaTareas.refresh();
                limpiarFormulario();
                renderizarGraficos(listaTareas);
                System.out.println("Firebase actualizado.");
            });

            updateTask.setOnFailed(e -> mostrarAlerta("Error al actualizar",
                    "No se pudo actualizar",
                    updateTask.getException().getMessage()));

            new Thread(updateTask).start();
        } else {
            mostrarAlerta("Selección requerida", "Sin selección", "Selecciona una tarea para actualizar.");
        }
    }


    private void limpiarFormulario() {
        txtNombre.clear();
        txtDescripcion.clear();

        dateCrea.setValue(null);
        dateVen.setValue(null);

        //regresar los spinners a 0
        spnCreaH.getValueFactory().setValue(0);
        spnCreaM.getValueFactory().setValue(0);
        spnVenH.getValueFactory().setValue(0);
        spnVenM.getValueFactory().setValue(0);

        // Limpiar el sistema de etiquetas
        txtNuevaEtiqueta.clear();
    }

    private void filtrarPorCategoria(String categoriaSeleccionada) {
        if (categoriaSeleccionada.equals("Todas")) {
            TablaTareas.setItems(listaTareas);
        } else {
            ObservableList<Tarea> filtrada = FXCollections.observableArrayList();

            for (Tarea t : listaTareas) {
                // Revisamos si la lista de categorías de la tarea contiene la seleccionada
                if (t.getCategorias() != null && t.getCategorias().contains(categoriaSeleccionada)) {
                    filtrada.add(t);
                }
            }
            TablaTareas.setItems(filtrada);
        }
    }

    @FXML
    private void filtrarPorTexto() {
        String textoBusqueda = txtBuscador.getText().toLowerCase();

        //si el buscador está vacío, mostramos todas las tareas
        if (textoBusqueda == null || textoBusqueda.isEmpty()) {
            TablaTareas.setItems(listaTareas);
        } else {
            //creamos una lista filtrada basada en el nombre o la descripción
            ObservableList<Tarea> listaFiltrada = listaTareas.filtered(tarea -> {
                boolean coincideNombre = tarea.getNombre().toLowerCase().contains(textoBusqueda);
                boolean coincideDesc = tarea.getDescripcion().toLowerCase().contains(textoBusqueda);

                return coincideNombre || coincideDesc;
            });

            TablaTareas.setItems(listaFiltrada);
        }
    }

    @FXML
    protected void exportarPdf() {
        ejecutarExportacion("PDF", RUTA_PDF);
    }

    @FXML
    protected void exportarExcel() {
        ejecutarExportacion("EXCEL", RUTA_EXCEL);
    }

    private void ejecutarExportacion(String tipo, String ruta) {
        try {
            File file = new File(ruta);
            if (file.getParentFile() != null) file.getParentFile().mkdirs();

            Strategy estrategia = Factory.getStrategy(tipo);
            estrategia.exportar(listaTareas, ruta);

            openFile(ruta);
            mostrarMensaje("Reporte " + tipo + " generado con éxito.");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo exportar", e.getMessage());
        }
    }

    private void mostrarMensaje(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Mensaje");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void mostrarAlerta(String titulo, String encabezado, String contenido) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(contenido);
        alerta.showAndWait(); // Muestra la ventana y espera a que el usuario le de "OK"
    }

    private void openFile(String filename) {
        if (Desktop.isDesktopSupported()) {
            try {
                File myFile = new File(filename);
                Desktop.getDesktop().open(myFile);
            } catch (IOException ex) {
                // no hay aplicación registrada para abrir el archivo o no se encontró
                System.err.println("No se pudo abrir el archivo: " + ex.getMessage());
            }
        }
    }

    private void renderizarGraficos(List<Tarea> tareasParaMostrar) {
        //Gráfico de Pastel (Completadas vs No Completadas)
        long completadas = tareasParaMostrar.stream()
                .filter(t -> "Completada".equalsIgnoreCase(t.getStatus())).count();
        long noCompletadas = tareasParaMostrar.size() - completadas;

        chartCompletadas.setData(FXCollections.observableArrayList(
                new PieChart.Data("Completadas (" + completadas + ")", completadas),
                new PieChart.Data("Otras (" + noCompletadas + ")", noCompletadas)
        ));

        // Gráfico de Barras (Tareas por Categoría)
        chartCategorias.getData().clear();
        XYChart.Series<String, Integer> series = new XYChart.Series<>();
        series.setName("Tareas");

        Map<String, Integer> conteo = new HashMap<>();
        for (Tarea t : tareasParaMostrar) {
            if (t.getCategorias() != null) {
                for (String cat : t.getCategorias()) {
                    conteo.put(cat, conteo.getOrDefault(cat, 0) + 1);
                }
            }
        }

        conteo.forEach((cat, cantidad) -> {
            series.getData().add(new XYChart.Data<>(cat, cantidad));
        });

        chartCategorias.getData().add(series);
    }

    private void actualizarGraficosPorPeriodo() {
        String periodo = comboPeriodo.getValue();
        LocalDateTime ahora = LocalDateTime.now();

        if (periodo.equals("Todo")) {
            renderizarGraficos(listaTareas);
            return;
        }

        ObservableList<Tarea> tareasFiltradas = listaTareas.filtered(t -> {
            if (t.getFechaCreacion() == null) return false;

            LocalDateTime fechaT = LocalDateTime.parse(t.getFechaCreacion());

            switch (periodo) {
                case "Esta semana":
                    //verifica si la tarea es de los últimos 7 días
                    return fechaT.isAfter(ahora.minusDays(7));
                case "Este mes":
                    return fechaT.getMonth() == ahora.getMonth() && fechaT.getYear() == ahora.getYear();
                case "Este año":
                    return fechaT.getYear() == ahora.getYear();
                default:
                    return true;
            }
        });

        renderizarGraficos(tareasFiltradas);
    }

}
