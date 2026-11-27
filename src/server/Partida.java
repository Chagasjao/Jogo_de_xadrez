package server;

import common.Cor;
import common.EstadoJogo;
import common.JogadaInvalidaException;
import common.Lance;
import common.NaoESuaVezException;
import common.PartidaIndisponivelException;

public class Partida {

    private enum Fase { AGUARDANDO_JOGADORES, EM_JOGO, ENCERRADA }

    private final String[] nomes = new String[2];
    private int qtdJogadores = 0;
    private final char[][] tab = novoTabuleiro();
    private Cor vez = Cor.BRANCAS;
    private Fase fase = Fase.AGUARDANDO_JOGADORES;
    private int versao = 0;
    private String vencedor = null;

    private static char[][] novoTabuleiro() {
        String[] linhas = {
            "rnbqkbnr",
            "pppppppp",
            "........",
            "........",
            "........",
            "........",
            "PPPPPPPP",
            "RNBQKBNR"
        };
        char[][] t = new char[8][8];
        for (int i = 0; i < 8; i++) {
            t[i] = linhas[i].toCharArray();
        }
        return t;
    }

    public synchronized int entrar(String nome) throws PartidaIndisponivelException {
        if (fase != Fase.AGUARDANDO_JOGADORES) {
            throw new PartidaIndisponivelException("A partida ja esta cheia");
        }
        int id = qtdJogadores;
        nomes[id] = nome;
        qtdJogadores++;
        if (qtdJogadores == 2) {
            fase = Fase.EM_JOGO;
            versao++;
        }
        return id;
    }

    public synchronized String getNome(int id) {
        return nomes[id];
    }

    public synchronized boolean estaEmJogo() {
        return fase == Fase.EM_JOGO;
    }

    public synchronized boolean estaEncerrada() {
        return fase == Fase.ENCERRADA;
    }

    public synchronized void mover(int id, Lance lance)
            throws JogadaInvalidaException, NaoESuaVezException, PartidaIndisponivelException {
        if (fase != Fase.EM_JOGO) {
            throw new PartidaIndisponivelException("A partida nao esta em andamento");
        }
        if (id < 0 || id > 1 || nomes[id] == null) {
            throw new PartidaIndisponivelException("Jogador invalido");
        }
        Cor cor = (id == 0) ? Cor.BRANCAS : Cor.PRETAS;
        if (cor != vez) {
            throw new NaoESuaVezException("Nao e a sua vez");
        }
        if (lance == null || lance.getOrigem() == null || lance.getDestino() == null) {
            throw new JogadaInvalidaException("Lance incompleto");
        }

        int ol = lance.getOrigem().getLinha();
        int oc = lance.getOrigem().getColuna();
        int dl = lance.getDestino().getLinha();
        int dc = lance.getDestino().getColuna();

        if (!dentro(ol, oc) || !dentro(dl, dc)) {
            throw new JogadaInvalidaException("Casa fora do tabuleiro");
        }
        char peca = tab[ol][oc];
        if (peca == '.') {
            throw new JogadaInvalidaException("Nao ha peca na casa de origem");
        }
        if (ehBranca(peca) != (cor == Cor.BRANCAS)) {
            throw new JogadaInvalidaException("Essa peca nao e sua");
        }
        char alvo = tab[dl][dc];
        if (alvo != '.' && ehBranca(alvo) == ehBranca(peca)) {
            throw new JogadaInvalidaException("Casa ocupada por uma peca sua");
        }
        if (!movimentoValido(peca, ol, oc, dl, dc)) {
            throw new JogadaInvalidaException("Movimento invalido para essa peca");
        }

        tab[dl][dc] = peca;
        tab[ol][oc] = '.';
        if (peca == 'P' && dl == 0) {
            tab[dl][dc] = 'Q';
        }
        if (peca == 'p' && dl == 7) {
            tab[dl][dc] = 'q';
        }
        versao++;

        if (alvo == 'k' || alvo == 'K') {
            fase = Fase.ENCERRADA;
            vencedor = nomes[id];
        } else {
            vez = (vez == Cor.BRANCAS) ? Cor.PRETAS : Cor.BRANCAS;
        }
    }

    public synchronized String desistir(int id) throws PartidaIndisponivelException {
        if (fase != Fase.EM_JOGO || id < 0 || id > 1) {
            throw new PartidaIndisponivelException("Nao e possivel desistir agora");
        }
        fase = Fase.ENCERRADA;
        vencedor = nomes[1 - id];
        versao++;
        return vencedor;
    }

    public synchronized String encerrarPorDesconexao(int id) {
        fase = Fase.ENCERRADA;
        vencedor = nomes[1 - id];
        versao++;
        return vencedor;
    }

    public synchronized EstadoJogo getEstado() {
        char[][] copia = new char[8][];
        for (int i = 0; i < 8; i++) {
            copia[i] = tab[i].clone();
        }
        return new EstadoJogo(versao, copia, vez, fase == Fase.ENCERRADA, vencedor);
    }

    private boolean dentro(int l, int c) {
        return l >= 0 && l < 8 && c >= 0 && c < 8;
    }

    private boolean ehBranca(char peca) {
        return Character.isUpperCase(peca);
    }

    private boolean movimentoValido(char peca, int ol, int oc, int dl, int dc) {
        int difL = dl - ol;
        int difC = dc - oc;
        int aL = Math.abs(difL);
        int aC = Math.abs(difC);

        switch (Character.toLowerCase(peca)) {
            case 'p':
                return peaoValido(peca, ol, oc, dl, dc);
            case 'n':
                return (aL == 2 && aC == 1) || (aL == 1 && aC == 2);
            case 'r':
                return (difL == 0 || difC == 0) && caminhoLivre(ol, oc, dl, dc);
            case 'b':
                return aL == aC && caminhoLivre(ol, oc, dl, dc);
            case 'q':
                return (difL == 0 || difC == 0 || aL == aC) && caminhoLivre(ol, oc, dl, dc);
            case 'k':
                return aL <= 1 && aC <= 1;
            default:
                return false;
        }
    }

    private boolean peaoValido(char peca, int ol, int oc, int dl, int dc) {
        int dir = ehBranca(peca) ? -1 : 1;
        int inicio = ehBranca(peca) ? 6 : 1;
        int difL = dl - ol;
        int difC = dc - oc;

        if (difC == 0) {
            if (difL == dir && tab[dl][dc] == '.') {
                return true;
            }
            if (difL == 2 * dir && ol == inicio && tab[ol + dir][oc] == '.' && tab[dl][dc] == '.') {
                return true;
            }
            return false;
        }
        if (Math.abs(difC) == 1 && difL == dir) {
            return tab[dl][dc] != '.';
        }
        return false;
    }

    private boolean caminhoLivre(int ol, int oc, int dl, int dc) {
        int passoL = Integer.signum(dl - ol);
        int passoC = Integer.signum(dc - oc);
        int l = ol + passoL;
        int c = oc + passoC;
        while (l != dl || c != dc) {
            if (tab[l][c] != '.') {
                return false;
            }
            l += passoL;
            c += passoC;
        }
        return true;
    }
}
