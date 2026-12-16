package cl.duoc.quebradaverde.controlador;

import cl.duoc.quebradaverde.App;
import cl.duoc.quebradaverde.Configuracion;
import cl.duoc.quebradaverde.excepciones.ValidacionException;
import cl.duoc.quebradaverde.modelo.*;
import cl.duoc.quebradaverde.repository.ActividadRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class FormularioController {
    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextArea txtDescripcion;
    @FXML private Label lblFecha;
    @FXML private TextField txtParticipantes;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<TipoActividad> cmbTipo;
    @FXML private ComboBox<Establecimiento> cmbEstablecimiento;
    @FXML private ComboBox<Estado> cmbEstado;
    @FXML private VBox panelVisita;
    @FXML private ComboBox<Dificultad> cmbDificultad;
    @FXML private TextField txtLongitud;
    @FXML private VBox panelTaller;
    @FXML private ComboBox<Tema> cmbTema;
    @FXML private ComboBox<Kit> cmbKit;
    @FXML private Label lblError;

    private ActividadRepository repository;
    private ActividadAmbiental original;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cmbTipo.getItems().setAll(TipoActividad.values());
        cmbDificultad.getItems().setAll(Dificultad.values());
        cmbTema.getItems().setAll(Tema.values());
        cmbKit.getItems().setAll(Kit.values());

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();
    }

    public void iniciar(ActividadRepository repository, ActividadAmbiental actividad) {
        this.repository = repository;
        this.original = actividad;

        try {
            cmbEstablecimiento.getItems().setAll(repository.listarEstablecimientos());
        } catch (SQLException e) {
            lblError.setText("No se pudieron cargar los establecimientos: " + e.getMessage());
        }

        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        if (actividad == null) {
            lblTitulo.setText("Registrar actividad");
            lblFecha.setText(LocalDate.now().format(f));
            cmbEstado.getItems().setAll(Estado.REGISTRADO);
            cmbEstado.setValue(Estado.REGISTRADO);
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar actividad " + actividad.getCodigo());
            txtCodigo.setText(actividad.getCodigo());
            txtCodigo.setEditable(false);
            txtCodigo.getStyleClass().add("campo-bloqueado");
            txtDescripcion.setText(actividad.getDescripcion());
            lblFecha.setText(actividad.getFechaRegistro().format(f));
            txtParticipantes.setText(String.valueOf(actividad.getParticipantes()));
            txtDuracion.setText(String.valueOf(actividad.getDuracionHoras()));
            cmbTipo.setValue(actividad.getTipo());
            cmbTipo.setDisable(true);

            for (Establecimiento e : cmbEstablecimiento.getItems()) {
                if (e.getCodigo().equals(actividad.getEstablecimiento().getCodigo())) {
                    cmbEstablecimiento.setValue(e);
                }
            }

            if (Configuracion.R1_AVANCE_ESTADO) {
                cmbEstado.getItems().setAll(actividad.getEstado());
                if (actividad.getEstado().siguiente() != null) {
                    cmbEstado.getItems().add(actividad.getEstado().siguiente());
                }
            } else {
                cmbEstado.getItems().setAll(Estado.values());
            }
            cmbEstado.setValue(actividad.getEstado());

            if (actividad instanceof VisitaGuiada v) {
                cmbDificultad.setValue(v.getDificultad());
                txtLongitud.setText(String.valueOf(v.getLongitudKm()));
            } else if (actividad instanceof Taller t) {
                cmbTema.setValue(t.getTema());
                cmbKit.setValue(t.getKit());
            }
        }
    }

    private void actualizarCamposPorTipo() {
        TipoActividad tipo = cmbTipo.getValue();
        panelVisita.setDisable(tipo != TipoActividad.VISITA_GUIADA);
        panelTaller.setDisable(tipo != TipoActividad.TALLER);
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            ActividadAmbiental a = construirDesdeFormulario();
            if (original == null) {
                repository.registrar(a);
            } else {
                repository.actualizar(a, original.getEstado(), original.getEstablecimiento().getCodigo());
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            lblError.setText(e.getMessage());
        } catch (SQLException e) {
            lblError.setText("Error de base de datos: " + e.getMessage());
        }
    }

    private ActividadAmbiental construirDesdeFormulario() throws ValidacionException {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        ActividadRepository.validarCodigo(codigo);

        String descripcion = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            throw new ValidacionException("La descripcion es obligatoria.");
        }
        int participantes = ActividadRepository.leerEntero(txtParticipantes.getText(), "Participantes", 1, 40);
        int duracion = ActividadRepository.leerEntero(txtDuracion.getText(), "Duracion (horas)", 1, 6);

        TipoActividad tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de actividad.");
        }
        Establecimiento est = cmbEstablecimiento.getValue();
        if (est == null) {
            throw new ValidacionException("Seleccione un establecimiento o registre uno nuevo con el boton +.");
        }
        Estado estado = cmbEstado.getValue();
        LocalDate fecha = original == null ? LocalDate.now() : original.getFechaRegistro();

        if (tipo == TipoActividad.VISITA_GUIADA) {
            if (cmbDificultad.getValue() == null) {
                throw new ValidacionException("Seleccione la dificultad de la visita.");
            }
            double km = ActividadRepository.leerDecimal(txtLongitud.getText(), "Longitud del sendero (km)", 1, 5);
            return new VisitaGuiada(codigo, descripcion, fecha, participantes, duracion, estado, est,
                    cmbDificultad.getValue(), km);
        } else {
            if (cmbTema.getValue() == null) {
                throw new ValidacionException("Seleccione el tema del taller.");
            }
            if (cmbKit.getValue() == null) {
                throw new ValidacionException("Seleccione el kit de materiales.");
            }
            return new Taller(codigo, descripcion, fecha, participantes, duracion, estado, est,
                    cmbTema.getValue(), cmbKit.getValue());
        }
    }

    @FXML
    private void onNuevoEstablecimiento() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo establecimiento");
        dialogo.setHeaderText("Registrar establecimiento o agrupacion");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogo.getDialogPane().getStylesheets().add(App.CSS);

        TextField txtCod = new TextField();
        txtCod.setPromptText("Ej: EST-010");
        TextField txtNom = new TextField();
        txtNom.setPromptText("Ej: Escuela Los Canelos");
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.addRow(0, new Label("Codigo:"), txtCod);
        g.addRow(1, new Label("Nombre:"), txtNom);
        dialogo.getDialogPane().setContent(g);

        Optional<ButtonType> r = dialogo.showAndWait();
        if (r.isPresent() && r.get() == ButtonType.OK) {
            try {
                Establecimiento nuevo = repository.registrarEstablecimiento(txtCod.getText(), txtNom.getText());
                cmbEstablecimiento.getItems().add(nuevo);
                cmbEstablecimiento.setValue(nuevo);
                lblError.setText("");
            } catch (ValidacionException e) {
                lblError.setText(e.getMessage());
            } catch (SQLException e) {
                lblError.setText("Error de base de datos: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    public boolean isGuardado() {
        return guardado;
    }
}
