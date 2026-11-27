# Xadrez em Rede (Java RMI)

Trabalho de Sistemas Distribuidos. Servidor e clientes em Java 21 usando RMI.

## Como abrir no VS Code

1. Instale o JDK 21 e a extensao "Extension Pack for Java".
2. Abra esta pasta (xadrez-rmi) no VS Code.
3. Va em Run and Debug e rode, nesta ordem: `1 - Servidor`, `2 - Cliente Joao`, `3 - Cliente Andre`.
4. No terminal de cada cliente, digite os lances assim: `e2 e4`. Comandos: `desistir` e `sair`.

## Pelo terminal

Windows:

    compilar.bat
    servidor.bat
    cliente.bat Joao
    cliente.bat Andre

Linux ou macOS:

    sh compilar.sh
    sh servidor.sh
    sh cliente.sh Joao
    sh cliente.sh Andre

Cada comando em um terminal diferente. O servidor precisa estar rodando antes dos clientes.

## Pastas

- `src/common`: interfaces remotas e classes compartilhadas
- `src/server`: servidor (Partida, XadrezServerImpl, Servidor)
- `src/client`: cliente de console
- `docs`: relatorio tecnico
