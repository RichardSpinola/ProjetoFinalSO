package p2;

import java.util.concurrent.locks.ReentrantLock;

public class P2Filosofos {
    private int numFilosofos = 5;
    private int totalRefeicoes = 0;

    public void rodarCorrida(){
        totalRefeicoes = 0;
        int esperado = numFilosofos * 200;
        Thread[] threads = new Thread[numFilosofos];
        for (int i = 0; i < numFilosofos; i++) {
            threads[i] = new Thread(()-> {
                for (int j = 0; j < 200; j++) {
                    int temp = totalRefeicoes;
                    try {Thread.sleep(1);}
                    catch(InterruptedException e) {}
                    totalRefeicoes = temp + 1;
                }
            });
            threads[i].start();
        }
        for (int i = 0; i < numFilosofos; i++) {
            try {threads[i].join();} catch (InterruptedException e) {}
        }
        System.out.println("Resultado esperado: " + esperado);
        System.out.println("Resultado obtido: " + totalRefeicoes);
        System.out.println("Diferença: " + (esperado - totalRefeicoes));

    }

    public void rodarDeadlock() {
        ReentrantLock[] garfos  = new ReentrantLock[numFilosofos];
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
                try{
                    garfos[garfoEsq].lockInterruptibly();
                    donoDoGarfo[garfoEsq] = id;
                    System.out.println("O " + id +"°"+ " Filosofo pegou o " + garfoEsq +"°"+ " garfo.");
                    Thread.sleep(500);
                    esperandoGarfo[id] = garfoDir;
                   System.out.println("O " + id +"°"+ " Filosofo esta tentando pegar o " + garfoDir +"°"+ " garfo.");
                   garfos[garfoDir].lockInterruptibly();
                } catch (InterruptedException e){}
            });
            filosofos[i].start();
        }
        try {Thread.sleep(3000);} catch (InterruptedException e){}
        System.out.println("[WATCHDOG] DEADLOCK DETECTADO!");
        for (int i = 0; i < numFilosofos; i++) {
            System.out.println("Filósofo " + i + " segura garfo " + i + " e espera garfo " + esperandoGarfo[i] + " (com o Filósofo " + donoDoGarfo[esperandoGarfo[i]] + ")");
        }
        for (int i = 0; i < numFilosofos; i++) {
            filosofos[i].interrupt();
            try { filosofos[i].join(); } catch (InterruptedException e) {}
        }

    }   

    public void rodarCorrigido() {
        System.out.println("aaa");
    }

}
