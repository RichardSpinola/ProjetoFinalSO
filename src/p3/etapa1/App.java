package p3.etapa1;

import java.util.List;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("============ SIMULADOR DE PARTÇÕES VARIÁVEIS ============");
        int numFrames = lerInteiroPositivo(scanner, "Número de frames da memória física: ");
        int numPaginasVirtuais = lerInteiroPositivo(scanner, "Número de páginas da memória virtual: ");
        int tamanhoPagina = lerInteiroPositivo(scanner, "Tamanho da página / frame (em bytes): ");

        System.out.println("============================================================");

        int memoriaFisicaBytes = numFrames * tamanhoPagina;
        int memoriaVirtualBytes = numPaginasVirtuais * tamanhoPagina;

        System.out.printf("Memória Física: %d frames x %d bytes = %d bytes%n", numFrames, tamanhoPagina, memoriaFisicaBytes);
        System.out.printf("Memória Virtual: %d páginas x %d bytes = %d bytes%n", numPaginasVirtuais, tamanhoPagina, memoriaVirtualBytes);
        System.out.println("============================================================");

        Alocacao estrategia = lerEstrategia(scanner);
        SimuladorParticoes simulador = new SimuladorParticoes(memoriaFisicaBytes, estrategia);
        simulador.exibirMapaMemoria();

        boolean executando = true;

        while (executando) {
            System.out.println("\nEscolha uma das opções abaixo:");
            System.out.println("1 - Alocar processo (PID e tamanho em bytes)");
            System.out.println("2 - Liberar processo (PID)");
            System.out.println("3 - Mostrar mapa atual da memória");
            System.out.println("4 - Trocar estrategia (First-Fit / Best-Fit / Worst-Fit)");
            System.out.println("5 - Executar roteiro de teste de fragmentacao externa");
            System.out.println("0 - Sair");
            System.out.println("============================================================");

            int opcao = lerInteiro(scanner, "Opção: ");
            switch (opcao) {
                case 1:
                    System.out.print("PID do processo (ex: P1): ");
                    String pidAlocar = scanner.next();
                    int tamanho = lerInteiroPositivo(scanner, "Tamanho solicitado (em bytes): ");
                    simulador.alocar(pidAlocar, tamanho);
                    System.out.println("============================================================");
                    break;

                case 2:
                    System.out.print("PID do processo a liberar: ");
                    String pidLiberar = scanner.next();
                    simulador.liberar(pidLiberar);
                    System.out.println("============================================================");
                    break;

                case 3:
                    simulador.exibirMapaMemoria();
                    System.out.println("============================================================");
                    break;

                case 4:
                    estrategia = lerEstrategia(scanner);
                    simulador = new SimuladorParticoes(memoriaFisicaBytes, estrategia);
                    System.out.println("Simulador reiniciado com estrategia " + estrategia.getNome());
                    simulador.exibirMapaMemoria();
                    System.out.println("============================================================");
                    break;

                case 5:
                    executarRoteiroFragmentacaoExterna(memoriaFisicaBytes);
                    System.out.println("============================================================");
                    break;

                case 0:
                    executando = false;
                    break;

                default:
                    System.out.println("Opção inválida.");
                    System.out.println("============================================================");
                    break;
            }
        }

        scanner.close();
    }

    private static Alocacao lerEstrategia(Scanner scanner) {
        while (true) {
            System.out.println("\nEstrategia de alocação:");
            System.out.println("1 - First-Fit");
            System.out.println("2 - Best-Fit");
            System.out.println("3 - Worst-Fit");
            int escolha = lerInteiro(scanner, "Escolha: ");
            switch (escolha) {
                case 1:
                    return new FirstFit();
                case 2:
                    return new BestFit();
                case 3:
                    return new WorstFit();
                default:
                    System.out.println("Escolha invalida.");
                    break;
            }
        }
    }

    private static int lerInteiro(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }
            System.out.println("Entrada inválida. Digite um número inteiro");
            scanner.next();
        }
    }

    private static int lerInteiroPositivo(Scanner scanner, String prompt) {
        while (true) {
            int valor = lerInteiro(scanner, prompt);
            if (valor > 0) {
                return valor;
            }
            System.out.println("O valor deve ser maior que zero");
        }
    }

    private static void executarRoteiroFragmentacaoExterna(int memoriaTotal) {
        System.out.println("\n=== ROTEIRO AUTOMÁTICO: DEMONSTRAÇÃO DE FRAGMENTAÇÃO EXTERNA ===");
        List<Alocacao> estrategias = List.of(
                new FirstFit(),
                new BestFit(),
                new WorstFit());

        for (Alocacao est : estrategias) {
            SimuladorParticoes sim = new SimuladorParticoes(memoriaTotal, est);
            int p1 = Math.max(1, (int) (memoriaTotal * 0.30));
            int p2 = Math.max(1, (int) (memoriaTotal * 0.40));
            int p3 = Math.max(1, (int) (memoriaTotal * 0.30));
            int p4 = Math.max(1, (int) (memoriaTotal * 0.50));

            sim.alocar("P1", p1);
            sim.alocar("P2", p2);
            sim.alocar("P3", p3);
            sim.liberar("P1");
            sim.liberar("P3");
            sim.alocar("P4", p4);
        }
    }
}