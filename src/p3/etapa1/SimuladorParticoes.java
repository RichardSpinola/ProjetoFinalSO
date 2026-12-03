package p3.etapa1;

import java.util.ArrayList;
import java.util.List;

public class SimuladorParticoes {
    private int tamanhoMemoriaTotal;
    private Alocacao estrategia;
    private List<Particao> particoes;

    public SimuladorParticoes(int tamanhoMemoriaTotal, Alocacao estrategia) {
        if (tamanhoMemoriaTotal <= 0) {
            System.out.println("Tamanho da memória deve ser maior do que 0");
        }
        this.tamanhoMemoriaTotal = tamanhoMemoriaTotal;
        this.estrategia = estrategia;
        this.particoes = new ArrayList<>();
        this.particoes.add(new Particao(0, tamanhoMemoriaTotal, null));
    }

    public boolean alocar(String pid, int tamanhoSolicitado) {
        System.out.println(
                "Alocação de processo: " + pid + " (" + tamanhoSolicitado + " bytes) [" + estrategia.getNome() + "]");

        if (tamanhoSolicitado <= 0) {
            System.out.println("O tamanho solicitado deve ser positivo");
            exibirMapaMemoria();
            return false;
        }

        if (processoJaExiste(pid)) {
            System.out.println("O processo: " + pid + ", ja está alocado na memória, digite uma nova");
            exibirMapaMemoria();
            return false;
        }

        Particao escolhida = estrategia.escolherParticao(particoes, tamanhoSolicitado);

        if (escolhida == null) {
            int memoriaLivreTotal = calcularMemoriaLivreTotal();
            if (memoriaLivreTotal >= tamanhoSolicitado) {
                System.out.println("Falha de fragmentação externa. \nNão há bloco próximo de "
                        + tamanhoSolicitado + " bytes para " + pid
                        + ", mas existem: " + memoriaLivreTotal + " bytes livres no total");
            } else {
                System.out.println("Falha de memória suficiente. \nSolicitado: "
                        + tamanhoSolicitado + " bytes | Total livre: " + memoriaLivreTotal + " bytes");
            }
            exibirMapaMemoria();
            return false;
        }

        int indice = particoes.indexOf(escolhida);
        int sobra = escolhida.getTamanho() - tamanhoSolicitado;

        escolhida.setPidProcesso(pid);
        escolhida.setTamanho(tamanhoSolicitado);

        if (sobra > 0) {
            Particao restanteLivre = new Particao(
                    escolhida.getInicio() + tamanhoSolicitado, sobra, null);
            particoes.add(indice + 1, restanteLivre);
        }

        System.out.println("Processo: " + pid + ", alocado em: ["
                + escolhida.getInicio() + ".." + escolhida.getFim() + "] (" + tamanhoSolicitado + " bytes)");
        exibirMapaMemoria();
        return true;
    }

    public boolean liberar(String pid) {
        System.out.println("Liberar processo: " + pid);
        boolean encontro = false;

        for (Particao p : particoes) {
            if (pid.equals(p.getPidProcesso())) {
                p.setPidProcesso(null);
                encontro = true;
            }
        }

        if (!encontro) {
            System.out.println("Processo: " + pid + ", não encontrado na memória");
            exibirMapaMemoria();
            return false;
        }

        coalescerParticoesLivres();
        System.out.println("Processo: " + pid + " liberado");
        exibirMapaMemoria();
        return true;
    }

    private void coalescerParticoesLivres() {
        for (int i = 0; i < particoes.size() - 1; i++) {
            Particao atual = particoes.get(i);
            Particao proxima = particoes.get(i + 1);

            if (atual.isLivre() && proxima.isLivre()) {
                atual.setTamanho(atual.getTamanho() + proxima.getTamanho());
                particoes.remove(i + 1);
                i--;
            }
        }
    }

    public void exibirMapaMemoria() {
        System.out.println("\n============ MAPA DA MEMÓRIA (Total: " + tamanhoMemoriaTotal + " bytes) ============");
        for (int i = 0; i < particoes.size(); i++) {
            Particao p = particoes.get(i);
            String status = p.isLivre() ? "LIVRE" : "OCUPADO (" + p.getPidProcesso() + ")";
            System.out.printf("Partição %d: [%d..%d] | Tamanho: %d bytes | %s%n",
                    i, p.getInicio(), p.getFim(), p.getTamanho(), status);
        }
        System.out.println("Memória livre total: " + calcularMemoriaLivreTotal() + " bytes");
    }

    private boolean processoJaExiste(String pid) {
        if (pid == null) {
            return false;
        }
        for (Particao p : particoes) {
            if (pid.equals(p.getPidProcesso())) {
                return true;
            }
        }
        return false;
    }

    private int calcularMemoriaLivreTotal() {
        int totalLivre = 0;
        for (Particao p : particoes) {
            if (p.isLivre()) {
                totalLivre += p.getTamanho();
            }
        }
        return totalLivre;
    }
}