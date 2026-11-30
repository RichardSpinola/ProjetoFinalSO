package p3.etapa1;

import java.util.List;

public class WorstFit extends Alocacao {

    public WorstFit() {
        super("Worst-Fit");
    }

    @Override
    public Particao escolherParticao(List<Particao> particoes, int tamanhoSolicitado) {
        Particao escolhida = null;
        for (Particao p : particoes) {
            if (p.isLivre() && p.getTamanho() >= tamanhoSolicitado) {
                if (escolhida == null || p.getTamanho() > escolhida.getTamanho()) {
                    escolhida = p;
                }
            }
        }
        return escolhida;
    }
}