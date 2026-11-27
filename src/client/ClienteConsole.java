package client;

import common.JogadaInvalidaException;
import common.Lance;
import common.NaoESuaVezException;
import common.PartidaIndisponivelException;
import common.Posicao;
import common.XadrezServer;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClienteConsole {

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        String nome = args.length > 1 ? args[1] : "Jogador";

        Registry registry = LocateRegistry.getRegistry(host, 1099);
        XadrezServer servidor = (XadrezServer) registry.lookup("Xadrez");
        ClienteCallbackImpl callback = new ClienteCallbackImpl();

        int id;
        try {
            id = servidor.conectarJogador(nome, callback);
        } catch (PartidaIndisponivelException e) {
            System.out.println(e.getMessage());
            System.exit(0);
            return;
        }
        System.out.println("Conectado. Digite lances assim: e2 e4. Comandos: desistir, sair");

        Scanner teclado = new Scanner(System.in);
        while (teclado.hasNextLine()) {
            String linha = teclado.nextLine().trim();
            if (linha.equals("sair")) {
                break;
            }
            try {
                if (linha.equals("desistir")) {
                    servidor.desistir(id);
                    continue;
                }
                String[] partes = linha.split(" ");
                if (partes.length != 2 || partes[0].length() != 2 || partes[1].length() != 2) {
                    System.out.println("Use o formato e2 e4");
                    continue;
                }
                Lance lance = new Lance(lerCasa(partes[0]), lerCasa(partes[1]));
                servidor.enviarJogada(id, lance);
            } catch (JogadaInvalidaException | NaoESuaVezException | PartidaIndisponivelException e) {
                System.out.println("Recusado: " + e.getMessage());
            } catch (RemoteException e) {
                System.out.println("Perdi a conexao com o servidor");
                break;
            }
        }

        try {
            servidor.sairDaPartida(id, callback);
        } catch (Exception e) {
        }
        System.exit(0);
    }

    private static Posicao lerCasa(String casa) {
        int coluna = casa.charAt(0) - 'a';
        int linha = 8 - (casa.charAt(1) - '0');
        return new Posicao(linha, coluna);
    }
}
