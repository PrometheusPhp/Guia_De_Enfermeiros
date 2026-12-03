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

import java.util.Random;

import model.BancoDeDados.Caso;

/**
 * Modo avançado: o personagem anda até a saída (META casas). Cada acerto avança uma casa e
 * cada erro recua uma (na primeira casa ele fica parado). As consultas são sorteadas sem
 * limite, e a partida termina quando ele chega à saída.
 */
public class PartidaAvancada extends Partida {

	private final Random sorteio = new Random();
	private int posicao = 0;

	public PartidaAvancada() {
		gerarSorteada();
	}

	/** Nova consulta sorteada, diferente da anterior. */
	private void gerarSorteada() {
		Caso anterior = getUltimoCaso();
		Caso c;
		do {
			c = BancoDeDados.CASOS.get(sorteio.nextInt(BancoDeDados.CASOS.size()));
		} while (c == anterior);
		gerar(c, BancoDeDados.NOMES[sorteio.nextInt(BancoDeDados.NOMES.length)]);
	}

	@Override
	public Modo getModo() {
		return Modo.AVANCADO;
	}

	@Override
	public boolean terminou() {
		return posicao >= META;
	}

	@Override
	protected void aoResponder(boolean acertou) {
		if (acertou) {
			posicao++; // acertou: avança uma casa
		} else if (posicao > 0) {
			posicao--; // errou: recua uma casa
		}
		if (!terminou()) {
			gerarSorteada(); // já prepara a próxima consulta
		}
	}

	/** Valor do recorde: quantas consultas foram necessárias (quanto menos, melhor). */
	@Override
	public int getPontuacao() {
		return getConsultaAtual();
	}

	@Override
	public int getPosicao() {
		return posicao;
	}
}
