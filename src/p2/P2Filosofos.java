package p2;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class P2Filosofos {
    private int numFilosofos = 5;
    private int totalRefeicoes = 0;

    public void rodarCorrida() {
        totalRefeicoes = 0;
        int esperado = numFilosofos * 200;
        Thread[] threads = new Thread[numFilosofos];
        for (int i = 0; i < numFilosofos; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 200; j++) {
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
                    Thread.sleep(500);
                    esperandoGarfo[id] = garfoDir;
                    System.out
                            .println("O " + id + "°" + " Filosofo esta tentando pegar o " + garfoDir + "°" + " garfo.");
                    garfos[garfoDir].lockInterruptibly();
                } catch (InterruptedException e) {
                }
            });
            filosofos[i].start();
        }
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

 public void rodarCorrigido() {
        totalRefeicoes = 0;
        Semaphore garcom = new Semaphore(numFilosofos - 1);
        ReentrantLock travaContador = new ReentrantLock();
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

        for (int t = 1; t <= 5; t++) {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {}
            System.out.println("[" + (t * 2) + "s] Total de refeições até agora: " + totalRefeicoes);
        }

        rodando[0] = false;

        for (int f = 0; f < numFilosofos; f++) {
            try {
                filosofos[f].join();
            } catch (InterruptedException e) {}
        }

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