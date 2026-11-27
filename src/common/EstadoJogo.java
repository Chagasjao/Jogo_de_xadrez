package common;

import java.io.Serializable;

public class EstadoJogo implements Serializable {
    public final int versao;
    public final char[][] tabuleiro;
    public final Cor vez;
    public final boolean encerrada;
    public final String vencedor;

    public EstadoJogo(int versao, char[][] tabuleiro, Cor vez, boolean encerrada, String vencedor) {
        this.versao = versao;
        this.tabuleiro = tabuleiro;
        this.vez = vez;
        this.encerrada = encerrada;
        this.vencedor = vencedor;
    }
}
