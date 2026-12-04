package p2;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

// Implementação da P2 usando o problema clássico dos Filósofos Comilões
public class P2Filosofos {
    private int numFilosofos = 5;
    private int totalRefeicoes = 0;

    // Cenário 1 (Falha): Condição de Corrida sem proteção na região crítica
    public void rodarCorrida() {
        totalRefeicoes = 0;
        int esperado = numFilosofos * 200;
        Thread[] threads = new Thread[numFilosofos];

        for (int i = 0; i < numFilosofos; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 200; j++) {
                    // Operação não atômica (ler -> pausar -> gravar) para forçar perda de
                    // atualizações
                    int temp = totalRefeicoes;
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                    }
                    totalRefeicoes = temp + 1;
                }
            });
            threads[i].start();
        }

        for (int i = 0; i < numFilosofos; i++) {
            try {
                threads[i].join();
            } catch (InterruptedException e) {
            }
        }

        System.out.println("Resultado esperado: " + esperado);
        System.out.println("Resultado obtido: " + totalRefeicoes);
        System.out.println("Diferença: " + (esperado - totalRefeicoes));
    }

    // Cenário 2 (Falha): Deadlock onde todos seguram o garfo esquerdo e esperam o
    // direito
    public void rodarDeadlock() {
        ReentrantLock[] garfos = new ReentrantLock[numFilosofos];
        int[] donoDoGarfo = new int[numFilosofos];
        int[] esperandoGarfo = new int[numFilosofos];

        for (int i = 0; i < numFilosofos; i++) {
            garfos[i] = new ReentrantLock();
            donoDoGarfo[i] = -1;
            esperandoGarfo[i] = -1;
        }

        Thread[] filosofos = new Thread[numFilosofos];
        for (int i = 0; i < numFilosofos; i++) {
            final int id = i;
            final int garfoEsq = i;
            final int garfoDir = (i + 1) % numFilosofos;

            filosofos[i] = new Thread(() -> {
                try {
                    garfos[garfoEsq].lockInterruptibly();
                    donoDoGarfo[garfoEsq] = id;
                    System.out.println("O " + id + "°" + " Filosofo pegou o " + garfoEsq + "°" + " garfo.");

                    // Pausa proposital para garantir que todos segurem o garfo esquerdo juntos
                    Thread.sleep(500);

                    esperandoGarfo[id] = garfoDir;
                    System.out
                            .println("O " + id + "°" + " Filosofo esta tentando pegar o " + garfoDir + "°" + " garfo.");
                    garfos[garfoDir].lockInterruptibly(); // Travamento (deadlock) ocorre aqui
                } catch (InterruptedException e) {
                }
            });
            filosofos[i].start();
        }

        // Watchdog: aguarda 3s sem progresso, exibe o estado de posse/espera e
        // interrompe as threads
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
        }
        System.out.println("[WATCHDOG] DEADLOCK DETECTADO!");
        for (int i = 0; i < numFilosofos; i++) {
            System.out.println("Filósofo " + i + " segura garfo " + i + " e espera garfo " + esperandoGarfo[i]
                    + " (com o Filósofo " + donoDoGarfo[esperandoGarfo[i]] + ")");
        }
        for (int i = 0; i < numFilosofos; i++) {
            filosofos[i].interrupt();
            try {
                filosofos[i].join();
            } catch (InterruptedException e) {
            }
        }
    }

    // Cenário 3 (Corrigido): Mutex nos recursos + Semáforo "Garçom" contra deadlock
    // e starvation
    public void rodarCorrigido() {
        System.out.println("Estratégia: Semáforo Garçom (quebra a condição de Espera Circular)");
        totalRefeicoes = 0;
        // Semáforo com N-1 permissões quebra a Espera Circular; 'true' ativa fila justa
        // (evita starvation)
        Semaphore garcom = new Semaphore(numFilosofos - 1, true);
        ReentrantLock travaContador = new ReentrantLock(); // Exclusão mútua no contador
        ReentrantLock[] garfos = new ReentrantLock[numFilosofos];

        for (int i = 0; i < numFilosofos; i++) {
            garfos[i] = new ReentrantLock();
        }

        int[] refeicoesPorFilosofo = new int[numFilosofos];
        boolean[] rodando = { true };
        Thread[] filosofos = new Thread[numFilosofos];

        for (int i = 0; i < numFilosofos; i++) {
            final int id = i;
            final int garfoEsq = i;
            final int garfoDir = (i + 1) % numFilosofos;

            filosofos[i] = new Thread(() -> {
                while (rodando[0]) {
                    try {
                        garcom.acquire();
                        garfos[garfoEsq].lock();
                        garfos[garfoDir].lock();
                        Thread.sleep(50);

                        // Região crítica protegida para atualizar os contadores
                        travaContador.lock();
                        totalRefeicoes++;
                        refeicoesPorFilosofo[id]++;
                        travaContador.unlock();

                        garfos[garfoDir].unlock();
                        garfos[garfoEsq].unlock();
                        garcom.release();
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            });
            filosofos[i].start();
        }

        // Imprime progresso periódico para comprovar execução contínua sem travar
        for (int t = 1; t <= 30; t++) {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
            }
            System.out.println("[" + (t * 2) + "s] Total de refeições até agora: " + totalRefeicoes);
        }

        rodando[0] = false;

        for (int f = 0; f < numFilosofos; f++) {
            try {
                filosofos[f].join();
            } catch (InterruptedException e) {
            }
        }

        // Verifica que todos os filósofos progrediram e que os totais batem
        int somaIndividual = 0;
        System.out.println("\n--- PLACAR FINAL ---");
        for (int g = 0; g < numFilosofos; g++) {
            System.out.println("Filósofo " + g + ": " + refeicoesPorFilosofo[g] + " refeições");
            somaIndividual += refeicoesPorFilosofo[g];
        }
        System.out.println("Soma individual: " + somaIndividual);
        System.out.println("Total geral:     " + totalRefeicoes);
    }
}