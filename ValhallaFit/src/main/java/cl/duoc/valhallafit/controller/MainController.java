package cl.duoc.valhallafit.controller;

import cl.duoc.valhallafit.dao.PersistenciaException;
import cl.duoc.valhallafit.dao.PlanMysqlDAO;
import cl.duoc.valhallafit.dao.SocioMysqlDAO;
import cl.duoc.valhallafit.model.Plan;
import cl.duoc.valhallafit.model.PlanClases;
import cl.duoc.valhallafit.model.PlanLibre;
import cl.duoc.valhallafit.model.Socio;
import cl.duoc.valhallafit.repository.PlanRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista única: formulario para registrar o editar planes, tabla de planes,
 * búsqueda en tiempo real, filtro por tipo, indicadores y botones de acción.
 * <p>
 * Solo habla con PlanRepository: no tiene SQL ni datos de conexión.
 */
public class MainController {

    private static final String FILTRO_TODOS = "Todos";
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final PlanRepository repository = new PlanRepository(new PlanMysqlDAO(), new SocioMysqlDAO());

    /** Todos los planes leídos de la base de datos (colección observable que respalda la tabla). */
    private final ObservableList<Plan> planes = FXCollections.observableArrayList();
    /** Vista filtrada de la lista anterior: aplica la búsqueda y el filtro por tipo. */
    private FilteredList<Plan> planesFiltrados;
    /** Plan que se está editando en el formulario; null cuando el formulario registra uno nuevo. */
    private Plan original;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<Plan> tabla;
    @FXML private TableColumn<Plan, String> colCodigo;
    @FXML private TableColumn<Plan, String> colTipo;
    @FXML private TableColumn<Plan, String> colSocio;
    @FXML private TableColumn<Plan, String> colEstado;
    @FXML private TableColumn<Plan, String> colValor;

    // Formulario (lado izquierdo de la vista)
    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private DatePicker dpFechaInicio;
    @FXML private TextField txtDuracion;
    @FXML private Label lblEstado;
    @FXML private ComboBox<String> cbHorario;
    @FXML private TextField txtDiasPorSemana;
    @FXML private ComboBox<String> cbDisciplina;
    @FXML private TextField txtClasesPorSemana;
    @FXML private ComboBox<Socio> cbSocio;
    @FXML private CheckBox chkSocioNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private Label lblTotalPlanes;
    @FXML private Label lblSumaValores;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(FILTRO_TODOS, PlanLibre.TIPO, PlanClases.TIPO));
        cbFiltroTipo.setValue(FILTRO_TODOS);

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().calcularValorTotal())));
        tabla.setPlaceholder(new Label("No hay planes para mostrar."));

        // La tabla muestra la lista filtrada; el predicado se recalcula con cada tecla (tiempo real).
        planesFiltrados = new FilteredList<>(planes, plan -> true);
        tabla.setItems(planesFiltrados);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        // Cada fila se pinta según el estado del plan; la fila seleccionada usa el color normal.
        tabla.setRowFactory(tv -> new TableRow<Plan>() {
            @Override
            protected void updateItem(Plan plan, boolean vacia) {
                super.updateItem(plan, vacia);
                if (vacia || plan == null || isSelected()) {
                    setStyle("");
                } else {
                    setStyle(estiloFila(plan.getEstado()));
                }
            }

            @Override
            public void updateSelected(boolean seleccionada) {
                super.updateSelected(seleccionada);
                if (seleccionada || getItem() == null) {
                    setStyle("");
                } else {
                    setStyle(estiloFila(getItem().getEstado()));
                }
            }
        });

        // Formulario
        cbTipo.setItems(FXCollections.observableArrayList(PlanLibre.TIPO, PlanClases.TIPO));
        cbHorario.setItems(FXCollections.observableArrayList(PlanLibre.HORARIOS));
        cbDisciplina.setItems(FXCollections.observableArrayList(PlanClases.DISCIPLINAS));
        dpFechaInicio.setEditable(false);
        dpFechaInicio.setValue(LocalDate.now());
        // RF6: al elegir el tipo, solo quedan habilitados los datos propios de ese tipo.
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        chkSocioNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposSocio());
        actualizarCamposPorTipo();
        actualizarCamposSocio();

        cargarTabla();
        cargarSocios();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onEditar() {
        Plan seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un plan de la tabla para editar.");
            return;
        }
        cargarDatos(seleccionado);
        mostrarMensaje("Editando el plan " + seleccionado.getCodigo() + ". Cambia los datos y presiona \"Guardar cambios\".");
    }

    @FXML
    private void onRegistrar() {
        try {
            Plan plan = construirPlan();
            String mensaje;
            if (original == null) {
                repository.registrarPlan(plan);
                mensaje = "Plan " + plan.getCodigo() + " registrado correctamente.";
            } else {
                plan.setEstado(original.getEstado());
                repository.actualizarPlan(plan);
                mensaje = "Plan " + plan.getCodigo() + " actualizado correctamente.";
            }
            cargarTabla();
            cargarSocios();
            limpiarFormulario();
            mostrarMensaje(mensaje);
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Formulario limpio: puedes registrar un plan nuevo.");
    }

    @FXML
    private void onEliminar() {
        Plan seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un plan de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres eliminar el plan " + seleccionado.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repository.eliminarPlan(seleccionado.getCodigo());
                cargarTabla();
                mostrarMensaje("Plan " + seleccionado.getCodigo() + " eliminado correctamente.");
            } catch (PersistenciaException e) {
                mostrarMensaje(e.getMessage());
            }
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Plan seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un plan de la tabla para avanzar su estado.");
            return;
        }
        try {
            String nuevoEstado = repository.avanzarEstado(seleccionado.getCodigo());
            cargarTabla();
            mostrarMensaje("El plan " + seleccionado.getCodigo() + " ahora está en estado " + nuevoEstado + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onRenovar() {
        Plan seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un plan de la tabla para renovar.");
            return;
        }
        TextInputDialog dialogo = new TextInputDialog("1");
        dialogo.setTitle("Renovar plan");
        dialogo.setHeaderText("Renovar el plan " + seleccionado.getCodigo()
                + " (dura " + seleccionado.getDuracionMeses() + " meses)");
        dialogo.setContentText("Meses a agregar:");

        Optional<String> respuesta = dialogo.showAndWait();
        if (respuesta.isEmpty()) {
            return;
        }
        int meses;
        try {
            meses = Integer.parseInt(respuesta.get().trim());
        } catch (NumberFormatException e) {
            mostrarMensaje("Los meses a agregar deben ser un número entero.");
            return;
        }
        try {
            int duracionTotal = repository.renovarPlan(seleccionado.getCodigo(), meses);
            cargarTabla();
            mostrarMensaje("Plan " + seleccionado.getCodigo() + " renovado: ahora dura " + duracionTotal + " meses.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer los planes desde la base de datos y actualiza la tabla y los indicadores. */
    private void cargarTabla() {
        try {
            repository.cargar();
            planes.setAll(repository.listarPlanes());
        } catch (PersistenciaException e) {
            planes.clear();
            mostrarMensaje("Error al leer la información: " + e.getMessage());
        }
        actualizarIndicadores();
    }

    /** Indicador permanente: cantidad de planes registrados y suma de su valor total. */
    private void actualizarIndicadores() {
        double suma = 0;
        for (Plan plan : planes) {
            suma += plan.calcularValorTotal();
        }
        lblTotalPlanes.setText(String.valueOf(planes.size()));
        lblSumaValores.setText(formatearPesos(suma));
    }

    /** Combina la búsqueda de texto con el filtro por tipo: la tabla muestra solo lo que cumple ambos. */
    private void aplicarFiltro() {
        String texto = normalizar(txtBuscar.getText());
        String tipo = cbFiltroTipo.getValue();
        planesFiltrados.setPredicate(plan -> coincideTipo(plan, tipo) && coincideTexto(plan, texto));
    }

    private boolean coincideTipo(Plan plan, String tipo) {
        return tipo == null || FILTRO_TODOS.equals(tipo) || plan.getTipo().equals(tipo);
    }

    /** Busca por código del plan, por RUT del socio o por nombre del socio. */
    private boolean coincideTexto(Plan plan, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        String textoSinPuntos = texto.replace(".", "");
        return normalizar(plan.getCodigo()).contains(texto)
                || normalizar(plan.getSocio().getRut()).contains(textoSinPuntos)
                || normalizar(plan.getSocio().getNombreCompleto()).contains(texto);
    }

    /** Pasa a minúsculas para que la búsqueda no distinga mayúsculas de minúsculas. */
    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim().toLowerCase(LOCALE_CL);
    }

    // ---------------------------------------------------------------- formulario

    /** Llena la lista de socios registrados (se vuelve a llamar después de registrar un socio nuevo). */
    private void cargarSocios() {
        try {
            cbSocio.setItems(FXCollections.observableArrayList(repository.listarSocios()));
        } catch (PersistenciaException e) {
            mostrarMensaje("No se pudo cargar la lista de socios: " + e.getMessage());
        }
    }

    /** Carga en el formulario los datos de un plan existente (el código y el tipo no se pueden cambiar). */
    private void cargarDatos(Plan plan) {
        limpiarFormulario();
        original = plan;
        lblTitulo.setText("Editar plan " + plan.getCodigo());
        btnRegistrar.setText("Guardar cambios");

        cbTipo.setValue(plan.getTipo());   // primero el tipo: habilita sus campos propios
        cbTipo.setDisable(true);
        txtCodigo.setText(plan.getCodigo());
        txtCodigo.setDisable(true);        // RF4: el identificador no es editable
        dpFechaInicio.setValue(plan.getFechaInicio());
        txtDuracion.setText(String.valueOf(plan.getDuracionMeses()));
        lblEstado.setText(plan.getEstado());

        if (plan instanceof PlanLibre libre) {
            cbHorario.setValue(libre.getHorario());
            txtDiasPorSemana.setText(String.valueOf(libre.getDiasPorSemana()));
        } else if (plan instanceof PlanClases clases) {
            cbDisciplina.setValue(clases.getDisciplina());
            txtClasesPorSemana.setText(String.valueOf(clases.getClasesPorSemana()));
        }

        for (Socio socio : cbSocio.getItems()) {
            if (socio.getRut().equals(plan.getSocio().getRut())) {
                cbSocio.setValue(socio);
            }
        }
    }

    /** Deja el formulario vacío y en modo "registrar plan nuevo". */
    private void limpiarFormulario() {
        original = null;
        lblTitulo.setText("Nuevo plan");
        btnRegistrar.setText("Registrar");
        cbTipo.setDisable(false);
        txtCodigo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        dpFechaInicio.setValue(LocalDate.now());
        txtDuracion.clear();
        lblEstado.setText(Plan.PENDIENTE_DE_PAGO);
        chkSocioNuevo.setSelected(false);
        cbSocio.setValue(null);
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        actualizarCamposPorTipo();
        actualizarCamposSocio();
    }

    /** Lee el formulario y crea el plan del tipo elegido. Los modelos validan cada dato. */
    private Plan construirPlan() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de plan.");
        }
        String codigo = txtCodigo.getText();
        LocalDate fechaInicio = dpFechaInicio.getValue();
        int duracion = leerEntero(txtDuracion.getText(), "Duración: debe ser un número entero de meses.");
        Socio socio = obtenerSocio();

        if (PlanLibre.TIPO.equals(tipo)) {
            int dias = leerEntero(txtDiasPorSemana.getText(), "Días por semana: debe ser un número entero.");
            return new PlanLibre(codigo, fechaInicio, duracion, socio, cbHorario.getValue(), dias);
        }
        int clases = leerEntero(txtClasesPorSemana.getText(), "Clases por semana: debe ser un número entero.");
        return new PlanClases(codigo, fechaInicio, duracion, socio, cbDisciplina.getValue(), clases);
    }

    /** Devuelve el socio elegido de la lista o crea uno nuevo con los datos escritos (RF1). */
    private Socio obtenerSocio() {
        if (!chkSocioNuevo.isSelected()) {
            Socio elegido = cbSocio.getValue();
            if (elegido == null) {
                throw new IllegalArgumentException("Selecciona un socio o registra uno nuevo.");
            }
            return elegido;
        }
        Socio nuevo = new Socio(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        for (Socio existente : cbSocio.getItems()) {
            if (existente.getRut().equals(nuevo.getRut())) {
                throw new IllegalArgumentException("Ya existe un socio con el RUT " + nuevo.getRut()
                        + ". Desmarca \"Registrar socio nuevo\" y selecciónalo en la lista.");
            }
        }
        return nuevo;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** Habilita solo los datos propios del tipo elegido y limpia los del otro tipo. */
    private void actualizarCamposPorTipo() {
        boolean esLibre = PlanLibre.TIPO.equals(cbTipo.getValue());
        boolean esClases = PlanClases.TIPO.equals(cbTipo.getValue());

        cbHorario.setDisable(!esLibre);
        txtDiasPorSemana.setDisable(!esLibre);
        cbDisciplina.setDisable(!esClases);
        txtClasesPorSemana.setDisable(!esClases);

        if (!esLibre) {
            cbHorario.setValue(null);
            txtDiasPorSemana.clear();
        }
        if (!esClases) {
            cbDisciplina.setValue(null);
            txtClasesPorSemana.clear();
        }

        if (esLibre) {
            txtCodigo.setPromptText("Ej.: " + PlanLibre.PREFIJO + "-0001");
        } else if (esClases) {
            txtCodigo.setPromptText("Ej.: " + PlanClases.PREFIJO + "-0001");
        } else {
            txtCodigo.setPromptText("Ej.: PL-0001 o PC-0001");
        }
    }

    /** Alterna entre elegir un socio existente y escribir los datos de uno nuevo. */
    private void actualizarCamposSocio() {
        boolean nuevo = chkSocioNuevo.isSelected();
        cbSocio.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
        if (nuevo) {
            cbSocio.setValue(null);
        } else {
            txtRut.clear();
            txtNombre.clear();
            txtTelefono.clear();
        }
    }


    private static final String ESTILO_PENDIENTE = "-fx-background: #fff1d6;";
    private static final String ESTILO_ACTIVO = "-fx-background: #dff3dc;";
    private static final String ESTILO_FINALIZADO = "-fx-background: #e3e5e8;";

    /** @return estilo de la fila según el estado del plan (cada estado tiene un color distinto). */
    private String estiloFila(String estado) {
        if (estado.equals(Plan.PENDIENTE_DE_PAGO)) {
            return ESTILO_PENDIENTE;
        }
        if (estado.equals(Plan.ACTIVO)) {
            return ESTILO_ACTIVO;
        }
        return ESTILO_FINALIZADO;
    }

    private String formatearPesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
