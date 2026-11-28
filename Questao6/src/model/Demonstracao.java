package model;

public class Demonstracao {

    private final Calculadora calculadora;

    public Demonstracao(Calculadora calculadora) {
        this.calculadora = calculadora;
    }

    public void executar() {
        cenarioConversaoInvalida();
        cenarioDivisaoPorZero();
        cenarioSemErro();
    }

    private void cenarioConversaoInvalida() {
        System.out.println("=== Cenário 1: converter(\"abc\") ===");
        try {
            calculadora.converter("abc");
        } catch (ErroProcessamento e) {
            mostrarCausa(e);
        }
        System.out.println();
    }

    private void cenarioDivisaoPorZero() {
        System.out.println("=== Cenário 2: dividir(\"10\", \"0\") ===");
        try {
            calculadora.dividir("10", "0");
        } catch (ErroProcessamento e) {
            mostrarCausa(e);
        }
        System.out.println();
    }

    private void cenarioSemErro() {
        System.out.println("=== Cenário 3: dividir(\"10\", \"2\") ===");
        try {
            System.out.println("Resultado: " + calculadora.dividir("10", "2"));
        } catch (ErroProcessamento e) {
            mostrarCausa(e);
        }
    }

    private void mostrarCausa(ErroProcessamento e) {

        System.out.println("Exceção capturada: " + e.getClass().getSimpleName());
        System.out.println("  getMessage(): " + e.getMessage());

        Throwable causa = e.getCause();
        if (causa != null) {
            System.out.println("Causa original:   " + causa.getClass().getSimpleName());
            System.out.println("  getMessage(): " + causa.getMessage());

            if (causa instanceof NumberFormatException) {
                System.out.println("  -> A causa é um NumberFormatException (texto não numérico).");
            } else if (causa instanceof ArithmeticException) {
                System.out.println("  -> A causa é um ArithmeticException (divisão por zero).");
            }
        }

        System.out.println("Cadeia completa:");
        Throwable atual = e;
        int nivel = 0;
        while (atual != null) {
            System.out.println("  " + nivel + ". " + atual.getClass().getName() + ": " + atual.getMessage());
            atual = atual.getCause();
            nivel++;
        }
    }
}
