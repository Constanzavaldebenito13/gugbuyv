package cl.dsy1102.fonda;

import cl.dsy1102.fonda.config.Variantes;
import cl.dsy1102.fonda.controller.PrincipalController;
import cl.dsy1102.fonda.dao.BebidaDaoMemoria;
import cl.dsy1102.fonda.dao.BebidaDaoMySQL;
import cl.dsy1102.fonda.dao.ConexionBD;
import cl.dsy1102.fonda.dao.PersistenciaException;
import cl.dsy1102.fonda.dao.ProveedorDaoMemoria;
import cl.dsy1102.fonda.dao.ProveedorDaoMySQL;
import cl.dsy1102.fonda.repository.FondaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * [IE 2.1.1] Clase de inicio: extiende Application, carga la vista principal
 * desde su FXML y la muestra en el Stage que entrega JavaFX.
 *
 * También es el punto donde se "arma" la aplicación: decide qué DAO usar y
 * se lo entrega al repositorio. Es el único lugar que nombra las clases
 * concretas de los DAO.
 */
public class AppFX extends Application {

    private static final String VISTA_PRINCIPAL = "/cl/dsy1102/fonda/view/principal.fxml";
    private static final String ESTILOS = "/cl/dsy1102/fonda/view/estilos.css";
    private static final String TEMA_FONDA = "/cl/dsy1102/fonda/view/tema-fonda.css";

    @Override
    public void start(Stage stage) throws IOException {
        FondaRepository repositorio;
        String origenDatos;
        Variantes variantes = Variantes.cargar();

        // [IE 3.4.1] Cambiar la persistencia es cambiar esta decisión: el
        // repositorio y los controladores no se enteran.
        if (ConexionBD.probarConexion()) {
            repositorio = new FondaRepository(new BebidaDaoMySQL(), new ProveedorDaoMySQL(), variantes);
            origenDatos = "MySQL";
        } else {
            repositorio = new FondaRepository(new BebidaDaoMemoria(), new ProveedorDaoMemoria(), variantes);
            origenDatos = "memoria (sin base de datos)";
            mostrarAviso("Sin conexión a MySQL",
                    "No fue posible conectar con la base de datos.\n"
                    + "La aplicación trabajará con datos de ejemplo en memoria: "
                    + "los cambios se perderán al cerrarla.\n\n"
                    + "Revisa que MySQL esté iniciado y los datos de ConexionBD.");
        }

        try {
            repositorio.cargar();
        } catch (PersistenciaException e) {
            mostrarAviso("Error al cargar los datos", e.getMessage());
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_PRINCIPAL));
        Parent raiz = loader.load();

        // Transferencia de datos: la clase de inicio entrega el repositorio
        // al controlador de la vista principal.
        PrincipalController controlador = loader.getController();
        controlador.inicializarDatos(repositorio, origenDatos);

        Scene escena = new Scene(raiz);
        // RF7: hoja de estilos propia. I1: el tema del contexto se suma encima.
        escena.getStylesheets().add(getClass().getResource(ESTILOS).toExternalForm());
        if (variantes.i1Tema()) {
            escena.getStylesheets().add(getClass().getResource(TEMA_FONDA).toExternalForm());
        }
        stage.setTitle("Fonda San Belarmino · Gestión de bebidas");
        stage.setScene(escena);
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.show();
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
