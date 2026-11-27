@echo off
if not exist out mkdir out
dir /s /b src\*.java > fontes.txt
javac -d out @fontes.txt
del fontes.txt
echo Compilado.
