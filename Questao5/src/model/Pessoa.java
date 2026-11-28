package model;

public class Pessoa {

    public static final int IDADE_MINIMA = 0;
    public static final int IDADE_MAXIMA = 150;

    private final String nome;
    private int idade;

    public Pessoa(String nome, int idade) throws IdadeInvalidaException {
        this.nome = nome;
        setIdade(idade);
    }

    public void setIdade(int idade) throws IdadeInvalidaException {
        if (idade < IDADE_MINIMA || idade > IDADE_MAXIMA) {
            throw new IdadeInvalidaException(idade);
        }
        this.idade = idade;
    }

    public String getNome() {
        return nome;
    }

    public int getIdade() {
        return idade;
    }

    @Override
    public String toString() {
        return nome + " (" + idade + " anos)";
    }
}
