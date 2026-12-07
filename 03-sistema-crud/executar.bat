@echo off
setlocal
rem ==================================================================
rem  Locadora de Veiculos - Modulo Clientes (COM10129 - Banco de Dados)
rem  Abre o sistema no console com dois cliques.
rem  Requisitos: Java 17 ou superior e o banco locadora_veiculo criado
rem  no MySQL (scripts 02-banco-de-dados/ddl.sql e dml.sql).
rem ==================================================================
cd /d "%~dp0"
title Locadora de Veiculos - Modulo Clientes

where java >nul 2>nul
if errorlevel 1 (
    echo.
    echo [ERRO] Java nao encontrado neste computador.
    echo Instale o Java 17 ou superior ^(https://adoptium.net^) e tente novamente.
    echo.
    pause
    exit /b 1
)

if not exist "LocadoraCRUD.jar" (
    echo.
    echo [ERRO] O arquivo LocadoraCRUD.jar nao esta nesta pasta.
    echo.
    pause
    exit /b 1
)

echo ==========================================
echo  Conexao com o MySQL - banco locadora_veiculo
echo ==========================================
set "DB_USUARIO="
set /p "DB_USUARIO=Usuario do MySQL [root]: "
if "%DB_USUARIO%"=="" set "DB_USUARIO=root"
set "DB_SENHA="
set /p "DB_SENHA=Senha do MySQL (Enter se nao houver): "

rem Console em UTF-8 para exibir e digitar acentos corretamente
chcp 65001 >nul
java -Dfile.encoding=UTF-8 -jar "LocadoraCRUD.jar"
if errorlevel 1 (
    echo.
    echo O sistema terminou com erro. Confira se o Java e 17 ou superior
    echo e se o MySQL esta em execucao com o banco locadora_veiculo criado.
)

echo.
pause
endlocal
