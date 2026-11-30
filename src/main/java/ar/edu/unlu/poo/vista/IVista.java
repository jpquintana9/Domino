package ar.edu.unlu.poo.vista;

public interface IVista {

    void mostrarMensaje(String mensaje);

    void mostrarMano(String mano);

    void mostrarMesa(String mesa);

    void mostrarTurno(String nombreJugador, int fichasEnPozo);

}