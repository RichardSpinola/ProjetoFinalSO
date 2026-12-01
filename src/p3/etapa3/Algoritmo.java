package p3.etapa3;

import java.util.ArrayList;
import java.util.List;

abstract class Algoritmo {
    protected int[] frames;
    protected boolean[] modificada;
    protected int acessos, faults, swapOuts;
    protected int tempo = 0;
    protected int[] sequencia;
    protected int posicao;

    private final List<int[]> historico = new ArrayList<>();
    private final List<Boolean> historicoFault = new ArrayList<>();
    private final List<String> historicoRef = new ArrayList<>();

    Algoritmo(int numFrames) {
        if (numFrames <= 0) {
            throw new IllegalArgumentException("numFrames deve ser maior que zero");
        }
        frames = new int[numFrames];
        modificada = new boolean[numFrames];
        for (int i = 0; i < numFrames; i++) {
            frames[i] = -1;
        }
    }

    abstract String nome();

    abstract int escolherVitima();

    protected void aoCarregar(int frame) {
    }

    protected void aoAcessar(int frame) {
    }

    private int procurar(int pagina) {
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == pagina)
                return i;
        }
        return -1;
    }

    private int procurarVazio() {
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == -1)
                return i;
        }
        return -1;
    }

    void acessar(int pagina, boolean escrita, boolean verbose) {
        acessos++;
        tempo++;
        int f = procurar(pagina);
        boolean fault = (f == -1);

        if (fault) {
            faults++;
            f = procurarVazio();
            if (f == -1) {
                f = escolherVitima();
                if (verbose) {
                    System.out.println("PAGE FAULT na página " + pagina
                            + " -> vítima: página " + frames[f] + " (frame " + f + ")");
                }
                if (modificada[f]) {
                    swapOuts++;
                    if (verbose) {
                        System.out.println("SWAP-OUT: página " + frames[f] + " gravada no disco");
                    }
                }
            } else if (verbose) {
                System.out.println("PAGE FAULT na página " + pagina + " -> frame " + f + " livre");
            }
            if (verbose) {
                System.out.println("SWAP-IN: página " + pagina + " carregada no frame " + f);
                System.out.println("==================================================================");
            }
            frames[f] = pagina;
            modificada[f] = false;
            aoCarregar(f);
        }

        if (escrita) {
            modificada[f] = true;
        }
        aoAcessar(f);

        historico.add(frames.clone());
        historicoFault.add(fault);
        historicoRef.add(pagina + (escrita ? "W" : ""));
    }

    void executar(String[] refs, boolean verbose) {
        sequencia = new int[refs.length];
        boolean[] escritas = new boolean[refs.length];
        for (int i = 0; i < refs.length; i++) {
            String ref = refs[i].trim();
            escritas[i] = ref.endsWith("W") || ref.endsWith("w");
            String numStr = escritas[i] ? ref.substring(0, ref.length() - 1) : ref;
            sequencia[i] = Integer.parseInt(numStr);
        }

        if (verbose) {
            System.out.println("\n=============== " + nome() + " com " + frames.length + " frames ===============");
        }
        for (posicao = 0; posicao < sequencia.length; posicao++) {
            if (verbose) {
                System.out.println("Acesso à página " + refs[posicao]);
            }
            acessar(sequencia[posicao], escritas[posicao], verbose);
        }
    }

    void imprimirTabela() {
        System.out.println("[" + nome() + " - " + frames.length + " frames]");
        System.out.print("Ref:     ");
        for (String r : historicoRef)
            System.out.printf("%-3s", r);
        System.out.println();

        for (int f = 0; f < frames.length; f++) {
            System.out.print("Frame " + f + ": ");
            for (int[] snap : historico) {
                System.out.printf("%-3s", snap[f] == -1 ? "-" : String.valueOf(snap[f]));
            }
            System.out.println();
        }

        System.out.print("Fault:   ");
        for (boolean b : historicoFault)
            System.out.printf("%-3s", b ? "F" : ".");
        System.out.println();
    }

    void imprimirResumo() {
        double taxa = acessos == 0 ? 0.0 : (100.0 * faults / acessos);
        System.out.printf("%-6s (%d frames): acessos=%d, page faults=%d, taxa=%.1f%%, swap-outs=%d%n",
                nome(), frames.length, acessos, faults, taxa, swapOuts);
    }
}