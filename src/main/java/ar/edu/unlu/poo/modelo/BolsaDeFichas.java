package ar.edu.unlu.poo.modelo;

import java.util.ArrayList;
import java.util.Collections;

public class BolsaDeFichas {
    private ArrayList<Ficha> fichas;

    public BolsaDeFichas(){
        this.fichas = new ArrayList<>();
        this.crearFichasYAgregarlas();
    }

    private void crearFichasYAgregarlas(){
        Valor[] valores = Valor.values();

        for(int i=0; i<valores.length; i++){
            for(int j=i; j<valores.length; j++){
                Ficha ficha = new Ficha(valores[i], valores[j]);
                fichas.add(ficha);
            }
        }
    }

    public void recibirFicha(Ficha ficha) {
        fichas.add(ficha);
    }

    public void mezclarFichas(){
        Collections.shuffle(this.fichas);
    }

    public Ficha darFicha(){
        if(estaVacia()){
            return null;
        }
        Ficha fichaARetornar = fichas.get(0);
        fichas.remove(0);
        return fichaARetornar;
    }

    public int getCantidadFichas(){
        return fichas.size();
    }

    public boolean estaVacia(){
        return 0==this.getCantidadFichas();
    }

}
