@echo off
rem Verifica se o projeto Guia de Enfermeiros tem todas as pastas e arquivos (inclusive os sons).
rem Copie este arquivo para a pasta que contem "src" e de dois cliques.
setlocal
set "RAIZ=%~dp0"
set FALTA=0

for %%D in (main model view controller audio) do call :pasta "src\%%D"

call :arq "src\main\Principal.java"
for %%F in (Partida PartidaNormal PartidaAvancada BancoDeDados Config) do call :arq "src\model\%%F.java"
for %%F in (Janela TelaBase TelaMenu TelaConsulta TelaResultado TelaManual TelaInstrucoes TelaSons Cena Componentes Tema FundoHospital Som) do call :arq "src\view\%%F.java"
call :arq "src\controller\Controlador.java"
call :arq "src\audio\musica.wav"
call :arq "src\audio\selecao.wav"

if exist "%RAIZ%src\treinamento" echo [AVISO] pasta antiga src\treinamento encontrada: apague-a
if exist "%RAIZ%build\classes" (
  if exist "%RAIZ%build\classes\audio\musica.wav" (echo [OK]    build\classes\audio\musica.wav) else (echo [AVISO] musica.wav nao esta em build\classes - faca Clean and Build)
  if exist "%RAIZ%build\classes\audio\selecao.wav" (echo [OK]    build\classes\audio\selecao.wav) else (echo [AVISO] selecao.wav nao esta em build\classes - faca Clean and Build)
)

set N=0
for /r "%RAIZ%src" %%F in (*.java) do set /a N+=1
echo Arquivos .java encontrados: %N% (esperado: 20)
if not %N%==20 set /a FALTA+=1

echo.
if %FALTA%==0 (echo TUDO CERTO) else (echo ATENCAO: %FALTA% item^(ns^) com problema)
echo.
pause
exit /b

:pasta
if exist "%RAIZ%%~1\" (echo [OK]    pasta %~1) else (echo [FALTA] pasta %~1 & set /a FALTA+=1)
exit /b

:arq
if not exist "%RAIZ%%~1" (echo [FALTA] %~1 & set /a FALTA+=1 & exit /b)
for %%S in ("%RAIZ%%~1") do if %%~zS==0 (echo [VAZIO] %~1 & set /a FALTA+=1) else (echo [OK]    %~1)
exit /b
