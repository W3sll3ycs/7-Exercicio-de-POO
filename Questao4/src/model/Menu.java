package model;

import java.util.Scanner;

public class Menu {

    private final ArmazenadorNumeros armazenador;
    private final Scanner entrada;

    public Menu(ArmazenadorNumeros armazenador) {
        this.armazenador = armazenador;
        this.entrada = new Scanner(System.in);
    }

    public void executar() {
        lerNumeros();
        if (armazenador.estaCheio()) {
            consultarIndices();
        }
    }

    private void lerNumeros() {
        int total = armazenador.tamanho();
        System.out.println("=== Leitura de " + total + " números ===");

        int lidos = 0;
        while (lidos < total) {
            System.out.print("Digite o número " + (lidos + 1) + " de " + total + ": ");

            if (!entrada.hasNextLine()) return;
            String linha = entrada.nextLine().trim();

            try {
                armazenador.adicionar(Integer.parseInt(linha));
                lidos++;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite um número inteiro.");
            }
        }
    }

    private void consultarIndices() {
        System.out.println("\n=== Acesso ao array ===");

        while (true) {
            System.out.print("Índice a acessar (0 a " + (armazenador.tamanho() - 1) + ") ou 'sair': ");

            if (!entrada.hasNextLine()) return;
            String linha = entrada.nextLine().trim();

            if (linha.equalsIgnoreCase("sair")) {
                System.out.println("Encerrando...");
                return;
            }

            try {
                int indice = Integer.parseInt(linha);
                System.out.println("numeros[" + indice + "] = " + armazenador.acessar(indice));
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite um número inteiro ou 'sair'.");
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("Índice inválido! " + e.getMessage());
            }
        }
    }
}