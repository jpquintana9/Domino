package ar.edu.unlu.poo.modelo;

import java.util.ArrayList;

import static ar.edu.unlu.poo.modelo.Extremo.DERECHO;
import static ar.edu.unlu.poo.modelo.Extremo.IZQUIERDO;

public class Mesa {
    private ArrayList<Ficha> cadenaDeFichas;
    private Valor valorExtremoIzq;
    private Valor valorExtremoDer;

    public Mesa(){
        cadenaDeFichas = new ArrayList<>();
        this.valorExtremoDer = null;
        this.valorExtremoIzq = null;
    }

    public boolean agregarPrimeraFicha(Ficha fichaNueva) {
        if (!cadenaDeFichas.isEmpty()) {
            return false;
        }

        cadenaDeFichas.add(fichaNueva);
        valorExtremoIzq = fichaNueva.getLadoA();
        valorExtremoDer = fichaNueva.getLadoB();

        return true;
    }

    public ArrayList<Extremo> obtenerExtremosValidos(Ficha fichaNueva){
        ArrayList<Extremo> extremos = new ArrayList<>();
        if(fichaNueva.getLadoA()==valorExtremoDer || fichaNueva.getLadoB()==valorExtremoDer){
            extremos.add(DERECHO);
        }
        if(fichaNueva.getLadoA()==valorExtremoIzq || fichaNueva.getLadoB()==valorExtremoIzq){
            extremos.add(IZQUIERDO);
        }
        return extremos;
    }

    public boolean agregarFicha(Ficha fichaNueva, Extremo extremo) {

        if (extremo == DERECHO) {
            if (fichaNueva.getLadoA() == valorExtremoDer) {
                cadenaDeFichas.add(fichaNueva);
                valorExtremoDer = fichaNueva.getLadoB();
                return true;
            }
            else if (fichaNueva.getLadoB() == valorExtremoDer) {
                cadenaDeFichas.add(fichaNueva);
                valorExtremoDer = fichaNueva.getLadoA();
                return true;
            }
        }

        if (extremo == IZQUIERDO) {
            if (fichaNueva.getLadoA() == valorExtremoIzq) {
                cadenaDeFichas.add(0, fichaNueva);
                valorExtremoIzq = fichaNueva.getLadoB();
                return true;
            }
            else if (fichaNueva.getLadoB() == valorExtremoIzq) {
                cadenaDeFichas.add(0, fichaNueva);
                valorExtremoIzq = fichaNueva.getLadoA();
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        if (cadenaDeFichas.isEmpty()) {
            return "La mesa está vacía.";
        }

        StringBuilder cadena = new StringBuilder();
        Valor valorActual = valorExtremoIzq;

        for (Ficha ficha : cadenaDeFichas) {

            Valor ladoA = ficha.getLadoA();
            Valor ladoB = ficha.getLadoB();

            if (ladoA != valorActual) {
                Valor auxiliar = ladoA;
                ladoA = ladoB;
                ladoB = auxiliar;
            }

            cadena.append("[")
                    .append(ladoA)
                    .append(" | ")
                    .append(ladoB)
                    .append("] ");

            valorActual = ladoB;
        }

        return cadena.toString().trim();
    }

    public void devolverFichas(BolsaDeFichas bolsa) {
        for (Ficha ficha : cadenaDeFichas) {
            bolsa.recibirFicha(ficha);
        }

        cadenaDeFichas.clear();
        valorExtremoIzq = null;
        valorExtremoDer = null;
    }


}