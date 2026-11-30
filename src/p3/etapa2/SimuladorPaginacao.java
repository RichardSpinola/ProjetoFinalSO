package p3.etapa2;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SimuladorPaginacao {
    private final int numFrames;
    private final int numPaginasVirtuais;
    private final int tamanhoPagina;
    private final String[] frames;
    private final Map<String, TabelaPaginas> tabelasPorProcesso;

    public SimuladorPaginacao(int numFrames, int numPaginasVirtuais, int tamanhoPagina) {
        if (numFrames <= 0 || numPaginasVirtuais <= 0 || tamanhoPagina <= 0) {
            System.out.println("Frames, páginas e tamanho devem ser maiores que zero");
        }
        this.numFrames = numFrames;
        this.numPaginasVirtuais = numPaginasVirtuais;
        this.tamanhoPagina = tamanhoPagina;
        this.frames = new String[numFrames];
        this.tabelasPorProcesso = new LinkedHashMap<>();
    }

    public boolean alocar(String pid, int tamanhoSolicitadoBytes) {
        System.out.println("Alocar processo: " + pid + " (" + tamanhoSolicitadoBytes + " bytes)");

        if (tamanhoSolicitadoBytes <= 0) {
            System.out.println("O tamanho solicitado deve ser positivo");
            return false;
        }

        if (tabelasPorProcesso.containsKey(pid)) {
            System.out.println("O processo: " + pid + ", ja está alocado na memória, digite uma nova");
            return false;
        }

        int paginasNecessarias = (int) Math.ceil((double) tamanhoSolicitadoBytes / tamanhoPagina);

        if (paginasNecessarias > numPaginasVirtuais) {
            System.out.printf("%s precisa de %d páginas, mas o espaco virtual máximo é %d.%n",
                    pid, paginasNecessarias, numPaginasVirtuais);
            return false;
        }

        List<Integer> framesLivres = buscarFramesLivres(paginasNecessarias);
        if (framesLivres.size() < paginasNecessarias) {
            System.out.printf("Memória física insuficiente. Necessários: %d frames | Livres: %d frames.%n",
                    paginasNecessarias, contarFramesLivres());
            exibirMapaFrames();
            return false;
        }

        TabelaPaginas tabela = new TabelaPaginas(pid);
        for (int pagina = 0; pagina < paginasNecessarias; pagina++) {
            int frameEscolhido = framesLivres.get(pagina);
            frames[frameEscolhido] = pid;
            tabela.adicionarEntrada(new EntradaTabelaPaginas(pagina, frameEscolhido, true));
        }

        tabelasPorProcesso.put(pid, tabela);

        int bytesAlocados = paginasNecessarias * tamanhoPagina;
        int fragmentacaoInterna = bytesAlocados - tamanhoSolicitadoBytes;

        System.out.printf("%s alocado em %d página(s) => frames: %s (Fragmentacao interna: %d bytes).%n",
                pid, paginasNecessarias, framesLivres, fragmentacaoInterna);

        exibirTabelaPaginas(pid);
        exibirMapaFrames();
        return true;
    }

    public boolean liberar(String pid) {
        System.out.println("Liberar processo: " + pid);
        TabelaPaginas tabela = tabelasPorProcesso.remove(pid);

        if (tabela == null) {
            System.out.println("Processo: " + pid + ", não encontrado");
            return false;
        }

        for (EntradaTabelaPaginas entrada : tabela.getEntradas()) {
            if (entrada.isValido()) {
                int frame = entrada.getNumeroFrame();
                if (frame >= 0 && frame < numFrames) {
                    frames[frame] = null;
                }
                entrada.setValido(false);
                entrada.setNumeroFrame(-1);
            }
        }

        System.out.println("Processo: " + pid + ", liberado e frames devolvidos");
        exibirMapaFrames();
        return true;
    }

    public void traduzirEndereco(String pid, int enderecoVirtual, boolean escrita) {
        String tipoAcesso = escrita ? "ESCRITA" : "LEITURA";
        System.out.printf("%nTRADUÇÃO DE ENDEREÇO (%s): Processo %s | Endereco Virtual = %d%n",
                tipoAcesso, pid, enderecoVirtual);

        TabelaPaginas tabela = tabelasPorProcesso.get(pid);
        if (tabela == null) {
            System.out.println("Processo: " + pid + ", não existe na memória");
            return;
        }

        if (enderecoVirtual < 0 || enderecoVirtual >= numPaginasVirtuais * tamanhoPagina) {
            System.out.println("Endereço virtual fora do limite endereçável");
            return;
        }

        int numeroPagina = enderecoVirtual / tamanhoPagina;
        int deslocamento = enderecoVirtual % tamanhoPagina;

        System.out.printf("1 - Decomposição: página = %d / %d = %d | deslocamento = %d %% %d = %d%n",
                enderecoVirtual, tamanhoPagina, numeroPagina,
                enderecoVirtual, tamanhoPagina, deslocamento);

        EntradaTabelaPaginas entrada = tabela.getEntrada(numeroPagina);
        if (entrada == null || !entrada.isValido()) {
            System.out.printf("2 - Falha na tabela de páginas: página %d não esta mapeada (bit de validade = 0).%n", numeroPagina);
            return;
        }

        if (escrita) {
            entrada.setDirty(true);
        }

        int frame = entrada.getNumeroFrame();
        int enderecoFisico = (frame * tamanhoPagina) + deslocamento;

        System.out.printf("2 - Consulta da tabela (%s): página %d -> frame %d | válido = %d | dirty = %d%n",
                pid, numeroPagina, frame, entrada.isValido() ? 1 : 0, entrada.isDirty() ? 1 : 0);
        System.out.printf("3 - Endereço Físico: (%d * %d) + %d = %d%n", frame, tamanhoPagina, deslocamento, enderecoFisico);
    }

    public void exibirTabelaPaginas(String pid) {
        TabelaPaginas tabela = tabelasPorProcesso.get(pid);
        if (tabela == null) {
            System.out.println("Processo: " + pid + ", não encontrado");
            return;
        }

        System.out.println("\n============ TABELA DE PÁGINAS: " + pid + " ============");
        System.out.println("Página | Frame | Válido | Dirty");
        for (EntradaTabelaPaginas e : tabela.getEntradas()) {
            System.out.printf("%6d | %5d | %6d | %5d%n",
                    e.getNumeroPagina(),
                    e.getNumeroFrame(),
                    e.isValido() ? 1 : 0,
                    e.isDirty() ? 1 : 0);
        }
    }

    public void exibirTodasTabelas() {
        if (tabelasPorProcesso.isEmpty()) {
            System.out.println("Nenhum processo está alocado no momento");
            return;
        }
        for (String pid : tabelasPorProcesso.keySet()) {
            exibirTabelaPaginas(pid);
        }
    }

    public void exibirMapaFrames() {
        System.out.printf("\n============ MAPA DE FRAMES FÍSICOS (%d frames x %d bytes = %d bytes) ============%n", numFrames, tamanhoPagina, numFrames * tamanhoPagina);
        for (int i = 0; i < numFrames; i++) {
            int inicio = i * tamanhoPagina;
            int fim = inicio + tamanhoPagina - 1;
            String status = (frames[i] == null) ? "LIVRE" : "OCUPADO (" + frames[i] + ")";
            System.out.printf("Frame %2d [%4d..%4d]: %s%n", i, inicio, fim, status);
        }
        System.out.printf("Frames livres: %d/%d (%d bytes disponíveis)%n",
                contarFramesLivres(), numFrames, contarFramesLivres() * tamanhoPagina);
    }

    private List<Integer> buscarFramesLivres(int quantidade) {
        List<Integer> livres = new ArrayList<>();
        for (int i = 0; i < numFrames && livres.size() < quantidade; i++) {
            if (frames[i] == null) {
                livres.add(i);
            }
        }
        return livres;
    }

    private int contarFramesLivres() {
        int livres = 0;
        for (String dono : frames) {
            if (dono == null) {
                livres++;
            }
        }
        return livres;
    }
}