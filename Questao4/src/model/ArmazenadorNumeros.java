package model;

public class ArmazenadorNumeros {

    private final int[] numeros;
    private int quantidade;

    public ArmazenadorNumeros(int tamanho) {
        this.numeros = new int[tamanho];
        this.quantidade = 0;
    }

    public void adicionar(int numero) {
        if (estaCheio()) {
            throw new IllegalStateException("O array já está cheio.");
        }
        numeros[quantidade++] = numero;
    }

    public boolean estaCheio() {
        return quantidade == numeros.length;
    }

    public int tamanho() {
        return numeros.length;
    }

    public int acessar(int indice) {
        if (indice < 0 || indice >= quantidade) {
            throw new ArrayIndexOutOfBoundsException(
                    "Índice " + indice + " fora dos limites (válidos: 0 a " + (quantidade - 1) + ").");
        }
        return numeros[indice];
    }
}
