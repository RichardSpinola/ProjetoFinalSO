package p2;

import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        P2Filosofos backend = new P2Filosofos();
        Scanner sc = new Scanner(System.in);
        int numOpc; //Opções
        boolean sair = false;


        do{
            numOpc = sc.nextInt();
        switch(numOpc){
            case 1:
               backend.rodarCorrida();
                break;
            case 2:
               backend.rodarDeadlock();
                break;
            case 3: 
               backend.rodarCorrigido();
                break;
            case 4:
                sair = true;
                System.out.println("Finalizando programa...");
                break;
            default:
                System.out.println("Selecione uma opção valida!");
                break;
        }

        }while(!sair);
        sc.close();

    }
}
