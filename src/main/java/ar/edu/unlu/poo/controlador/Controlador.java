package ar.edu.unlu.poo.controlador;

import ar.edu.unlu.poo.modelo.Juego;
import ar.edu.unlu.poo.modelo.Eventos;
import ar.edu.unlu.poo.modelo.Jugador;
import ar.edu.unlu.poo.modelo.Ficha;
import ar.edu.unlu.poo.observer.IObservable;
import ar.edu.unlu.poo.observer.IObservador;
import ar.edu.unlu.poo.vista.VistaConsola;
import javafx.stage.Stage;

import java.util.ArrayList;

public class Controlador implements IObservador {

    private Juego modelo;
    private VistaConsola vista;
    private Jugador jugador;
    private Controlador controladorInicial;
    private Ficha fichaJugar;

    private int cantidadJugadores;
    private int nombresIngresados;
    private ArrayList<Controlador> controladoresJugadores;

    // Constructor del controlador inicial
    public Controlador(Juego modelo) {
        this.modelo = modelo;
        this.modelo.agregarObservador(this);
        this.controladoresJugadores = new ArrayList<>();
    }

    // Constructor de cada jugador
    public Controlador(Juego modelo, Controlador controladorInicial) {
        this.modelo = modelo;
        this.controladorInicial = controladorInicial;
        this.modelo.agregarObservador(this);
    }

    public void setVista(VistaConsola vista) {
        this.vista = vista;
    }

    public void configurarEntrada() {
        vista.onEnviar(event -> procesarEntrada());
    }

    private void procesarEntrada() {

        String entrada = vista.getTextoEntrada().trim();

        if (entrada.isBlank()) {
            return;
        }

        vista.mostrarMensaje("> " + entrada);
        vista.limpiarEntrada();

        if (controladorInicial == null) {
            procesarConfiguracion(entrada);
        } else if (jugador == null) {
            registrarJugador(entrada);
        } else {
            procesarComandoJugador(entrada);
        }
    }
    private void mostrarMano() {

        StringBuilder texto = new StringBuilder();

        int i = 1;

        for (Ficha ficha : jugador.getFichas()) {
            texto.append(i)
                    .append(". ")
                    .append(ficha)
                    .append("\n");

            i++;
        }

        vista.mostrarMano(texto.toString());
    }

    private void procesarJugada(String entrada) {
        String[] partes = entrada.split(" ");

        if (partes.length != 2) {
            vista.mostrarMensaje("Uso: jugar <número>");
            return;
        }

        try {
            int numero = Integer.parseInt(partes[1]);
            ArrayList<Ficha> mano = jugador.getFichas();

            if (numero < 1 || numero > mano.size()) {
                vista.mostrarMensaje("Número de ficha inválido.");
                return;
            }

            fichaJugar = mano.get(numero - 1);

            ArrayList<Extremo> extremos = modelo.getMesa()
                    .obtenerExtremosValidos(fichaJugar);

            if (extremos.isEmpty()) {
                vista.mostrarMensaje("No podés jugar esa ficha.");
                fichaJugar = null;
            } else if (extremos.size() == 1) {
                modelo.jugarFicha(fichaJugar, extremos.get(0));
                fichaJugar = null;
            } else {
                vista.mostrarMensaje(
                        "¿Dónde querés colocarla? Escribí izquierda o derecha."
                );
            }

        } catch (NumberFormatException e) {
            vista.mostrarMensaje("Ingresá un número válido.");
        }
    }

    private void procesarComandoJugador(String entrada) {

        switch (entrada.toLowerCase()) {

            case "mostrarmano":
                mostrarMano();
                break;

            case "mostrarmesa":
                mostrarMesa();
                break;

            case "jugar":
                procesarJugada(entrada);
                break;

            default:
                vista.mostrarMensaje("Comando desconocido.");
                break;
        }
    }

    private void registrarJugador(String nombre) {

        jugador = new Jugador(nombre);
        modelo.agregarJugador(jugador);

        vista.setTitulo("Dominó - " + nombre);
        vista.mostrarMensaje("Nombre registrado correctamente.");

        controladorInicial.nombresIngresados++;


        if (controladorInicial.nombresIngresados == controladorInicial.cantidadJugadores) {
            controladorInicial.iniciarPartida();
        }
    }

    // Controlador inicial
    private void procesarConfiguracion(String entrada) {

        if (cantidadJugadores == 0) {
            try {
                int cantidad = Integer.parseInt(entrada);

                if (cantidad < 2 || cantidad > 4) {
                    vista.mostrarMensaje("La cantidad debe estar entre 2 y 4.");
                    return;
                }

                cantidadJugadores = cantidad;
                vista.mostrarMensaje("Se crearán " + cantidad + " ventanas.");
                crearVentanasJugadores();

            } catch (NumberFormatException e) {
                vista.mostrarMensaje("Ingresá un número válido.");
            }
        }
    }

    private void crearVentanasJugadores() {

        for (int i = 0; i < cantidadJugadores; i++) {

            Stage stage = new Stage();

            Controlador controladorJugador = new Controlador(modelo, this);
            VistaConsola vistaJugador = new VistaConsola(stage);

            controladorJugador.setVista(vistaJugador);
            controladorJugador.configurarEntrada();

            vistaJugador.setTitulo("Jugador " + (i + 1));
            vistaJugador.mostrarMensaje("Ingresá tu nombre:");

            vistaJugador.mostrar();

            controladoresJugadores.add(controladorJugador);
        }
    }

    // Cada ventana recibe el nombre de su jugador
    private void procesarNombreJugador(String entrada) {

        if (!jugador.getNombre().isBlank()) {
            vista.mostrarMensaje("Ya ingresaste tu nombre.");
            return;
        }

        Jugador nuevoJugador = new Jugador(entrada);

        // Guardamos el nombre en el modelo
        modelo.agregarJugador(nuevoJugador);

        jugador = nuevoJugador;

        vista.setTitulo("Dominó - " + entrada);
        vista.mostrarMensaje("Nombre registrado correctamente.");

        controladorInicial.nombresIngresados++;

        vista.deshabilitarEntrada();

        // Cuando todos ingresaron su nombre, comienza la partida
        if (controladorInicial.nombresIngresados == controladorInicial.cantidadJugadores) {
            controladorInicial.iniciarPartida();
        }
    }

    private void iniciarPartida() {
        try {
            modelo.iniciarPartida();
        } catch (IllegalStateException e) {
            vista.mostrarMensaje(e.getMessage());
        }
    }

    public void mostrarManoInicial() {
        if (jugador == null) {
            return;
        }

        vista.mostrarMensaje("Tu mano:");

        int i = 1;

        for (Ficha ficha : jugador.getFichas()) {
            vista.mostrarMensaje(i + ". " + ficha);
            i++;
        }
    }

    @Override
    public void actualizar(IObservable observable, Object evento) {

        Eventos eventoJuego = (Eventos) evento;

        switch (eventoJuego) {

            case PARTIDA_INICIADA:

                if (jugador == null) {
                    vista.mostrarMensaje("¡La partida comenzó!");
                } else {
                    mostrarManoInicial();
                }

                break;
        }
    }

    private void mostrarMesa() {
        vista.mostrarMesa(this.modelo.getMesa().toString());
    }

}