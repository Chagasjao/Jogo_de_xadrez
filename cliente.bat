@echo off
set NOME=%1
if "%NOME%"=="" set NOME=Jogador
java -cp out client.ClienteConsole localhost %NOME%
