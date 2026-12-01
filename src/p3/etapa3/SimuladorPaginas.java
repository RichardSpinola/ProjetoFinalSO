package p3.etapa3;

class SimuladorPaginas {

    // FIFO: sai a página que está há mais tempo na memória 
    static class FIFO extends Algoritmo {
        private int proximo = 0;

        FIFO(int n) {
            super(n);
        }

        @Override
        String nome() {
            return "FIFO";
        }

        @Override
        int escolherVitima() {
            int v = proximo;
            proximo = (proximo + 1) % frames.length;
            return v;
        }
    }

    // LRU: sai a página usada há mais tempo 
    static class LRU extends Algoritmo {
        private final int[] ultimoUso;

        LRU(int n) {
            super(n);
            ultimoUso = new int[n];
        }

        @Override
        String nome() {
            return "LRU";
        }

        @Override
        protected void aoAcessar(int frame) {
            ultimoUso[frame] = tempo;
        }

        @Override
        int escolherVitima() {
            int v = 0;
            for (int i = 1; i < frames.length; i++) {
                if (ultimoUso[i] < ultimoUso[v]) {
                    v = i;
                }
            }
            return v;
        }
    }

    // Ótimo: sai a página que vai demorar mais para ser usada de novo 
    static class Otimo extends Algoritmo {
        Otimo(int n) {
            super(n);
        }

        @Override
        String nome() {
            return "Ótimo";
        }

        @Override
        int escolherVitima() {
            int vitima = 0;
            int maisLonge = -1;
            for (int i = 0; i < frames.length; i++) {
                int proximoUso = Integer.MAX_VALUE;
                for (int j = posicao + 1; j < sequencia.length; j++) {
                    if (sequencia[j] == frames[i]) {
                        proximoUso = j;
                        break;
                    }
                }
                if (proximoUso > maisLonge) {
                    maisLonge = proximoUso;
                    vitima = i;
                }
            }
            return vitima;
        }
    }
}