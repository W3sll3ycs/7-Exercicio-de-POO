package model;

public class ErroProcessamento extends Exception {

    public ErroProcessamento(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
