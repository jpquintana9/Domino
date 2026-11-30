package ar.edu.unlu.poo.modelo;
import ar.edu.unlu.poo.observer.Observable;

import java.util.ArrayList;

public class Juego extends Observable {
    private ArrayList<Jugador> jugadores;
    private BolsaDeFichas bolsa;
    private Mesa mesa;
    private int turnoActual;
    private final int puntajeObjetivo = 40;

    public Juego() {
        this.jugadores = new ArrayList<>();
        this.bolsa = new BolsaDeFichas();
        this.mesa = new Mesa();
        this.turnoActual = 0;
    }

    public void agregarJugador(Jugador jugador) {
        if (jugadores.size() >= 4) {
            throw new IllegalStateException("No se pueden agregar más de 4 jugadores.");
        }

        jugadores.add(jugador);
    }

    private void repartirFichas() {
        bolsa.mezclarFichas();

        for (Jugador jugador : jugadores) {
            for (int i = 0; i < 3; i++) {
                jugador.recibirFicha(bolsa.darFicha());
            }
        }
    }

    private Jugador devolverJugadorInicial(){
        Jugador jugadorInicial = null;
        Ficha dobleMayor = null;

        for(Jugador jugador: jugadores){
            if(jugador.getDobleMayor()!=null){
                if (dobleMayor==null || jugador.getDobleMayor().getValor()>dobleMayor.getValor()) {
                    dobleMayor = jugador.getDobleMayor();
                    jugadorInicial = jugador;
                }
            }
        }

        if(dobleMayor == null){
            Ficha fichaMayor = null;
            for(Jugador jugador: jugadores){
                if(jugador.getFichaMayor()!=null){
                    if(fichaMayor==null || jugador.getFichaMayor().getValor()>fichaMayor.getValor()){
                        fichaMayor = jugador.getFichaMayor();
                        jugadorInicial = jugador;
                    }
                }
            }
        }
    return jugadorInicial;
    }

    public Jugador getJugadorActual(){
        return jugadores.get(this.turnoActual);
    }

    private void avanzarTurno(){
        this.turnoActual++;
        if(turnoActual == jugadores.size()){
            turnoActual = 0;
        }
        this.notificarObservadores(Eventos.AVANZA_TURNO);
    }

    private boolean sePuedeIniciarPartida() {
        return jugadores.size() >= 2 && jugadores.size() <= 4;
    }

    public boolean validarFichaInicial(Ficha fichaSeleccionada) {
        Jugador jugadorInicial = jugadores.get(turnoActual);

        if (jugadorInicial.getDobleMayor() != null) {
            return jugadorInicial.getDobleMayor() == fichaSeleccionada;
        } else {
            return jugadorInicial.getFichaMayor() == fichaSeleccionada;
        }
    }

    public void jugarFichaInicial(Ficha fichaSeleccionada){
        if(!validarFichaInicial(fichaSeleccionada)){
            //notificar a controlador
            return;
        }
        mesa.agregarPrimeraFicha(fichaSeleccionada);
        jugadores.get(turnoActual).removerFicha(fichaSeleccionada);
        notificarObservadores(Eventos.FICHA_JUGADA);
        this.avanzarTurno();
    }

    public void jugarFicha(Ficha fichaSeleccionada, Extremo extremo) {
        Jugador jugadorActual = jugadores.get(turnoActual);

        if (!mesa.obtenerExtremosValidos(fichaSeleccionada).contains(extremo)) {
            return;
        }

        if (!mesa.agregarFicha(fichaSeleccionada, extremo)) {
            return;
        }

        jugadorActual.removerFicha(fichaSeleccionada);
        notificarObservadores(Eventos.FICHA_JUGADA);

        Jugador ganador = obtenerGanador();

        if (ganador != null) {
            sumarPuntajeAGanador(ganador);

            if (terminoLaPartida(ganador)) {
                return;
            }
            reiniciarRonda();
        } else {
            avanzarTurno();
        }
    }

    private boolean estaBloqueada() {
        if (!bolsa.estaVacia()) {
            return false;
        }

        for (Jugador jugador : jugadores) {
            if (puedeJugar(jugador)) {
                return false;
            }
        }

        return true;
    }

    public void iniciarPartida(){
        if(!sePuedeIniciarPartida()){
            throw new IllegalStateException( "Se necesitan entre 2 y 4 jugadores para iniciar."
                );
        }
        this.repartirFichas();
        Jugador jugadorInicial = devolverJugadorInicial();
        turnoActual = jugadores.indexOf(jugadorInicial);
        notificarObservadores(Eventos.PARTIDA_INICIADA);
    }

    private boolean puedeJugar(Jugador jugador) {
        for (Ficha ficha : jugador.getFichas()) {
            if (!mesa.obtenerExtremosValidos(ficha).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public void pasar() {
        Jugador jugadorActual = jugadores.get(turnoActual);

        while (!puedeJugar(jugadorActual) && !bolsa.estaVacia()) {
            jugadorActual.recibirFicha(bolsa.darFicha());
            notificarObservadores(Eventos.ROBAR_FICHA);
        }

        if (!puedeJugar(jugadorActual) && bolsa.estaVacia()) {

            if (estaBloqueada()) {
                Jugador ganador = obtenerGanadorPorBloqueo();

                sumarPuntajeAGanador(ganador);

                if (terminoLaPartida(ganador)) {
                    return;
                }

                reiniciarRonda();
                return;
            }

            avanzarTurno();
        }
    }

    private Jugador obtenerGanadorPorBloqueo() {
        Jugador ganador = null;
        int menorPuntaje = Integer.MAX_VALUE;

        for (Jugador jugador : jugadores) {
            int puntaje = jugador.calcularPuntaje();

            if (puntaje < menorPuntaje) {
                menorPuntaje = puntaje;
                ganador = jugador;
            }
        }

        return ganador;
    }

    private Jugador obtenerGanador(){
        Jugador jugadorGanador = null;
        for(Jugador jugador: jugadores){
            if(jugador.cantidadFichas()==0){
                jugadorGanador = jugador;
                return jugador;
            }
        }
        return jugadorGanador;
    }

    private void sumarPuntajeAGanador(Jugador jugadorGanador) {
        int puntaje = 0;

        for (Jugador jugador : jugadores) {
            if (jugador != jugadorGanador) {
                puntaje += jugador.calcularPuntaje();
            }
        }

        jugadorGanador.aumentarPuntaje(puntaje);
        notificarObservadores(Eventos.RONDA_TERMINADA);
    }

    private boolean terminoLaPartida(Jugador jugadorGanador) {
        if (jugadorGanador.getPuntaje() >= puntajeObjetivo) {
            notificarObservadores(Eventos.PARTIDA_TERMINADA);
            return true;
        }
        return false;
    }

    public ArrayList<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public Mesa getMesa() {
        return mesa;
    }

    private void reiniciarRonda() {
        for (Jugador jugador : jugadores) {
            jugador.devolverFichas(bolsa);
        }

        mesa.devolverFichas(bolsa);

        bolsa.mezclarFichas();
        repartirFichas();

        turnoActual = jugadores.indexOf(devolverJugadorInicial());

        notificarObservadores(Eventos.PARTIDA_INICIADA);
    }

    public BolsaDeFichas getBolsa() {
        return bolsa;
    }


}
