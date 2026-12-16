package cl.duoc.quebradaverde.controlador;

import cl.duoc.quebradaverde.App;
import cl.duoc.quebradaverde.Configuracion;
import cl.duoc.quebradaverde.excepciones.ValidacionException;
import cl.duoc.quebradaverde.modelo.ActividadAmbiental;
import cl.duoc.quebradaverde.modelo.Estado;
import cl.duoc.quebradaverde.modelo.TipoActividad;
import cl.duoc.quebradaverde.repository.ActividadRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {
    private static final String TODOS = "Todos";
    private static final NumberFormat PESOS = NumberFormat.getIntegerInstance(new Locale("es", "CL"));

    @FXML private TextField txtBuscar;
    @FXML private HBox cajaFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<ActividadAmbiental> tabla;
    @FXML private TableColumn<ActividadAmbiental, String> colCodigo;
    @FXML private TableColumn<ActividadAmbiental, TipoActividad> colTipo;
    @FXML private TableColumn<ActividadAmbiental, String> colDescripcion;
    @FXML private TableColumn<ActividadAmbiental, String> colEstablecimiento;
    @FXML private TableColumn<ActividadAmbiental, Estado> colEstado;
    @FXML private TableColumn<ActividadAmbiental, Integer> colValor;
    @FXML private HBox panelIndicadores;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    private final ActividadRepository repository = App.crearRepository();

    private final ObservableList<ActividadAmbiental> datos = FXCollections.observableArrayList();

    private final FilteredList<ActividadAmbiental> filtrados = new FilteredList<>(datos, a -> true);

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colEstablecimiento.setCellValueFactory(new PropertyValueFactory<>("nombreEstablecimiento"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valorFinal"));

        colValor.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer valor, boolean vacio) {
                super.updateItem(valor, vacio);
                if (vacio || valor == null) {
                    setText(null);
                } else {
                    ActividadAmbiental a = getTableRow().getItem();
                    boolean desc = a != null && a.isConDescuento();
                    setText("$ " + PESOS.format(valor) + (desc ? "  (-10%)" : ""));
                }
            }
        });

        if (Configuracion.I2_ESTADO_EN_TABLA) {
            tabla.setRowFactory(tv -> new TableRow<>() {
                @Override
                protected void updateItem(ActividadAmbiental a, boolean vacio) {
                    super.updateItem(a, vacio);
                    getStyleClass().removeAll("fila-registrado", "fila-en_proceso", "fila-listo", "fila-cerrado");
                    if (!vacio && a != null) {
                        getStyleClass().add("fila-" + a.getEstado().name().toLowerCase());
                    }
                }
            });
        }

        SortedList<ActividadAmbiental> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);
        tabla.setPlaceholder(new Label("No hay actividades para mostrar."));

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        cmbFiltroTipo.getItems().add(TODOS);
        for (TipoActividad t : TipoActividad.values()) {
            cmbFiltroTipo.getItems().add(t.toString());
        }
        cmbFiltroTipo.setValue(TODOS);
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cajaFiltroTipo.setVisible(Configuracion.I3_FILTRO_POR_TIPO);
        cajaFiltroTipo.setManaged(Configuracion.I3_FILTRO_POR_TIPO);

        panelIndicadores.setVisible(Configuracion.I4_INDICADORES);
        panelIndicadores.setManaged(Configuracion.I4_INDICADORES);

        tabla.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tabla.getSelectionModel().getSelectedItem() != null) {
                onEditar();
            }
        });

        cargarDatos();
    }

    private boolean cargarDatos() {
        try {
            datos.setAll(repository.listarActividades());
            actualizarIndicadores();
            lblMensaje.setText("");
            return true;
        } catch (SQLException e) {
            lblMensaje.setText("No se pudo conectar a la base de datos: " + e.getMessage());
            mostrarError("Error de conexion",
                    "No se pudo leer la base de datos Oracle.\nRevise que el servicio esté iniciado y los datos de ConexionBD.\n\n"
                            + e.getMessage());
            return false;
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();

        filtrados.setPredicate(a -> {
            boolean coincideTexto = texto.isEmpty()
                    || a.getCodigo().toLowerCase().contains(texto)
                    || a.getNombreEstablecimiento().toLowerCase().contains(texto);
            boolean coincideTipo = !Configuracion.I3_FILTRO_POR_TIPO
                    || tipo == null || TODOS.equals(tipo)
                    || a.getTipo().toString().equals(tipo);
            return coincideTexto && coincideTipo;
        });
    }

    private void actualizarIndicadores() {
        long total = 0;
        for (ActividadAmbiental a : datos) {
            total += a.getValorFinal();
        }
        lblCantidad.setText(String.valueOf(datos.size()));
        lblTotal.setText("$ " + PESOS.format(total));
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ActividadAmbiental sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAviso("Seleccione una actividad de la tabla para editar.");
            return;
        }
        if (Configuracion.R1_AVANCE_ESTADO && sel.getEstado().esUltimo()) {
            mostrarAviso("La actividad " + sel.getCodigo() + " esta Cerrada y no puede editarse.");
            return;
        }
        abrirFormulario(sel);
    }

    @FXML
    private void onEliminar() {
        ActividadAmbiental sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAviso("Seleccione una actividad de la tabla para eliminar.");
            return;
        }
        if (Configuracion.R1_AVANCE_ESTADO && sel.getEstado().esUltimo()) {
            mostrarAviso("La actividad " + sel.getCodigo() + " está cerrada y no puede eliminarse.");
            return;
        }

        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION);
        confirmar.setTitle("Confirmar eliminacion");
        confirmar.setHeaderText("Eliminar " + sel.getCodigo());
        confirmar.setContentText("Se eliminara la actividad \"" + sel.getDescripcion() + "\". ¿Desea continuar?");
        confirmar.getDialogPane().getStylesheets().add(App.CSS);
        Optional<ButtonType> r = confirmar.showAndWait();
        if (r.isEmpty() || r.get() != ButtonType.OK) {
            return;
        }
        try {
            repository.eliminar(sel);
            if (cargarDatos()) {
                lblMensaje.setText("Actividad " + sel.getCodigo() + " eliminada.");
            }
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        cargarDatos();
    }

    private void abrirFormulario(ActividadAmbiental actividad) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("vista/formulario.fxml"));
            Parent raiz = loader.load();
            FormularioController ctrl = loader.getController();
            ctrl.iniciar(repository, actividad);

            Stage ventana = new Stage();
            ventana.setTitle(actividad == null ? "Nueva actividad" : "Editar " + actividad.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(App.CSS);
            ventana.setScene(escena);
            ventana.setResizable(false);
            ventana.showAndWait();

            if (ctrl.isGuardado() && cargarDatos()) {
                lblMensaje.setText(actividad == null ? "Actividad registrada." : "Cambios guardados.");
            }
        } catch (IOException e) {
            mostrarError("Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAviso(String mensaje) {
        Alert a = new Alert(Alert.AlertType.WARNING, mensaje);
        a.setHeaderText(null);
        a.getDialogPane().getStylesheets().add(App.CSS);
        a.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.ERROR, mensaje);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        a.getDialogPane().getStylesheets().add(App.CSS);
        a.showAndWait();
    }
}
