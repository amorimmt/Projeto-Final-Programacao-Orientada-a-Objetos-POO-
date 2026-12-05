package app;

import servico.Conta;
import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
        try (Scanner teclado = new Scanner(System.in)) {
            System.out.println("1 - Demonstração");
            System.out.println("2 - Menu");
            System.out.print("Escolha: ");
            String opcao = teclado.nextLine().trim();

            if (opcao.equals("1")) {
                new Demonstracao().executar();
            } else if (opcao.equals("2")) {
                Conta conta = new Conta();
                new Menu(conta).executar();
            } else {
                System.out.println("Opção inválida.");
            }
        }
    }
    
}
