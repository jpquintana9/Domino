package ar.edu.unlu.poo.vista;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VistaConsola implements IVista {

    private Stage stage;
    private TextArea areaTexto;
    private TextField campoEntrada;
    private Button botonEnviar;

    public VistaConsola(Stage stage) {
        this.stage = stage;

        areaTexto = new TextArea();
        areaTexto.setEditable(false);
        areaTexto.setWrapText(true);
        areaTexto.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 14px;");
        campoEntrada = new TextField();
        campoEntrada.setPromptText("Escribí tu mensaje...");

        botonEnviar = new Button("Enviar");

        HBox panelEntrada = new HBox(10, campoEntrada, botonEnviar);
        VBox layout = new VBox(10, areaTexto, panelEntrada);

        layout.setPadding(new Insets(15));

        HBox.setHgrow(campoEntrada, Priority.ALWAYS);
        VBox.setVgrow(areaTexto, Priority.ALWAYS);

        Scene scene = new Scene(layout, 600, 400);

        stage.setTitle("Dominó");
        stage.setScene(scene);

        stage.setOnShown(e -> campoEntrada.requestFocus());

        limpiarPantalla();
    }

    public void onEnviar(EventHandler<ActionEvent> handler) {
        botonEnviar.setOnAction(handler);
        campoEntrada.setOnAction(handler);
    }

    public String getTextoEntrada() {
        return campoEntrada.getText();
    }

    private void mostrarEncabezado() {
        areaTexto.appendText("""
                 ,------.   ,-----. ,--.   ,--.,--.,--.  ,--. ,-----.
                 |  .-.  \\ '  .-.  '|   `.'   ||  ||  ,'.|  |'  .-.  '
                 |  |  \\  :|  | |  ||  |'.'|  ||  ||  |' '  ||  | |  |
                 |  '--'  /'  '-'  '|  |   |  ||  ||  | `   |'  '-'  '
                 `-------'  `-----' `--'   `--'`--'`--'  `--' `-----'
                """);
    }

    public void limpiarPantalla() {
        areaTexto.clear();
        mostrarEncabezado();
    }

    public void limpiarEntrada() {
        campoEntrada.clear();
    }

    public void setTitulo(String titulo) {
        stage.setTitle(titulo);
    }

    public void deshabilitarEntrada() {
        campoEntrada.setDisable(true);
        botonEnviar.setDisable(true);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        areaTexto.appendText(mensaje + "\n");
        areaTexto.setScrollTop(Double.MAX_VALUE);
    }

    @Override
    public void mostrarMano(String mano) {
        mostrarMensaje("Tu mano:\n" + mano);
    }

    @Override
    public void mostrarMesa(String mesa) {
        mostrarMensaje("MESA:\n" + mesa + "\n");
    }

    @Override
    public void mostrarTurno(String nombreJugador, int fichasEnPozo) {
        mostrarMensaje(
                "Turno de: " + nombreJugador +
                        "\t\t Fichas en pozo: " + fichasEnPozo + "\n"
        );
    }
    public void mostrar() {
        stage.show();
    }
}