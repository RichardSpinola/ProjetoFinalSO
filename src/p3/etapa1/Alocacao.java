package p3.etapa1;

import java.util.List;

public abstract class Alocacao {
    private final String nome;

    public Alocacao(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public abstract Particao escolherParticao(List<Particao> particoes, int tamanhoSolicitado);
}