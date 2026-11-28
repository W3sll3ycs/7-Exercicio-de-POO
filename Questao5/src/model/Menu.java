package model;

import java.util.Scanner;

public class Menu {

    private final Scanner entrada = new Scanner(System.in);

    public void executar() {
        System.out.println("=== Cadastro de pessoas ===");

        while (true) {
            System.out.print("\nNome (ou 'sair'): ");
            if (!entrada.hasNextLine()) return;
            String nome = entrada.nextLine().trim();

            if (nome.equalsIgnoreCase("sair")) {
                System.out.println("Encerrando...");
                return;
            }
            if (nome.isEmpty()) {
                System.out.println("O nome não pode ser vazio.");
                continue;
            }

            System.out.print("Idade: ");
            if (!entrada.hasNextLine()) return;
            String linha = entrada.nextLine().trim();

            try {
                int idade = Integer.parseInt(linha);
                Pessoa pessoa = new Pessoa(nome, idade);
                System.out.println("Pessoa cadastrada: " + pessoa);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite a idade como um número inteiro.");
            } catch (IdadeInvalidaException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }
}
