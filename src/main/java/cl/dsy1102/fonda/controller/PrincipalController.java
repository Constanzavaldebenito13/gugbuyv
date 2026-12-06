package cl.dsy1102.fonda.controller;

import cl.dsy1102.fonda.config.Variantes;
import cl.dsy1102.fonda.dao.PersistenciaException;
import cl.dsy1102.fonda.model.Bebida;
import cl.dsy1102.fonda.model.EstadoBebida;
import cl.dsy1102.fonda.model.ValidacionException;
import cl.dsy1102.fonda.repository.FondaRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador de la vista principal (principal.fxml).
 *
 * [IE 2.3.1] initialize() deja la vista en su estado inicial; cada botón
 * tiene su manejador (onAction en el FXML) y, después de cada operación,
 * se refrescan la tabla, el detalle, el resumen y los botones.
 *
 * Arquitectura MVC: este controlador NO conoce la base de datos ni los DAO.
 * Solo conversa con FondaRepository [IE 2.7.1].
 *
 * Variantes de interfaz (se activan en variantes.properties):
 *   I2 configurarFilasPorEstado()   I3 cmbFiltroTipo   I4 lblIndicadores
 * La I1 (tema) se aplica en AppFX al cargar las hojas de estilo.
 */
public class PrincipalController {

    private static final String VISTA_FORMULARIO = "/cl/dsy1102/fonda/view/formulario-bebida.fxml";
    private static final String TODOS_LOS_ESTADOS = "Todos los estados";
    private static final String TODOS_LOS_TIPOS = "Todos";

    // [IE 2.2.1] Cada atributo @FXML tiene un fx:id igual en principal.fxml.
    @FXML private Label lblOrigen;
    @FXML private Label lblVariantes;
    @FXML private Label lblIndicadores;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<Bebida> tblBebidas;
    @FXML private TableColumn<Bebida, String> colCodigo;
    @FXML private TableColumn<Bebida, String> colNombre;
    @FXML private TableColumn<Bebida, String> colTipo;
    @FXML private TableColumn<Bebida, String> colProveedor;
    @FXML private TableColumn<Bebida, Number> colStock;
    @FXML private TableColumn<Bebida, EstadoBebida> colEstado;
    @FXML private TableColumn<Bebida, Number> colPrecio;
    @FXML private Label lblConteo;
    @FXML private TextArea txtDetalle;
    @FXML private Spinner<Integer> spnUnidades;
    @FXML private Button btnVender;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;
    @FXML private Label lblResumen;

    private FondaRepository repositorio;

    // [IE 2.5.1] La tabla muestra una colección observable. Encima de ella,
    // FilteredList aplica el filtro y SortedList permite ordenar por columna.
    private final ObservableList<Bebida> bebidas = FXCollections.observableArrayList();
    private final FilteredList<Bebida> bebidasFiltradas = new FilteredList<>(bebidas, b -> true);

    /**
     * JavaFX lo llama automáticamente después de inyectar los @FXML.
     * Aquí todavía no está el repositorio: solo se configura la vista.
     */
    @FXML
    private void initialize() {
        configurarColumnas();

        SortedList<Bebida> bebidasOrdenadas = new SortedList<>(bebidasFiltradas);
        bebidasOrdenadas.comparatorProperty().bind(tblBebidas.comparatorProperty());
        tblBebidas.setItems(bebidasOrdenadas);
        tblBebidas.setPlaceholder(new Label("No hay bebidas que coincidan con el filtro."));

        cmbFiltroEstado.getItems().add(TODOS_LOS_ESTADOS);
        for (EstadoBebida estado : EstadoBebida.values()) {
            cmbFiltroEstado.getItems().add(estado.getEtiqueta());
        }
        cmbFiltroEstado.setValue(TODOS_LOS_ESTADOS);

        // [I3] Selector con "Todos" y cada uno de los tipos.
        cmbFiltroTipo.getItems().addAll(TODOS_LOS_TIPOS, "Alcohólica", "Sin alcohol");
        cmbFiltroTipo.setValue(TODOS_LOS_TIPOS);

        // [IE 2.5.1] Filtrado dinámico: cada tecla y cada cambio de un combo
        // vuelven a aplicar el filtro, sin botón "Buscar".
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        tblBebidas.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> mostrarSeleccion(seleccionada));

        spnUnidades.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));

        mostrarSeleccion(null);
        lblMensaje.setText("");
    }

    /**
     * Transferencia de datos desde AppFX: recibe el repositorio ya cargado.
     */
    public void inicializarDatos(FondaRepository repositorio, String origenDatos) {
        this.repositorio = repositorio;
        lblOrigen.setText("Datos: " + origenDatos);
        aplicarVariantesDeInterfaz(repositorio.getVariantes());
        refrescar(null);
    }

    /** Muestra u oculta los elementos de I2, I3 e I4 según la configuración. */
    private void aplicarVariantesDeInterfaz(Variantes variantes) {
        lblVariantes.setText("Variantes activas: " + variantes.resumen());

        cmbFiltroTipo.setVisible(variantes.i3FiltroPorTipo());
        cmbFiltroTipo.setManaged(variantes.i3FiltroPorTipo());

        lblIndicadores.setVisible(variantes.i4Indicadores());
        lblIndicadores.setManaged(variantes.i4Indicadores());

        if (variantes.i2EstadoEnTabla()) {
            configurarFilasPorEstado();
        }
    }

    /**
     * [I2] Estado visible en la tabla: cada fila recibe una clase CSS según
     * el estado de su bebida (estilos en estilos.css: fila-en-bodega,
     * fila-en-barra, fila-agotada).
     */
    private void configurarFilasPorEstado() {
        tblBebidas.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(Bebida bebida, boolean vacia) {
                super.updateItem(bebida, vacia);
                getStyleClass().removeAll("fila-en-bodega", "fila-en-barra", "fila-agotada");
                if (vacia || bebida == null) {
                    return;
                }
                switch (bebida.getEstado()) {
                    case EN_BODEGA:
                        getStyleClass().add("fila-en-bodega");
                        break;
                    case EN_BARRA:
                        getStyleClass().add("fila-en-barra");
                        break;
                    case AGOTADA:
                        getStyleClass().add("fila-agotada");
                        break;
                    default:
                        break;
                }
            }
        });
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colProveedor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProveedor().getNombre()));
        colStock.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStock()));
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));
        // Precio: polimorfismo en la tabla, cada fila usa la regla de su tipo
        // (y el descuento por cantidad si la variante R4 está activa).
        colPrecio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularPrecioFinal()));
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number precio, boolean vacia) {
                super.updateItem(precio, vacia);
                setText(vacia || precio == null ? null : String.format("$%,.0f", precio.doubleValue()));
            }
        });
    }

    // ------------------------------------------------------------- filtrado

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String estado = cmbFiltroEstado.getValue();
        String tipo = cmbFiltroTipo.getValue();

        // [I3] Los criterios se combinan: deben cumplirse todos a la vez.
        bebidasFiltradas.setPredicate(bebida -> coincideTexto(bebida, texto)
                && coincideEstado(bebida, estado)
                && coincideTipo(bebida, tipo));
        actualizarConteo();
    }

    /** Filtra por nombre, código o proveedor. */
    private boolean coincideTexto(Bebida bebida, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        return bebida.getNombre().toLowerCase().contains(texto)
                || bebida.getCodigo().toLowerCase().contains(texto)
                || bebida.getProveedor().getNombre().toLowerCase().contains(texto);
    }

    private boolean coincideEstado(Bebida bebida, String estado) {
        return estado == null || TODOS_LOS_ESTADOS.equals(estado)
                || bebida.getEstado().getEtiqueta().equals(estado);
    }

    private boolean coincideTipo(Bebida bebida, String tipo) {
        return tipo == null || TODOS_LOS_TIPOS.equals(tipo) || bebida.getTipo().equals(tipo);
    }

    @FXML
    private void onLimpiarFiltro(ActionEvent evento) {
        txtBuscar.clear();
        cmbFiltroEstado.setValue(TODOS_LOS_ESTADOS);
        cmbFiltroTipo.setValue(TODOS_LOS_TIPOS);
    }

    // -------------------------------------------------- manejadores de eventos

    /**
     * El formulario guarda con la acción que le pasamos (repositorio::agregar):
     * si el repositorio rechaza el registro, el formulario muestra el motivo
     * y sigue abierto.
     */
    @FXML
    private void onNuevo(ActionEvent evento) {
        Bebida nueva = abrirFormulario(null, repositorio::agregar);
        if (nueva == null) {
            return; // el usuario canceló
        }
        refrescar(nueva.getCodigo());
        mostrarExito("Bebida " + nueva.getCodigo() + " registrada en estado " + nueva.getEstado()
                + " con el proveedor " + nueva.getProveedor().getNombre() + ".");
    }

    @FXML
    private void onEditar(ActionEvent evento) {
        Bebida seleccionada = tblBebidas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        if (repositorio.estaBloqueada(seleccionada)) {   // R1 (el repositorio también lo valida)
            mostrarError("No se puede editar", seleccionada.getNombre() + " está en el último estado.");
            return;
        }
        Bebida editada = abrirFormulario(seleccionada, repositorio::actualizar);
        if (editada == null) {
            return;
        }
        refrescar(editada.getCodigo());
        mostrarExito("Bebida " + editada.getCodigo() + " actualizada.");
    }

    @FXML
    private void onEliminar(ActionEvent evento) {
        Bebida seleccionada = tblBebidas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar bebida");
        confirmacion.setHeaderText("¿Eliminar " + seleccionada.getNombre() + " (" + seleccionada.getCodigo() + ")?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }
        try {
            repositorio.eliminar(seleccionada.getCodigo());
            refrescar(null);
            mostrarExito("Bebida " + seleccionada.getCodigo() + " eliminada.");
        } catch (ValidacionException e) {
            mostrarError("No se pudo eliminar", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error en la base de datos", e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado(ActionEvent evento) {
        Bebida seleccionada = tblBebidas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionada.getCodigo());
            refrescar(seleccionada.getCodigo());
            mostrarExito(seleccionada.getNombre() + " pasó a " + seleccionada.getEstado() + ".");
        } catch (ValidacionException e) {
            mostrarError("No se pudo cambiar el estado", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error en la base de datos", e.getMessage());
        }
    }

    @FXML
    private void onVender(ActionEvent evento) {
        Bebida seleccionada = tblBebidas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        int unidades = spnUnidades.getValue();
        try {
            double total = repositorio.vender(seleccionada.getCodigo(), unidades);
            refrescar(seleccionada.getCodigo());
            mostrarExito(String.format("Venta: %d × %s = $%,.0f. Quedan %d unidades.",
                    unidades, seleccionada.getNombre(), total, seleccionada.getStock()));
        } catch (ValidacionException e) {
            mostrarError("Venta rechazada", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error en la base de datos", e.getMessage());
        }
    }

    // --------------------------------------------- navegación entre vistas

    /**
     * [IE 2.6.1] Abre el formulario como ventana modal y le transfiere datos:
     * la bebida a editar (o null si es nueva), los proveedores, los códigos
     * ya usados y la acción para guardar. Al cerrarse, lee el resultado
     * desde su controlador.
     *
     * @return la bebida que armó el formulario, o null si se canceló
     */
    private Bebida abrirFormulario(Bebida bebidaAEditar, GuardadoBebida accionGuardar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO));
            Parent raiz = loader.load();

            FormularioBebidaController formulario = loader.getController();
            formulario.configurar(bebidaAEditar, repositorio.listarProveedores(),
                    repositorio.codigosRegistrados(), accionGuardar);

            Stage ventana = new Stage();
            ventana.setTitle(bebidaAEditar == null ? "Nueva bebida" : "Editar " + bebidaAEditar.getCodigo());
            ventana.initOwner(tblBebidas.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            Scene escena = new Scene(raiz);
            escena.getStylesheets().addAll(tblBebidas.getScene().getStylesheets());
            ventana.setScene(escena);
            ventana.setResizable(false);
            ventana.showAndWait(); // se detiene aquí hasta que el formulario se cierra

            return formulario.getResultado();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario", e.getMessage());
            return null;
        }
    }

    // ----------------------------------------------- actualización de la vista

    /** Vuelve a leer el repositorio y deja seleccionada la bebida indicada. */
    private void refrescar(String codigoASeleccionar) {
        bebidas.setAll(repositorio.listar());
        tblBebidas.refresh();
        actualizarConteo();
        actualizarResumen();

        if (codigoASeleccionar != null) {
            for (Bebida bebida : tblBebidas.getItems()) {
                if (bebida.getCodigo().equals(codigoASeleccionar)) {
                    tblBebidas.getSelectionModel().select(bebida);
                    tblBebidas.scrollTo(bebida);
                    break;
                }
            }
        }
        mostrarSeleccion(tblBebidas.getSelectionModel().getSelectedItem());
    }

    private void mostrarSeleccion(Bebida bebida) {
        boolean haySeleccion = bebida != null;
        boolean bloqueada = haySeleccion && repositorio != null && repositorio.estaBloqueada(bebida);   // R1
        btnEditar.setDisable(!haySeleccion || bloqueada);
        btnEliminar.setDisable(!haySeleccion || bloqueada);
        btnVender.setDisable(!haySeleccion || bebida.getEstado() != EstadoBebida.EN_BARRA);
        btnAvanzarEstado.setDisable(!haySeleccion || !bebida.getEstado().tieneSiguiente());
        spnUnidades.setDisable(!haySeleccion);

        if (haySeleccion) {
            String ficha = bebida.obtenerDetalle(); // ficha polimórfica
            if (bloqueada) {
                ficha += "\n\nÚltimo estado: no se puede editar ni eliminar (R1).";
            }
            txtDetalle.setText(ficha);
            btnAvanzarEstado.setText(bebida.getEstado().tieneSiguiente()
                    ? "Pasar a «" + bebida.getEstado().siguiente() + "»"
                    : "Último estado");
        } else {
            txtDetalle.setText("Selecciona una bebida para ver su ficha.");
            btnAvanzarEstado.setText("Avanzar estado");
        }
    }

    private void actualizarConteo() {
        lblConteo.setText("Mostrando " + bebidasFiltradas.size() + " de " + bebidas.size() + " bebidas");
    }

    private void actualizarResumen() {
        StringBuilder resumen = new StringBuilder();
        for (Map.Entry<EstadoBebida, Integer> entrada : repositorio.contarPorEstado().entrySet()) {
            resumen.append(entrada.getKey()).append(": ").append(entrada.getValue()).append("   ");
        }
        resumen.append(String.format("|   Inventario valorizado: $%,.0f", repositorio.valorizarInventario()));
        lblResumen.setText(resumen.toString());

        // [I4] Indicadores permanentes: se recalculan después de cada operación.
        lblIndicadores.setText(String.format("Bebidas registradas: %d   ·   Suma de precios: $%,.0f",
                repositorio.listar().size(), repositorio.sumarPrecios()));
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-error");
        lblMensaje.getStyleClass().add("mensaje-ok");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String titulo, String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-ok");
        lblMensaje.getStyleClass().add("mensaje-error");
        lblMensaje.setText(mensaje);

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.initOwner(tblBebidas.getScene().getWindow());
        alerta.showAndWait();
    }
}
