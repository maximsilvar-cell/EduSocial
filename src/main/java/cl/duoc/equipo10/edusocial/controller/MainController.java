package cl.duoc.equipo10.edusocial.controller;

import cl.duoc.equipo10.edusocial.dao.MatriculaDAO;
import cl.duoc.equipo10.edusocial.dao.MatriculaDAOImpl;
import cl.duoc.equipo10.edusocial.dao.PersistenciaException;
import cl.duoc.equipo10.edusocial.model.Apoderado;
import cl.duoc.equipo10.edusocial.model.Matricula;
import cl.duoc.equipo10.edusocial.model.MatriculaPrivada;
import cl.duoc.equipo10.edusocial.model.MatriculaPublica;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Locale;

public class MainController {
    private final MatriculaDAO dao = new MatriculaDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final int MAX_MATRICULAS_POR_APODERADO = 4;
    private static final int MAX_PUBLICAS_ACTIVAS = 30;
    private static final int MAX_PRIVADAS_ACTIVAS = 20;

    @FXML
    private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private ComboBox<String> cbNivel;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreApoderado;
    @FXML private TextField txtTelefono;
    @FXML private CheckBox chkBeca;
    @FXML private TextField txtDistancia;
    @FXML private ComboBox<String> cbJornada;
    @FXML private TextField txtCuotas;
    @FXML private Label lblEstado;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Matricula> tabla;
    @FXML private TableColumn<Matricula, Integer> colId;
    @FXML private TableColumn<Matricula, String> colCodigo;
    @FXML private TableColumn<Matricula, String> colTipo;
    @FXML private TableColumn<Matricula, String> colEstudiante;
    @FXML private TableColumn<Matricula, String> colNivel;
    @FXML private TableColumn<Matricula, String> colEstado;
    @FXML private TableColumn<Matricula, String> colApoderado;
    @FXML private TableColumn<Matricula, String> colCosto;
    @FXML private Label lblMensaje;

    private Matricula enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(MatriculaPublica.TIPO, MatriculaPrivada.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbNivel.setItems(FXCollections.observableArrayList(Matricula.NIVELES));
        cbJornada.setItems(FXCollections.observableArrayList(MatriculaPrivada.JORNADAS));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEstudiante.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEstudiante()));
        colNivel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNivel()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colApoderado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApoderado().getNombre()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMatricula())));
        tabla.setPlaceholder(new Label("No hay matrículas para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Matricula matricula;
        try {
            matricula = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                String error = validarReglas(matricula, true);
                if (error != null) {
                    mostrarError(error);
                    return;
                }
                dao.insertar(matricula);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Matrícula " + matricula.getCodigo() + " registrada correctamente.");
            } else {
                matricula.setId(enEdicion.getId());
                matricula.restaurarEstado(enEdicion.getEstado());
                String error = validarReglas(matricula, false);
                if (error != null) {
                    mostrarError(error);
                    return;
                }
                dao.actualizar(matricula);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Matrícula " + matricula.getCodigo() + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Matricula seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una matrícula de la tabla para editar.");
            return;
        }
        if (seleccionada.isFinalizada()) {
            mostrarError("La matrícula " + seleccionada.getCodigo()
                    + " está Finalizada: las matrículas en el último estado no pueden editarse.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(seleccionada.getNombreEstudiante());
        txtEdad.setText(String.valueOf(seleccionada.getEdad()));
        cbNivel.setValue(seleccionada.getNivel());
        txtRut.setText(seleccionada.getApoderado().getRut());
        txtNombreApoderado.setText(seleccionada.getApoderado().getNombre());
        txtTelefono.setText(seleccionada.getApoderado().getTelefono());
        if (seleccionada instanceof MatriculaPublica publica) {
            chkBeca.setSelected(publica.isBecaAlimentacion());
            txtDistancia.setText(String.valueOf(publica.getDistancia()));
        } else if (seleccionada instanceof MatriculaPrivada privada) {
            cbJornada.setValue(privada.getJornada());
            txtCuotas.setText(String.valueOf(privada.getCuotas()));
        }
        lblEstado.setText(seleccionada.getEstado());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando " + describir(seleccionada) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onAvanzar() {
        Matricula seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una matrícula de la tabla para avanzar su estado.");
            return;
        }
        if (seleccionada.isFinalizada()) {
            mostrarError("La matrícula " + seleccionada.getCodigo()
                    + " está Finalizada: es su último estado y no puede avanzar.");
            return;
        }
        String anterior = seleccionada.getEstado();
        try {
            seleccionada.avanzarEstado();
            dao.actualizar(seleccionada);
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Matrícula " + seleccionada.getCodigo() + ": estado cambiado de "
                    + anterior + " a " + seleccionada.getEstado() + ".");
        } catch (PersistenciaException e) {
            cargarTabla();
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Matricula seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una matrícula de la tabla para eliminar.");
            return;
        }
        if (seleccionada.isFinalizada()) {
            mostrarError("La matrícula " + seleccionada.getCodigo()
                    + " está Finalizada: las matrículas en el último estado no pueden eliminarse.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private String validarReglas(Matricula matricula, boolean esNueva) throws PersistenciaException {
        List<Matricula> existentes = dao.obtenerTodos();
        String rut = matricula.getApoderado().getRut();

        // R2: máximo de matrículas por apoderado (la propia matrícula no cuenta al editar).
        long delApoderado = existentes.stream()
                .filter(m -> m.getId() != matricula.getId())
                .filter(m -> m.getApoderado().getRut().equals(rut))
                .count();
        if (delApoderado >= MAX_MATRICULAS_POR_APODERADO) {
            return "El apoderado " + matricula.getApoderado().getNombre() + " ya tiene "
                    + MAX_MATRICULAS_POR_APODERADO + " matrículas, que es el máximo permitido (R2).";
        }

        if (esNueva) {
            if (existentes.stream().anyMatch(m -> m.getCodigo().equals(matricula.getCodigo()))) {
                return "Ya existe una matrícula con el código " + matricula.getCodigo() + ".";
            }
            // R3: límite de matrículas activas por modalidad (las finalizadas no cuentan).
            boolean publica = MatriculaPublica.TIPO.equals(matricula.getTipo());
            long activas = existentes.stream()
                    .filter(m -> !m.isFinalizada())
                    .filter(m -> m.getTipo().equals(matricula.getTipo()))
                    .count();
            int limite = publica ? MAX_PUBLICAS_ACTIVAS : MAX_PRIVADAS_ACTIVAS;
            if (activas >= limite) {
                return "Se alcanzó el límite de " + limite + " matrículas "
                        + (publica ? "públicas" : "privadas") + " activas, sin contar las finalizadas (R3).";
            }
        }
        return null;
    }

    private Matricula crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de matrícula.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        int edad = leerEntero(txtEdad.getText(), "Edad: debe ser un número entero.");
        String nivel = cbNivel.getValue();
        if (nivel == null) {
            throw new IllegalArgumentException("Selecciona el nivel educativo.");
        }
        Apoderado apoderado = new Apoderado(txtRut.getText(), txtNombreApoderado.getText(), txtTelefono.getText());

        if (MatriculaPublica.TIPO.equals(tipo)) {
            double distancia = leerDecimal(txtDistancia.getText(),
                    "Distancia: debe ser un número (use coma o punto para los decimales).");
            return new MatriculaPublica(codigo, nombre, edad, nivel, apoderado,
                    chkBeca.isSelected(), distancia);
        }
        String jornada = cbJornada.getValue();
        if (jornada == null) {
            throw new IllegalArgumentException("Selecciona la jornada.");
        }
        int cuotas = leerEntero(txtCuotas.getText(), "Cuotas: debe ser un número entero.");
        return new MatriculaPrivada(codigo, nombre, edad, nivel, apoderado, jornada, cuotas);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esPublica = MatriculaPublica.TIPO.equals(cbTipo.getValue());
        boolean esPrivada = MatriculaPrivada.TIPO.equals(cbTipo.getValue());
        chkBeca.setDisable(!esPublica);
        txtDistancia.setDisable(!esPublica);
        cbJornada.setDisable(!esPrivada);
        txtCuotas.setDisable(!esPrivada);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtNombre.clear();
        txtEdad.clear();
        cbNivel.setValue(null);
        txtRut.clear();
        txtNombreApoderado.clear();
        txtTelefono.clear();
        chkBeca.setSelected(false);
        txtDistancia.clear();
        cbJornada.setValue(null);
        txtCuotas.clear();
        lblEstado.setText("—");
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Matricula registro) {
        return registro.getCodigo() + " (" + registro.getNombreEstudiante() + ")";
    }
    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
