/*
 * Projeto Game POO - Turma TI29
 * Guia de Enfermeiros (Treinamento de Enfermagem)
 *
 * Camada MVC: CONTROLLER
 *
 * Equipe: Bruno Amaral dos Santos, Fernando Bitencourt Silveira, Daniel Antunes
 *
 * NOTA - Criador do jogo: Bruno Amaral dos Santos
 */
package controller;

import model.BancoDeDados.Medicamento;
import model.BancoDeDados;
import model.Config;
import model.Partida;
import view.Janela;
import view.Som;
import view.TelaMenu.TelaConfirma;

/**
 * Controlador (o "C" do MVC): recebe as ações do jogador vindas das telas (View), aplica
 * no estado do jogo (Model) e manda a View mostrar o que for preciso.
 *
 * As telas não decidem nada sozinhas: um clique vira uma chamada aqui, como
 * {@code controlador.responder(2)}. E o Model (Partida, Config, BancoDeDados) não conhece
 * nenhuma tela.
 */
public class Controlador {

	private Janela janela;
	private Partida partida; // a partida em andamento (Model)
	private String origemManual = "MENU"; // para onde o Manual volta

	/** Liga o controlador à janela (a janela precisa do controlador, e ele precisa dela). */
	public void ligar(Janela janela) {
		this.janela = janela;
	}

	public Partida getPartida() {
		return partida;
	}

	// ------------------------------------------------------------------
	// Navegação
	// ------------------------------------------------------------------

	public void mostrar(String tela) {
		janela.mostrar(tela);
	}

	public void abrirManual(String origem) {
		origemManual = origem;
		janela.mostrar("MANUAL");
	}

	public void voltarDoManual() {
		janela.mostrar(origemManual);
	}

	/** Pergunta se a pessoa quer abandonar a partida e voltar ao menu. */
	public void perguntarAbandonar() {
		TelaConfirma confirma = janela.getConfirma();
		confirma.perguntar("Abandonar a partida e voltar ao menu?", () -> {
			janela.getConsulta().parar();
			janela.mostrar("MENU");
		}, () -> janela.mostrar("CONSULTA"));
		janela.mostrar("CONFIRMA");
	}

	// ------------------------------------------------------------------
	// A partida
	// ------------------------------------------------------------------

	public void iniciarPartida(Partida.Modo modo) {
		partida = Partida.criar(modo);
		janela.mostrar("CONSULTA");
		janela.getConsulta().iniciar();
	}

	/** O jogador escolheu a opção de índice 0 a 4 na consulta atual. */
	public void responder(int indice) {
		if (partida == null || partida.terminou()) {
			return;
		}
		Medicamento escolhido = partida.getOpcoes(partida.getConsultaAtual()).get(indice);
		partida.responder(escolhido); // o Model aplica a regra
		janela.getConsulta().aoResponder(); // a View anima e depois pede o próximo passo
	}

	/** Decide o que vem depois de uma resposta: a próxima consulta ou o resultado. */
	public void proximoPasso() {
		if (partida.terminou()) {
			janela.getConsulta().parar();
			mostrarResultado();
		} else {
			janela.getConsulta().mostrarConsulta();
		}
	}

	private void mostrarResultado() {
		boolean recorde = Config.registrar(partida.getModo(), partida.getPontuacao());
		janela.getResultado().mostrar(partida, recorde);
		janela.mostrar("RESULTADO");
	}

	/**
	 * Regra do TAB: durante as consultas, no modo normal, abre (e fecha) o Manual de Remédios.
	 * No modo avançado ele é bloqueado. Nas outras telas o TAB não faz nada.
	 */
	public void aoApertarTab() {
		String tela = janela.getTelaAtual();
		boolean naConsulta = tela.equals("CONSULTA");
		boolean manualDaConsulta = tela.equals("MANUAL") && origemManual.equals("CONSULTA");
		if (naConsulta && partida != null && partida.getModo() == Partida.Modo.NORMAL) {
			abrirManual("CONSULTA");
		} else if (manualDaConsulta) {
			voltarDoManual();
		}
	}

	// ------------------------------------------------------------------
	// Configurações
	// ------------------------------------------------------------------

	public void mudarVolume(int volume) {
		Config.setVolume(volume);
	}

	/** Liga ou desliga o tema escuro e manda a janela refazer as telas com as cores novas. */
	public void alternarTema() {
		Config.setNoturno(!Config.isNoturno());
		Config.salvar();
		janela.reconstruirTelas();
	}

	public void aoFecharJanela() {
		Config.salvar();
		Som.parar();
	}

	public void sair() {
		aoFecharJanela();
		System.exit(0);
	}
}
