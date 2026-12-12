package cl.duoc.valhallafit;

import javafx.application.Application;

/**
 * Punto de entrada de la aplicación. Ejecuta esta clase para iniciar Valhalla Fit.
 * (Se usa una clase aparte de App para que JavaFX funcione al ejecutar desde el IDE sin módulos.)
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
