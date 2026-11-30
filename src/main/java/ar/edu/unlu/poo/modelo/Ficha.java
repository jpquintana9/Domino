package ar.edu.unlu.poo.modelo;

public class Ficha {
    private Valor ladoA;
    private Valor ladoB;

    public Ficha(Valor ladoA, Valor ladoB){
        this.ladoA = ladoA;
        this.ladoB = ladoB;
    }
    @Override

    public String toString() {
        return "[" + ladoA + " | " + ladoB + "]";
    }

    public boolean esDoble(){
        return ladoA==ladoB;
    }

    public int getValor(){
        return ladoA.ordinal() + ladoB.ordinal();
    }

    public Valor getLadoA() {
        return ladoA;
    }

    public Valor getLadoB() {
        return ladoB;
    }
}
