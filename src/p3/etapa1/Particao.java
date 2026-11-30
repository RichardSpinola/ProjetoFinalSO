package p3.etapa1;

public class Particao {
    private final int inicio;
    private int tamanho;
    private String pidProcesso; // null = particao livre

    public Particao(int inicio, int tamanho, String pidProcesso) {
        this.inicio = inicio;
        this.tamanho = tamanho;
        this.pidProcesso = pidProcesso;
    }

    public int getInicio() {
        return inicio;
    }

    // ultimo byte ocupado pela particao (inclusivo)
    public int getFim() {
        return inicio + tamanho - 1;
    }

    public int getTamanho() {
        return tamanho;
    }

    public void setTamanho(int tamanho) {
        this.tamanho = tamanho;
    }

    public String getPidProcesso() {
        return pidProcesso;
    }

    public void setPidProcesso(String pidProcesso) {
        this.pidProcesso = pidProcesso;
    }

    public boolean isLivre() {
        return pidProcesso == null;
    }
}