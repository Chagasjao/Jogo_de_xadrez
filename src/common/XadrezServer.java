package common;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface XadrezServer extends Remote {
    int conectarJogador(String nome, ClienteCallback callback)
            throws RemoteException, PartidaIndisponivelException;

    void enviarJogada(int id, Lance lance)
            throws RemoteException, JogadaInvalidaException, NaoESuaVezException, PartidaIndisponivelException;

    EstadoJogo obterEstadoDoJogo() throws RemoteException;

    void desistir(int id) throws RemoteException, PartidaIndisponivelException;

    void sairDaPartida(int id, ClienteCallback callback) throws RemoteException;
}
