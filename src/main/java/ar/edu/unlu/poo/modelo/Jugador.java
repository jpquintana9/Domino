package ar.edu.unlu.poo.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Jugador {
    private String nombre;
    private ArrayList<Ficha> mano;
    private int puntaje;

    public Jugador(String nombre){
        this.nombre = nombre;
        this.mano = new ArrayList<>();
        this.puntaje = 0;
    }

    public void recibirFicha(Ficha fichaNueva){
        this.mano.add(fichaNueva);
    }

    public void removerFicha(Ficha fichaAEliminar){
        this.mano.remove(fichaAEliminar);
    }

    public int cantidadFichas(){
        return mano.size();
    }

    public boolean tieneFichas(){
        return cantidadFichas()>0;
    }

    public Ficha getDobleMayor(){
        Ficha dobleMayor = null;
        for (Ficha ficha: mano){
            if(ficha.esDoble()){
                if(dobleMayor==null || ficha.getValor()>dobleMayor.getValor()){
                    dobleMayor = ficha;
                }
            }
        }
        return dobleMayor;
    }

    public Ficha getFichaMayor(){
        Ficha fichaMayor = null;
        for(Ficha ficha: mano){
            if(fichaMayor==null || ficha.getValor()>fichaMayor.getValor()){
                fichaMayor = ficha;
            }
        }
        return fichaMayor;
    }

    public int calcularPuntaje() {
        int puntaje = 0;
        for(Ficha ficha: this.mano){
            puntaje += ficha.getValor();
        }
        return puntaje;
    }

    public void aumentarPuntaje(int puntosGanados){
        this.puntaje += puntosGanados;
    }


    public int getPuntaje() {
        return puntaje;
    }

    public ArrayList<Ficha> getFichas() {
        return Collections.unmodifiableList(mano);
    }

    public String getNombre() {
        return this.nombre;
    }

    public void devolverFichas(BolsaDeFichas bolsa) {
        for (Ficha ficha : mano) {
            bolsa.recibirFicha(ficha);
        }
        mano.clear();
    }

}
