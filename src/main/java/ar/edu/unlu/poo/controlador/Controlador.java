package ar.edu.unlu.poo.controlador;

import ar.edu.unlu.poo.modelo.Juego;
import ar.edu.unlu.poo.modelo.Eventos;
import ar.edu.unlu.poo.modelo.Jugador;
import ar.edu.unlu.poo.modelo.Ficha;
import ar.edu.unlu.poo.modelo.Extremo;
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

    private boolean partidaIniciada = false;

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

        // Controlador inicial: configuración
        if (controladorInicial == null) {
            procesarConfiguracion(entrada);
        }
        // Controladores de jugadores
        else if (jugador == null) {
            registrarJugador(entrada);
        } else {
            procesarAccionJugador(entrada);
        }
    }

    // ==========================================
    // CONFIGURACIÓN DE LA PARTIDA
    // ==========================================

    private void procesarConfiguracion(String entrada) {

        if (cantidadJugadores != 0) {
            return;
        }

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

    private void registrarJugador(String nombre) {

        jugador = new Jugador(nombre);
        modelo.agregarJugador(jugador);

        vista.setTitulo("Dominó - " + nombre);
        vista.mostrarMensaje("Nombre registrado correctamente.");

        controladorInicial.nombresIngresados++;

        if (controladorInicial.nombresIngresados ==
                controladorInicial.cantidadJugadores) {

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

    // ==========================================
    // PROCESAMIENTO DE ACCIONES
    // ==========================================

    private void procesarAccionJugador(String entrada) {

        if (!partidaIniciada) {
            vista.mostrarMensaje("Esperá a que todos los jugadores ingresen su nombre.");
            return;
        }

        if (modelo.getJugadorActual() != jugador) {
            vista.mostrarMensaje(
                    "No es tu turno. Está jugando " +
                            modelo.getJugadorActual().getNombre() + "."
            );
            return;
        }

        // Si estaba eligiendo un extremo, procesamos esa elección.
        if (fichaJugar != null) {
            procesarEleccionExtremo(entrada);
            return;
        }

        switch (entrada.toLowerCase()) {

            case "mostrarmano":
                mostrarMano();
                break;

            case "mostrarmesa":
                mostrarMesa();
                break;

            case "pasar":
                pasar();
                break;

            default:
                try {
                    int numero = Integer.parseInt(entrada);
                    procesarJugada(numero);

                } catch (NumberFormatException e) {
                    vista.mostrarMensaje(
                            "Ingresá el número de una ficha o un comando válido."
                    );
                }
                break;
        }
    }

    // ==========================================
    // JUGAR FICHAS
    // ==========================================

    private void procesarJugada(int numero) {

        ArrayList<Ficha> mano = jugador.getFichas();

        if (numero < 1 || numero > mano.size()) {
            vista.mostrarMensaje("Número de ficha inválido.");
            return;
        }

        fichaJugar = mano.get(numero - 1);

        // Primera ficha de la partida
        if (modelo.getMesa().toString().equals("La mesa está vacía.")) {

            if (!modelo.validarFichaInicial(fichaJugar)) {
                vista.mostrarMensaje(
                        "Tenés que iniciar con tu ficha más alta correspondiente."
                );

                fichaJugar = null;
                return;
            }

            modelo.jugarFichaInicial(fichaJugar);
            fichaJugar = null;
            return;
        }

        // Jugadas normales
        ArrayList<Extremo> extremos =
                modelo.getMesa().obtenerExtremosValidos(fichaJugar);

        if (extremos.isEmpty()) {

            vista.mostrarMensaje("No podés jugar esa ficha.");
            fichaJugar = null;

        } else if (extremos.size() == 1) {

            modelo.jugarFicha(fichaJugar, extremos.get(0));
            fichaJugar = null;

        } else {

            vista.mostrarMensaje(
                    "La ficha puede colocarse en ambos extremos:\n" +
                            "1. Izquierda\n" +
                            "2. Derecha"
            );
        }
    }

    private void procesarEleccionExtremo(String entrada) {

        Extremo extremoElegido;

        if (entrada.equals("1")) {
            extremoElegido = Extremo.IZQUIERDO;

        } else if (entrada.equals("2")) {
            extremoElegido = Extremo.DERECHO;

        } else {
            vista.mostrarMensaje("Ingresá 1 para izquierda o 2 para derecha.");
            return;
        }

        ArrayList<Extremo> extremos =
                modelo.getMesa().obtenerExtremosValidos(fichaJugar);

        if (!extremos.contains(extremoElegido)) {
            vista.mostrarMensaje("Esa ficha no puede colocarse en ese extremo.");
            return;
        }

        modelo.jugarFicha(fichaJugar, extremoElegido);
        fichaJugar = null;
    }

    // ==========================================
    // PASAR / ROBAR
    // ==========================================

    private void pasar() {

        if (modelo.getMesa().toString().equals("La mesa está vacía.")) {
            vista.mostrarMensaje("No podés pasar: primero hay que iniciar la partida.");
            return;
        }

        if (puedeJugar()) {
            vista.mostrarMensaje(
                    "Tenés fichas que podés jugar. No necesitás robar."
            );
            return;
        }

        vista.mostrarMensaje(
                "No tenés jugadas posibles. Robando fichas..."
        );

        modelo.pasar();
    }

    private boolean puedeJugar() {

        for (Ficha ficha : jugador.getFichas()) {

            if (!modelo.getMesa()
                    .obtenerExtremosValidos(ficha).isEmpty()) {

                return true;
            }
        }

        return false;
    }

    // ==========================================
    // MOSTRAR INFORMACIÓN
    // ==========================================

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

    private void mostrarManoInicial() {

        vista.mostrarMensaje("Tu mano inicial:");
        mostrarMano();
    }

    private void mostrarMesa() {

        vista.mostrarMesa(modelo.getMesa().toString());
    }

    // ==========================================
    // OBSERVER
    // ==========================================

    @Override
    public void actualizar(IObservable observable, Object evento) {

        Eventos eventoJuego = (Eventos) evento;

        switch (eventoJuego) {

            case PARTIDA_INICIADA:

                partidaIniciada = true;

                if (jugador == null) {
                    vista.mostrarMensaje("¡La partida comenzó!");
                    break;
                }

                mostrarManoInicial();

                if (modelo.getJugadorActual() == jugador) {
                    vista.mostrarMensaje("¡Es tu turno!");
                    vista.mostrarMensaje(
                            "Jugá tu ficha más alta para iniciar."
                    );
                } else {
                    vista.mostrarMensaje(
                            "La partida comenzó. Esperá tu turno."
                    );
                }

                break;

            case FICHA_JUGADA:

                if (jugador != null) {
                    mostrarMesa();
                    mostrarMano();
                }

                break;

            case ROBAR_FICHA:

                if (jugador != null) {
                    vista.mostrarMensaje("Robaste una ficha.");
                    mostrarMano();
                }

                break;

            case AVANZA_TURNO:

                if (jugador != null) {
                    System.out.println("Jugador de esta ventana: " + jugador.getNombre());

                    Jugador jugadorActual = modelo.getJugadorActual();

                    vista.limpiarPantalla();

                    vista.mostrarTurno(modelo.getJugadorActual().getNombre(), modelo.getBolsa().getCantidadFichas());
                    vista.mostrarMesa(modelo.getMesa().toString());
                    mostrarMano();

                    if (jugadorActual == jugador) {
                        vista.mostrarMensaje("¡Es tu turno!");
                    }
                }

                break;

        }

    }
}