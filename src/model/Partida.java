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
import java.util.List;

import model.BancoDeDados.Caso;
import model.BancoDeDados.Medicamento;

/**
 * Estado e regras de uma partida (classe abstrata).
 *
 * Esta classe guarda o que é igual nos dois modos: as consultas sorteadas, as opções de cada
 * uma, o que o jogador escolheu e o resultado de cada resposta (um boolean[]).
 * O que muda de um modo para o outro fica nas subclasses, que sobrescrevem os métodos abstratos:
 * PartidaNormal (10 consultas) e PartidaAvancada (anda até a saída).
 */
public abstract class Partida {

	public enum Modo {
		NORMAL, AVANCADO
	}

	public static final int TOTAL = 10; // consultas do modo normal
	public static final int META = 10; // casas até a saída (modo avançado)
	public static final int NUM_OPCOES = 5;

	private final List<Caso> casos = new ArrayList<>();
	private final List<String> pacientes = new ArrayList<>();
	private final List<List<Medicamento>> opcoes = new ArrayList<>();

	// Resultado de cada consulta: true = acertou, false = errou
	private boolean[] acertos = new boolean[TOTAL];
	private final List<Medicamento> escolhidas = new ArrayList<>();
	private int atual = 0; // quantas consultas já foram respondidas

	/** Cria a partida do modo pedido (o controlador não precisa conhecer as subclasses). */
	public static Partida criar(Modo modo) {
		return modo == Modo.NORMAL ? new PartidaNormal() : new PartidaAvancada();
	}

	// ------------------------------------------------------------------
	// O que cada modo define do seu jeito (polimorfismo)
	// ------------------------------------------------------------------

	public abstract Modo getModo();

	/** True quando a partida acabou. */
	public abstract boolean terminou();

	/** Chamado logo depois de cada resposta, para o modo aplicar a sua regra. */
	protected abstract void aoResponder(boolean acertou);

	/** Valor guardado como recorde: a porcentagem (normal) ou o nº de consultas (avançado). */
	public abstract int getPontuacao();

	/** Casa do personagem. Só o modo avançado anda; nos outros fica em 0. */
	public int getPosicao() {
		return 0;
	}

	// ------------------------------------------------------------------
	// O que é comum aos dois modos
	// ------------------------------------------------------------------

	/** Cria uma consulta: 4 remédios errados sorteados + o correto, embaralhados. */
	protected void gerar(Caso c, String nome) {
		casos.add(c);
		pacientes.add(nome);
		List<Medicamento> outros = new ArrayList<>(BancoDeDados.MEDICAMENTOS);
		outros.remove(c.getCorreto());
		java.util.Collections.shuffle(outros);
		List<Medicamento> ops = new ArrayList<>(outros.subList(0, NUM_OPCOES - 1));
		ops.add(c.getCorreto());
		java.util.Collections.shuffle(ops);
		opcoes.add(ops);
	}

	/** Último caso sorteado (ou null se ainda não há nenhum). */
	protected Caso getUltimoCaso() {
		return casos.isEmpty() ? null : casos.get(casos.size() - 1);
	}

	/** Registra a resposta da consulta atual e avança para a próxima. */
	public final void responder(Medicamento escolhido) {
		boolean ok = (escolhido == casos.get(atual).getCorreto());
		if (atual >= acertos.length) {
			acertos = Arrays.copyOf(acertos, acertos.length + 10);
		}
		acertos[atual] = ok;
		escolhidas.add(escolhido);
		atual++;
		aoResponder(ok); // a regra do modo (andar, sortear a próxima...)
	}

	public int totalAcertos() {
		int n = 0;
		for (int i = 0; i < atual; i++) {
			if (acertos[i]) {
				n++;
			}
		}
		return n;
	}

	/** Porcentagem de acertos entre as consultas já respondidas. */
	public int porcentagem() {
		return atual == 0 ? 0 : totalAcertos() * 100 / atual;
	}

	public int getConsultaAtual() {
		return atual;
	}

	public String getPaciente(int i) {
		return pacientes.get(i);
	}

	public Caso getCaso(int i) {
		return casos.get(i);
	}

	public List<Medicamento> getOpcoes(int i) {
		return opcoes.get(i);
	}

	public boolean acertou(int i) {
		return acertos[i];
	}

	public Medicamento getEscolhida(int i) {
		return escolhidas.get(i);
	}
}
