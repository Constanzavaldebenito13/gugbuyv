package cl.dsy1102.fonda;

/**
 * Lanzador para ejecutar desde el IDE con el botón Run.
 *
 * El proyecto no usa module-info.java (trabaja con classpath). En ese modo,
 * si la clase con main extiende Application, Java responde "JavaFX runtime
 * components are missing". Esta clase no extiende Application y solo delega,
 * lo que evita el problema. Con Maven: mvn javafx:run
 */
public class Launcher {

    public static void main(String[] args) {
        AppFX.main(args);
    }
}
