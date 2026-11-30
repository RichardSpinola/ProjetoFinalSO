package p3.etapa2;

public class EntradaTabelaPaginas {
    private final int numeroPagina;
    private int numeroFrame;
    private boolean valido;
    private boolean dirty;

    public EntradaTabelaPaginas(int numeroPagina, int numeroFrame, boolean valido) {
        this.numeroPagina = numeroPagina;
        this.numeroFrame = numeroFrame;
        this.valido = valido;
        this.dirty = false;
    }

    public int getNumeroPagina() {
        return numeroPagina;
    }

    public int getNumeroFrame() {
        return numeroFrame;
    }

    public void setNumeroFrame(int numeroFrame) {
        this.numeroFrame = numeroFrame;
    }

    public boolean isValido() {
        return valido;
    }

    public void setValido(boolean valido) {
        this.valido = valido;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }
}