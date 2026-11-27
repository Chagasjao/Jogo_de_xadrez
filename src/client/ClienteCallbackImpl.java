package client;

import common.ClienteCallback;
import common.Cor;
import common.EstadoJogo;
import common.MotivoFim;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClienteCallbackImpl extends UnicastRemoteObject implements ClienteCallback {

    public ClienteCallbackImpl() throws RemoteException {
        super();
    }

    @Override
    public void partidaIniciada(String nomeAdversario, Cor suaCor) {
        System.out.println("Partida iniciada contra " + nomeAdversario + ". Voce joga de " + suaCor);
    }

    @Override
    public void estadoAtualizado(EstadoJogo estado) {
        System.out.println();
        for (int l = 0; l < 8; l++) {
            System.out.print((8 - l) + " ");
            for (int c = 0; c < 8; c++) {
                System.out.print(estado.tabuleiro[l][c] + " ");
            }
            System.out.println();
        }
        System.out.println("  a b c d e f g h");
        if (!estado.encerrada) {
            System.out.println("Vez das " + estado.vez);
        }
    }

    @Override
    public void fimDeJogo(String nomeVencedor, MotivoFim motivo) {
        System.out.println("Fim de jogo. Vencedor: " + nomeVencedor + " (" + motivo + ")");
    }

    @Override
    public void ping() {
    }
}
