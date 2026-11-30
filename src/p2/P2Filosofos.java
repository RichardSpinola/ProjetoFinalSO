package p2;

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
        System.out.println("aa");
    }

    public void rodarCorrigido() {
        System.out.println("aaa");
    }

}
