package model;

public class IdadeInvalidaException extends Exception {

    private final int idade;

    public IdadeInvalidaException(int idade) {
        super("Idade inválida: " + idade + ". A idade deve estar entre "
                + Pessoa.IDADE_MINIMA + " e " + Pessoa.IDADE_MAXIMA + ".");
        this.idade = idade;
    }

    public int getIdade() {
        return idade;
    }
}
