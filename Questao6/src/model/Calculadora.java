package model;

public class Calculadora {

    public int converter(String texto) throws ErroProcessamento {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ErroProcessamento(
                    "Não foi possível converter \"" + texto + "\" para inteiro.", e);
        }
    }

    public int dividir(String a, String b) throws ErroProcessamento {
        int dividendo = converter(a);
        int divisor = converter(b);

        try {
            return dividendo / divisor;
        } catch (ArithmeticException e) {
            throw new ErroProcessamento(
                    "Falha ao dividir " + dividendo + " por " + divisor + ".", e);
        }
    }
}
