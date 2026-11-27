package common;

import java.io.Serializable;

public class Lance implements Serializable {
    private final Posicao origem;
    private final Posicao destino;

    public Lance(Posicao origem, Posicao destino) {
        this.origem = origem;
        this.destino = destino;
    }

    public Posicao getOrigem() {
        return origem;
    }

    public Posicao getDestino() {
        return destino;
    }
}
