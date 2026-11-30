package p3.etapa2;

import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("============ SIMULADOR DE PAGINAÇÃO E TABELA DE PÁGINAS ============");
            int numFrames = lerInteiroPositivo(scanner, "Número de frames da memória física: ");
            int numPaginasVirtuais = lerInteiroPositivo(scanner, "Número de páginas da memória virtual: ");
            int tamanhoPagina = lerInteiroPositivo(scanner, "Tamanho da página / frame (em bytes): ");

            int memoriaFisicaBytes = numFrames * tamanhoPagina;
            int memoriaVirtualBytes = numPaginasVirtuais * tamanhoPagina;

            System.out.printf("Memória Física: %d frames x %d bytes = %d bytes%n", numFrames, tamanhoPagina, memoriaFisicaBytes);
            System.out.printf("Memória Virtual: %d paginas x %d bytes = %d bytes%n", numPaginasVirtuais, tamanhoPagina, memoriaVirtualBytes);

            SimuladorPaginacao simulador = new SimuladorPaginacao(numFrames, numPaginasVirtuais, tamanhoPagina);
            simulador.exibirMapaFrames();

            boolean executando = true;
            while (executando) {
                System.out.println("\nEscolha uma acao:");
                System.out.println("1 - Alocar processo (PID e tamanho em bytes)");
                System.out.println("2 - Liberar processo (PID)");
                System.out.println("3 - Exibir tabela de páginas de um processo");
                System.out.println("4 - Exibir todas as tabelas e mapa de frames");
                System.out.println("5 - Traduzir endereco virtual para físico");
                System.out.println("6 - Repetir roteiro da Etapa 1 (sem fragmentacao externa)");
                System.out.println("0 - Sair");
                System.out.println("============================================================");
                int opcao = lerInteiro(scanner, "Opção: ");

                switch (opcao) {
                    case 1: {
                        String pidAlocar = lerTextoObrigatorio(scanner, "PID do processo (ex: P1): ");
                        int tamanho = lerInteiroPositivo(scanner, "Tamanho solicitado (em bytes): ");
                        simulador.alocar(pidAlocar, tamanho);
                        System.out.println("============================================================");
                        break;
                    }
                    case 2: {
                        String pidLiberar = lerTextoObrigatorio(scanner, "PID do processo a liberar: ");
                        simulador.liberar(pidLiberar);
                        System.out.println("============================================================");
                        break;
                    }
                    case 3: {
                        String pidTabela = lerTextoObrigatorio(scanner, "PID do processo: ");
                        simulador.exibirTabelaPaginas(pidTabela);
                        System.out.println("============================================================");
                        break;
                    }
                    case 4: {
                        simulador.exibirTodasTabelas();
                        simulador.exibirMapaFrames();
                        System.out.println("============================================================");
                        break;
                    }
                    case 5: {
                        String pidTraduzir = lerTextoObrigatorio(scanner, "PID do processo: ");
                        int enderecoVirtual = lerInteiroNaoNegativo(scanner, "Endereco virtual (em bytes): ");
                        boolean escrita = lerOperacaoEscrita(scanner);
                        simulador.traduzirEndereco(pidTraduzir, enderecoVirtual, escrita);
                        System.out.println("============================================================");
                        break;
                    }
                    case 6: {
                        executarRoteiroSemFragmentacaoExterna(numFrames, numPaginasVirtuais, tamanhoPagina);
                        System.out.println("============================================================");
                        break;
                    }
                    case 0: {
                        executando = false;
                        break;
                    }
                    default: {
                        System.out.println("Opcao invalida.");
                        System.out.println("============================================================");
                        break;
                    }
                }
            }
        }
    }

    private static boolean lerOperacaoEscrita(Scanner scanner) {
        while (true) {
            System.out.print("Tipo de acesso (1 - Leitura | 2 - Escrita): ");
            String entrada = scanner.nextLine().trim();
            if ("1".equals(entrada)) {
                return false;
            }
            if ("2".equals(entrada)) {
                return true;
            }
            System.out.println("Opção inválida. Digite 1 para Leitura ou 2 para Escrita");
        }
    }

    private static String lerTextoObrigatorio(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String entrada = scanner.nextLine().trim();
            if (!entrada.isEmpty()) {
                return entrada;
            }
            System.out.println("Valor vazio. Digite um valor válido");
        }
    }

    private static int lerInteiro(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Digite um valor válido");
            }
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

    private static int lerInteiroNaoNegativo(Scanner scanner, String prompt) {
        while (true) {
            int valor = lerInteiro(scanner, prompt);
            if (valor >= 0) {
                return valor;
            }
            System.out.println("O valor não pode ser negativo");
        }
    }

    private static void executarRoteiroSemFragmentacaoExterna(int numFrames, int numPaginasVirtuais, int tamanhoPagina) {
        System.out.println("\n============ ROTEIRO AUTOMÁTICO ============");
        int memoriaTotal = numFrames * tamanhoPagina;
        SimuladorPaginacao sim = new SimuladorPaginacao(numFrames, numPaginasVirtuais, tamanhoPagina);

        int p1 = Math.max(1, (int) (memoriaTotal * 0.30));
        int p2 = Math.max(1, (int) (memoriaTotal * 0.40));
        int p3 = Math.max(1, (int) (memoriaTotal * 0.30));
        int p4 = Math.max(1, (int) (memoriaTotal * 0.50));

        sim.alocar("P1", p1);
        sim.alocar("P2", p2);
        sim.alocar("P3", p3);
        sim.liberar("P1");
        sim.liberar("P3");

        System.out.println("\nAgora P1 e P3 deixaram frames livres separados antes e depois de P2");
        System.out.println("Na Etapa 1, P4 (50%) falhava por falta de bloco contiguo. Com paginação, P4 ocupa frames nao contiguos:");
        sim.alocar("P4", p4);
        sim.traduzirEndereco("P4", tamanhoPagina + 4, true);
    }
}