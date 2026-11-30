package p3.etapa2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TabelaPaginas {
    private final String pid;
    private final List<EntradaTabelaPaginas> entradas;

    public TabelaPaginas(String pid) {
        this.pid = pid;
        this.entradas = new ArrayList<>();
    }

    public String getPid() {
        return pid;
    }

    public void adicionarEntrada(EntradaTabelaPaginas entrada) {
        entradas.add(entrada);
    }

    public EntradaTabelaPaginas getEntrada(int numeroPagina) {
        if (numeroPagina < 0 || numeroPagina >= entradas.size()) {
            return null;
        }
        return entradas.get(numeroPagina);
    }

    public List<EntradaTabelaPaginas> getEntradas() {
        return Collections.unmodifiableList(entradas);
    }

    public int getQuantidadePaginas() {
        return entradas.size();
    }
}