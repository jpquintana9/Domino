package ar.edu.unlu.poo;

import ar.edu.unlu.poo.controlador.Controlador;
import ar.edu.unlu.poo.modelo.Juego;
import ar.edu.unlu.poo.vista.VistaConsola;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Juego juego = new Juego();

        Controlador controlador = new Controlador(juego);

        VistaConsola vista = new VistaConsola(stage);

        controlador.setVista(vista);
        controlador.configurarEntrada();

        vista.setTitulo("Configuración del dominó");
        vista.mostrarMensaje("¿Cuántos jugadores van a participar?");
        vista.mostrarMensaje("Ingresá un número entre 2 y 4.");

        vista.mostrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}