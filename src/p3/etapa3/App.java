package p3.etapa3;

public class App {

    static int[] rodar(String titulo, String[] refs, int numFrames, boolean verbose) {
        Algoritmo[] algs = {
                new SimuladorPaginas.FIFO(numFrames),
                new SimuladorPaginas.LRU(numFrames),
                new SimuladorPaginas.Otimo(numFrames)
        };
        int[] faults = new int[algs.length];

        for (Algoritmo a : algs) {
            a.executar(refs, verbose);
        }

        System.out.println("\n=============== " + titulo + " - " + numFrames + " frames ===============");
        for (Algoritmo a : algs) {
            a.imprimirTabela();
            System.out.println();
        }
        for (int i = 0; i < algs.length; i++) {
            algs[i].imprimirResumo();
            faults[i] = algs[i].faults;
        }
        return faults;
    }

    public static void main(String[] args) {
        // Sequência do exercício 4.3.3
        String[] seq = { "7", "0", "1", "2", "0", "3", "0", "4", "2", "3", "0", "3", "2", "1", "2", "0", "1", "7", "0", "1" };

        // Parte 1: resultado do exercício (3 frames) e teste com 4 frames
        int[] r3 = rodar("Exercício 4.3.3", seq, 3, false);
        int[] r4 = rodar("Exercício 4.3.3", seq, 4, false);

        // Parte 2: demonstração de swap-in / swap-out
        String[] seqComEscritas = { "7W", "0", "1", "2", "0W", "3", "0", "4", "2", "3", "0", "3", "2", "1", "2", "0", "1", "7", "0", "1" };
        Algoritmo demo = new SimuladorPaginas.LRU(3);
        demo.executar(seqComEscritas, true);
        System.out.println();
        demo.imprimirResumo();

        // Parte 3: Anomalia de Belady
        String[] belady = { "1", "2", "3", "4", "1", "2", "5", "1", "2", "3", "4", "5" };
        int[] b3 = rodar("Sequência clássica de Belady", belady, 3, false);
        int[] b4 = rodar("Sequência clássica de Belady", belady, 4, false);

        System.out.println("\n=============== Discussão: Anomalia de Belady (FIFO) ===============");
        System.out.println("Sequência 4.3.3 : FIFO " + r3[0] + " faults (3 frames) -> " + r4[0] + " faults (4 frames)" + (r4[0] > r3[0] ? "  => com anomalia" : "  => sem anomalia"));
        System.out.println("Sequência Belady: FIFO " + b3[0] + " faults (3 frames) -> " + b4[0] + " faults (4 frames)" + (b4[0] > b3[0] ? "  => com anomalia" : "  => sem anomalia"));
        System.out.println("LRU e Ótimo são algoritmos de pilha: mais frames nunca aumenta os faults");
    }
}