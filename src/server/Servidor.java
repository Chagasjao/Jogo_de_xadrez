package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Servidor {
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.createRegistry(1099);
        registry.rebind("Xadrez", new XadrezServerImpl());
        System.out.println("Servidor de xadrez rodando na porta 1099");
    }
}
