package cl.dsy1102.fonda.controller;

import cl.dsy1102.fonda.model.Bebida;
import cl.dsy1102.fonda.model.BebidaAlcoholica;
import cl.dsy1102.fonda.model.BebidaSinAlcohol;
import cl.dsy1102.fonda.model.ConsumoResponsable;
import cl.dsy1102.fonda.model.Proveedor;
import cl.dsy1102.fonda.model.ValidacionException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controlador de la vista secundaria formulario-bebida.fxml.
 *
 * [IE 2.6.1]
 *  - Recibe datos del controlador principal con configurar(...).
 *  - Valida TODOS los campos antes de crear el objeto y muestra un mensaje
 *    por cada error, indicando qué corregir.
 *  - Devuelve el resultado con getResultado() (null si se canceló).
 */
public class FormularioBebidaController {

    private static final String TIPO_ALCOHOLICA = "Alcohólica";
    private static final String TIPO_SIN_ALCOHOL = "Sin alcohol";
    private static final String ESTILO_ERROR = "campo-error";

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtVolumen;
    @FXML private TextField txtStock;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Proveedor> cmbProveedor;
    @FXML private VBox panelAlcoholica;
    @FXML private TextField txtGrados;
    @FXML private CheckBox chkCertificada;
    @FXML private CheckBox chkVentaRestringida;
    @FXML private VBox panelSinAlcohol;
    @FXML private TextField txtAzucar;
    @FXML private CheckBox chkConHielo;
    @FXML private Label lblErrores;

    private Bebida bebidaOriginal;              // null si es una bebida nueva
    private Set<String> codigosUsados = new HashSet<>();
    private Bebida resultado;                   // lo que se devuelve al cerrar

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(TIPO_ALCOHOLICA, TIPO_SIN_ALCOHOL);
        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> mostrarPanelDelTipo(tipo));
        txtCodigo.setPromptText(Bebida.EJEMPLO_CODIGO);
        chkVentaRestringida.setText("Venta restringida (límite "
                + ConsumoResponsable.LIMITE_UNIDADES_POR_CLIENTE + " por cliente)");
        mostrarPanelDelTipo(null);
        lblErrores.setText("");
    }

    /**
     * Datos que entrega el controlador principal antes de mostrar la ventana.
     */
    public void configurar(Bebida bebida, List<Proveedor> proveedores, Set<String> codigosRegistrados) {
        this.bebidaOriginal = bebida;
        this.codigosUsados = codigosRegistrados;
        cmbProveedor.getItems().setAll(proveedores);

        if (bebida == null) {
            lblTitulo.setText("Nueva bebida");
            return;
        }

        // Modo edición: se cargan los datos actuales. El código (C5) y el tipo
        // no se pueden cambiar, por eso sus campos quedan deshabilitados.
        lblTitulo.setText("Editar bebida " + bebida.getCodigo());
        txtCodigo.setText(bebida.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(bebida.getNombre());
        txtVolumen.setText(String.valueOf(bebida.getVolumenML()));
        txtStock.setText(String.valueOf(bebida.getStock()));
        cmbProveedor.setValue(bebida.getProveedor());
        cmbTipo.setValue(bebida.getTipo());
        cmbTipo.setDisable(true);

        if (bebida instanceof BebidaAlcoholica alcoholica) {
            txtGrados.setText(String.valueOf(alcoholica.getGradosAlcohol()));
            chkCertificada.setSelected(alcoholica.isCertificada());
            chkVentaRestringida.setSelected(alcoholica.tieneVentaRestringida());
        } else if (bebida instanceof BebidaSinAlcohol sinAlcohol) {
            txtAzucar.setText(String.valueOf(sinAlcohol.getAzucarPorLitro()));
            chkConHielo.setSelected(sinAlcohol.isConHielo());
        }
    }

    public Bebida getResultado() {
        return resultado;
    }

    private void mostrarPanelDelTipo(String tipo) {
        boolean alcoholica = TIPO_ALCOHOLICA.equals(tipo);
        boolean sinAlcohol = TIPO_SIN_ALCOHOL.equals(tipo);
        panelAlcoholica.setVisible(alcoholica);
        panelAlcoholica.setManaged(alcoholica);
        panelSinAlcohol.setVisible(sinAlcohol);
        panelSinAlcohol.setManaged(sinAlcohol);
        if (cmbTipo.getScene() != null) {
            cmbTipo.getScene().getWindow().sizeToScene();
        }
    }

    // ------------------------------------------------------------ manejadores

    @FXML
    private void onGuardar(ActionEvent evento) {
        limpiarErrores();
        List<String> errores = new ArrayList<>();

        // 1) Lectura y validación campo por campo [C7]
        String codigo = leerCodigo(errores);
        String nombre = leerTexto(txtNombre, "Nombre", Bebida.LARGO_MAXIMO_NOMBRE, errores);
        Integer volumen = leerNumero(txtVolumen, "Volumen (ml)", Bebida.VOLUMEN_MIN, Bebida.VOLUMEN_MAX, errores);
        Integer stock = leerNumero(txtStock, "Stock", Bebida.STOCK_MIN, Bebida.STOCK_MAX, errores);
        Proveedor proveedor = cmbProveedor.getValue();
        if (proveedor == null) {
            marcar(cmbProveedor, "Proveedor: selecciona un proveedor de la lista.", errores);
        }
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            marcar(cmbTipo, "Tipo: selecciona Alcohólica o Sin alcohol.", errores);
        }

        Double grados = null;
        Integer azucar = null;
        if (TIPO_ALCOHOLICA.equals(tipo)) {
            grados = leerNumero(txtGrados, "Grados de alcohol",
                    BebidaAlcoholica.GRADOS_MIN, BebidaAlcoholica.GRADOS_MAX, errores);
        } else if (TIPO_SIN_ALCOHOL.equals(tipo)) {
            azucar = leerNumero(txtAzucar, "Azúcar (g/L)",
                    BebidaSinAlcohol.AZUCAR_MIN, BebidaSinAlcohol.AZUCAR_MAX, errores);
        }

        if (!errores.isEmpty()) {
            lblErrores.setText("Corrige lo siguiente:\n• " + String.join("\n• ", errores));
            return; // no se procesa nada con datos inválidos
        }

        // 2) Construcción del objeto. El modelo vuelve a validar: si algo
        //    se escapó, llega aquí como ValidacionException.
        try {
            resultado = construir(codigo, nombre, volumen, stock, proveedor, tipo, grados, azucar);
            cerrar();
        } catch (ValidacionException e) {
            lblErrores.setText("Corrige lo siguiente:\n• " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar(ActionEvent evento) {
        resultado = null;
        cerrar();
    }

    private Bebida construir(String codigo, String nombre, int volumen, int stock, Proveedor proveedor,
                             String tipo, Double grados, Integer azucar) {
        boolean esNueva = bebidaOriginal == null;
        if (TIPO_ALCOHOLICA.equals(tipo)) {
            if (esNueva) {
                BebidaAlcoholica nueva = new BebidaAlcoholica(codigo, nombre, volumen, stock, proveedor,
                        grados, chkCertificada.isSelected());
                nueva.setVentaRestringida(chkVentaRestringida.isSelected());
                return nueva;
            }
            return new BebidaAlcoholica(codigo, nombre, volumen, stock, bebidaOriginal.getEstado(), proveedor,
                    grados, chkCertificada.isSelected(), chkVentaRestringida.isSelected());
        }
        if (esNueva) {
            return new BebidaSinAlcohol(codigo, nombre, volumen, stock, proveedor, azucar, chkConHielo.isSelected());
        }
        return new BebidaSinAlcohol(codigo, nombre, volumen, stock, bebidaOriginal.getEstado(), proveedor,
                azucar, chkConHielo.isSelected());
    }

    // -------------------------------------------- métodos de lectura de campos

    private String leerCodigo(List<String> errores) {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        if (bebidaOriginal != null) {
            return bebidaOriginal.getCodigo(); // en edición no cambia
        }
        if (codigo.isEmpty()) {
            marcar(txtCodigo, "Código: es obligatorio.", errores);
        } else if (!Bebida.esCodigoValido(codigo)) {
            marcar(txtCodigo, "Código: usa el formato " + Bebida.EJEMPLO_CODIGO + " (FSB- y cuatro dígitos).", errores);
        } else if (codigosUsados.contains(codigo)) {
            marcar(txtCodigo, "Código: " + codigo + " ya está registrado; usa otro.", errores);
        }
        return codigo;
    }

    private String leerTexto(TextField campo, String etiqueta, int largoMaximo, List<String> errores) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            marcar(campo, etiqueta + ": es obligatorio.", errores);
            return null;
        }
        if (texto.length() > largoMaximo) {
            marcar(campo, etiqueta + ": máximo " + largoMaximo + " caracteres.", errores);
            return null;
        }
        return texto;
    }

    /**
     * [IE 1.2.1] Método con parámetros tipados y retorno declarado, con
     * sobrecarga: esta versión recibe límites int y devuelve un entero; la
     * de abajo recibe límites double y acepta decimales. Java elige cuál
     * ejecutar según el tipo de los argumentos.
     * [IE 1.5.1] Captura la excepción específica NumberFormatException justo
     * donde se genera (al convertir el texto en número).
     */
    private Integer leerNumero(TextField campo, String etiqueta, int minimo, int maximo, List<String> errores) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            marcar(campo, etiqueta + ": es obligatorio.", errores);
            return null;
        }
        try {
            int valor = Integer.parseInt(texto);
            if (valor < minimo || valor > maximo) {
                marcar(campo, etiqueta + ": debe estar entre " + minimo + " y " + maximo + ".", errores);
                return null;
            }
            return valor;
        } catch (NumberFormatException e) {
            marcar(campo, etiqueta + ": ingresa un número entero (sin puntos ni letras).", errores);
            return null;
        }
    }

    /** Sobrecarga de leerNumero para valores con decimales (límites double). */
    private Double leerNumero(TextField campo, String etiqueta, double minimo, double maximo, List<String> errores) {
        String texto = campo.getText() == null ? "" : campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            marcar(campo, etiqueta + ": es obligatorio.", errores);
            return null;
        }
        try {
            double valor = Double.parseDouble(texto);
            if (valor < minimo || valor > maximo) {
                marcar(campo, etiqueta + ": debe estar entre " + minimo + " y " + maximo + ".", errores);
                return null;
            }
            return valor;
        } catch (NumberFormatException e) {
            marcar(campo, etiqueta + ": ingresa un número (puedes usar coma decimal).", errores);
            return null;
        }
    }

    private void marcar(Control campo, String mensaje, List<String> errores) {
        if (!campo.getStyleClass().contains(ESTILO_ERROR)) {
            campo.getStyleClass().add(ESTILO_ERROR);
        }
        errores.add(mensaje);
    }

    private void limpiarErrores() {
        lblErrores.setText("");
        for (Node campo : List.of(txtCodigo, txtNombre, txtVolumen, txtStock, cmbTipo, cmbProveedor,
                txtGrados, txtAzucar)) {
            campo.getStyleClass().remove(ESTILO_ERROR);
        }
    }

    private void cerrar() {
        Stage ventana = (Stage) txtNombre.getScene().getWindow();
        ventana.close();
    }
}
