#!/bin/sh
# Verifica se o projeto "Guia de Enfermeiros" tem todas as pastas e arquivos (inclusive os sons).
# Use na pasta que contem "src":  sh verificar.sh
cd "$(dirname "$0")" || exit 1
falta=0
checar() {
  if [ ! -e "$1" ]; then echo "[FALTA] $1"; falta=$((falta+1))
  elif [ ! -s "$1" ]; then echo "[VAZIO] $1"; falta=$((falta+1))
  else echo "[OK]    $1"; fi
}
for d in main model view controller audio; do
  if [ -d "src/$d" ]; then echo "[OK]    pasta src/$d"; else echo "[FALTA] pasta src/$d"; falta=$((falta+1)); fi
done
checar src/main/Principal.java
for f in Partida PartidaNormal PartidaAvancada BancoDeDados Config; do checar src/model/$f.java; done
for f in Janela TelaBase TelaMenu TelaConsulta TelaResultado TelaManual TelaInstrucoes TelaSons Cena Componentes Tema FundoHospital Som; do checar src/view/$f.java; done
checar src/controller/Controlador.java
checar src/audio/musica.wav
checar src/audio/selecao.wav
if [ -d src/treinamento ]; then echo "[AVISO] pasta antiga src/treinamento encontrada: apague-a"; fi
if [ -d build/classes ]; then
  [ -e build/classes/audio/musica.wav ] && echo "[OK]    build/classes/audio/musica.wav" || echo "[AVISO] musica.wav nao esta em build/classes (faca Clean and Build)"
  [ -e build/classes/audio/selecao.wav ] && echo "[OK]    build/classes/audio/selecao.wav" || echo "[AVISO] selecao.wav nao esta em build/classes (faca Clean and Build)"
fi
n=$(find src -name '*.java' | wc -l)
echo "Arquivos .java encontrados: $n (esperado: 20)"
[ "$n" -ne 20 ] && falta=$((falta+1))
if [ "$falta" -eq 0 ]; then echo "TUDO CERTO"; else echo "ATENCAO: $falta item(ns) com problema"; fi
