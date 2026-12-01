package p2;

import java.util.InputMismatchException;
import java.util.Scanner;

// Menu interativo para executar os cenários da P2
public class App {
    public static void main(String[] args) {
        P2Filosofos backend = new P2Filosofos();
        Scanner sc = new Scanner(System.in);
        int numOpc;
        boolean sair = false;

        do {
            System.out.println("\n==========================================");
            System.out.println("  P2 - SINCRONISMO E DEADLOCK (FILÓSOFOS) ");
            System.out.println("==========================================");
            System.out.println("1 - Cenário com Falha: Condição de Corrida");
            System.out.println("2 - Cenário com Falha: Deadlock + Watchdog");
            System.out.println("3 - Cenário Corrigido: Mutex + Semáforo Garçom");
            System.out.println("4 - Sair");
            System.out.print("Escolha uma opção: ");

            try {
                numOpc = sc.nextInt();

                switch (numOpc) {
                    case 1:
                        backend.rodarCorrida();
                        System.out.println("==========================================");
                        break;
                    case 2:
                        backend.rodarDeadlock();
                        System.out.println("==========================================");
                        break;
                    case 3:
                        backend.rodarCorrigido();
                        System.out.println("==========================================");
                        break;
                    case 4:
                        sair = true;
                        System.out.println("Finalizando programa...");
                        break;
                    default:
                        System.out.println("Selecione uma opção válida!");
                        System.out.println("==========================================");
                        break;
                }
            } catch (InputMismatchException e) {
                System.out.println("Você digitou uma letra! Digite apenas números de 1 a 4.");
                sc.nextLine(); // Limpa a entrada inválida do Scanner para não dar loop infinito
            }

        } while (!sair);
        sc.close();
    }
}