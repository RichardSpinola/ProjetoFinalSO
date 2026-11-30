package p3.etapa1;

import java.util.List;

public class FirstFit extends Alocacao {

    public FirstFit() {
        super("First-Fit");
    }

    @Override
    public Particao escolherParticao(List<Particao> particoes, int tamanhoSolicitado) {
        for (Particao p : particoes) {
            if (p.isLivre() && p.getTamanho() >= tamanhoSolicitado) {
                return p;
            }
        }
        return null;
    }
}