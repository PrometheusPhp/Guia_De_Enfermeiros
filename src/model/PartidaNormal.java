/*
 * Projeto Game POO - Turma TI29
 * Guia de Enfermeiros (Treinamento de Enfermagem)
 *
 * Camada MVC: MODEL
 *
 * Equipe: Bruno Amaral dos Santos, Fernando Bitencourt Silveira, Daniel Antunes
 *
 * NOTA - Criador do jogo: Bruno Amaral dos Santos
 */
package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import model.BancoDeDados.Caso;

/** Modo normal: 10 consultas sorteadas (sem repetir caso nem nome). Termina na 10ª resposta. */
public class PartidaNormal extends Partida {

	public PartidaNormal() {
		List<Caso> sorteioCasos = new ArrayList<>(BancoDeDados.CASOS);
		Collections.shuffle(sorteioCasos);
		List<String> sorteioNomes = new ArrayList<>(Arrays.asList(BancoDeDados.NOMES));
		Collections.shuffle(sorteioNomes);
		for (int i = 0; i < TOTAL; i++) {
			gerar(sorteioCasos.get(i), sorteioNomes.get(i));
		}
	}

	@Override
	public Modo getModo() {
		return Modo.NORMAL;
	}

	@Override
	public boolean terminou() {
		return getConsultaAtual() >= TOTAL;
	}

	@Override
	protected void aoResponder(boolean acertou) {
		// no modo normal não há nada a fazer além de registrar a resposta
	}

	@Override
	public int getPontuacao() {
		return porcentagem();
	}
}
