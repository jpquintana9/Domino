package ar.edu.unlu.poo.modelo;
import java.util.ArrayList;

public class Juego {
    private ArrayList<Jugador> jugadores;
    private BolsaDeFichas bolsa;
    private Mesa mesa;
    private int turnoActual;

    public Juego() {
        this.jugadores = new ArrayList<>();
        this.bolsa = new BolsaDeFichas();
        this.mesa = new Mesa();
        this.turnoActual = 0;
    }

    public void agregarJugador(Jugador jugador){
        jugadores.add(jugador);
        //excepcion si ya hay 4 jugadores en el ArrayList
    }

    public void repartirFichas() {
        bolsa.mezclarFichas();

        for (Jugador jugador : jugadores) {
            for (int i = 0; i < 7; i++) {
                jugador.recibirFicha(bolsa.darFicha());
            }
        }
    }

    public Jugador devolverJugadorInicial(){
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

    public void avanzarTurno(){
        this.turnoActual++;
        if(turnoActual == jugadores.size()){
            turnoActual = 0;
        }
    }

    public boolean sePuedeIniciarPartida() {
        return jugadores.size() >= 2 && jugadores.size() <= 4;
    }

    public void iniciarPartida(){
        if(!sePuedeIniciarPartida()){
            //excepcion
        }
        this.repartirFichas();
        Jugador jugadorInicial = devolverJugadorInicial();
        turnoActual = jugadores.indexOf(jugadorInicial);
    }
    //podria ser un metodo propio->¿?
    Ficha fichaInicial = jugadorInicial.getDobleMayor();
        if (fichaInicial == null) {
        fichaInicial = jugadorInicial.getFichaMayor();
    }
        jugadorInicial.jugarFicha(fichaInicial);
        mesa.agregarPrimeraFicha(fichaInicial);

}
