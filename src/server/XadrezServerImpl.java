package server;

import common.ClienteCallback;
import common.Cor;
import common.EstadoJogo;
import common.JogadaInvalidaException;
import common.Lance;
import common.MotivoFim;
import common.NaoESuaVezException;
import common.PartidaIndisponivelException;
import common.XadrezServer;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class XadrezServerImpl extends UnicastRemoteObject implements XadrezServer {

    private volatile Partida partida = new Partida();
    private final Map<Integer, ClienteCallback> callbacks = new ConcurrentHashMap<>();
    private final ScheduledExecutorService heartbeat = Executors.newSingleThreadScheduledExecutor();

    public XadrezServerImpl() throws RemoteException {
        super();
        heartbeat.scheduleAtFixedRate(() -> verificarJogadores(), 2, 2, TimeUnit.SECONDS);
    }

    @Override
    public int conectarJogador(String nome, ClienteCallback callback)
            throws RemoteException, PartidaIndisponivelException {
        int id;
        Partida p;
        synchronized (this) {
            if (partida.estaEncerrada()) {
                partida = new Partida();
                callbacks.clear();
            }
            p = partida;
            id = p.entrar(nome);
            callbacks.put(id, callback);
        }

        if (id == 1) {
            try {
                callbacks.get(0).partidaIniciada(p.getNome(1), Cor.BRANCAS);
                callbacks.get(1).partidaIniciada(p.getNome(0), Cor.PRETAS);
            } catch (RemoteException e) {
                System.out.println("Falha ao avisar o inicio da partida");
            }
            notificarEstado(p);
        }
        System.out.println("Jogador " + nome + " entrou com id " + id);
        return id;
    }

    @Override
    public void enviarJogada(int id, Lance lance)
            throws RemoteException, JogadaInvalidaException, NaoESuaVezException, PartidaIndisponivelException {
        Partida p = partida;
        p.mover(id, lance);
        notificarEstado(p);
        EstadoJogo estado = p.getEstado();
        if (estado.encerrada) {
            avisarFim(estado.vencedor, MotivoFim.REI_CAPTURADO);
        }
    }

    @Override
    public EstadoJogo obterEstadoDoJogo() throws RemoteException {
        return partida.getEstado();
    }

    @Override
    public void desistir(int id) throws RemoteException, PartidaIndisponivelException {
        Partida p = partida;
        String vencedor = p.desistir(id);
        notificarEstado(p);
        avisarFim(vencedor, MotivoFim.DESISTENCIA);
    }

    @Override
    public void sairDaPartida(int id, ClienteCallback callback) throws RemoteException {
        tratarDesconexao(id, callback);
    }

    private void notificarEstado(Partida p) {
        EstadoJogo estado = p.getEstado();
        for (Map.Entry<Integer, ClienteCallback> e : callbacks.entrySet()) {
            try {
                e.getValue().estadoAtualizado(estado);
            } catch (RemoteException ex) {
                tratarDesconexao(e.getKey(), e.getValue());
            }
        }
    }

    private void avisarFim(String vencedor, MotivoFim motivo) {
        for (ClienteCallback cb : callbacks.values()) {
            try {
                cb.fimDeJogo(vencedor, motivo);
            } catch (RemoteException ex) {
                System.out.println("Nao foi possivel avisar o fim do jogo a um cliente");
            }
        }
    }

    private void verificarJogadores() {
        for (Map.Entry<Integer, ClienteCallback> e : callbacks.entrySet()) {
            try {
                e.getValue().ping();
            } catch (RemoteException ex) {
                tratarDesconexao(e.getKey(), e.getValue());
            }
        }
    }

    private void tratarDesconexao(int id, ClienteCallback cb) {
        ClienteCallback adversario = null;
        String vencedor = null;

        synchronized (this) {
            ClienteCallback atual = callbacks.get(id);
            if (atual == null || !atual.equals(cb)) {
                return;
            }
            callbacks.remove(id);
            System.out.println("Jogador " + id + " saiu");

            if (partida.estaEmJogo()) {
                vencedor = partida.encerrarPorDesconexao(id);
                adversario = callbacks.get(1 - id);
            } else if (!partida.estaEncerrada()) {
                partida = new Partida();
            }
        }

        if (adversario != null) {
            try {
                adversario.fimDeJogo(vencedor, MotivoFim.JOGADOR_DESCONECTADO);
            } catch (RemoteException e) {
                System.out.println("Adversario tambem esta inacessivel");
            }
        }
    }
}
