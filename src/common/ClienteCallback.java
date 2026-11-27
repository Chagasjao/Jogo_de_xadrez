package common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClienteCallback extends Remote {
    void partidaIniciada(String nomeAdversario, Cor suaCor) throws RemoteException;

    void estadoAtualizado(EstadoJogo estado) throws RemoteException;

    void fimDeJogo(String nomeVencedor, MotivoFim motivo) throws RemoteException;

    void ping() throws RemoteException;
}
