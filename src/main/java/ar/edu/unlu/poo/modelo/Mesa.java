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

        for (Ficha ficha : cadenaDeFichas) {
            cadena.append(ficha).append(" ");
        }

        return cadena.toString().trim();
    }

}