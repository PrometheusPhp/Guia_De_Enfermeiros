/*
 * Projeto Game POO - Turma TI29
 * Guia de Enfermeiros (Treinamento de Enfermagem)
 *
 * Camada MVC: VIEW
 *
 * Equipe: Bruno Amaral dos Santos, Fernando Bitencourt Silveira, Daniel Antunes
 *
 * NOTA - Criador do jogo: Bruno Amaral dos Santos
 */
package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Random;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import controller.Controlador;
import model.Config;
import model.Partida;
import view.Componentes.BotaoJogo;
import view.Componentes.Cartao;

/** Tela inicial: emblema, botões, recordes e uma dica. */
public class TelaMenu extends TelaBase {

	private static final long serialVersionUID = 1L;

	// Dicas provisórias de segurança: conferir/trocar com a enfermeira.
	private static final String[] DICAS = { "Higienize as mãos antes e depois de cada atendimento.",
			"Confira o nome do paciente antes de qualquer medicação.",
			"Em caso de dúvida sobre um remédio, consulte o Manual.",
			"Leia o rótulo do medicamento com atenção antes de usar." };

	private final BotaoJogo btnNoturno;
	private final JLabel lblRecordes;
	private final JLabel lblDica;
	private final Random sorteio = new Random();

	public TelaMenu(Controlador controlador) {
		super(controlador, new BorderLayout());

		JPanel centro = new JPanel();
		centro.setOpaque(false);
		centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
		centro.add(Box.createVerticalGlue());

		centro.add(rotulo("Escolha o medicamento certo para cada paciente", 14, false, Tema.textoSuave()));
		centro.add(Box.createRigidArea(new Dimension(0, 18)));

		int largura = 320;
		int altura = 48;
		int espaco = 6;
		centro.add(botao("Iniciar", largura, altura, () -> controlador.mostrar("MODO")));
		centro.add(Box.createRigidArea(new Dimension(0, espaco)));
		centro.add(botao("Manual de Remédios", largura, altura, () -> controlador.abrirManual("MENU")));
		centro.add(Box.createRigidArea(new Dimension(0, espaco)));
		centro.add(botao("Instruções", largura, altura, () -> controlador.mostrar("INSTRUCOES")));
		centro.add(Box.createRigidArea(new Dimension(0, espaco)));
		centro.add(botao("Sons", largura, altura, () -> controlador.mostrar("SONS")));
		centro.add(Box.createRigidArea(new Dimension(0, espaco)));
		btnNoturno = botao(textoNoturno(), largura, altura, controlador::alternarTema);
		centro.add(btnNoturno);
		centro.add(Box.createRigidArea(new Dimension(0, espaco)));
		centro.add(botao("Sair", largura, altura, controlador::sair));

		centro.add(Box.createRigidArea(new Dimension(0, 14)));
		lblRecordes = rotulo("", 13, true, Tema.acentoEscuro());
		centro.add(lblRecordes);
		centro.add(Box.createVerticalGlue());
		add(centro, BorderLayout.CENTER);

		// Rodapé: dica à esquerda e o nome do jogo no canto inferior direito
		JPanel rodape = new JPanel(new BorderLayout());
		rodape.setOpaque(false);
		rodape.setBorder(new EmptyBorder(0, 20, 14, 20));

		lblDica = new JLabel();
		lblDica.setFont(Tema.fonte(java.awt.Font.PLAIN, 12));
		lblDica.setForeground(Tema.acentoEscuro());
		rodape.add(lblDica, BorderLayout.WEST);

		JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		direita.setOpaque(false);
		JLabel nome = new JLabel("Treinamento de Enfermagem");
		nome.setFont(Tema.fonte(java.awt.Font.BOLD, 15));
		nome.setForeground(Tema.acentoEscuro());
		direita.add(nome);
		rodape.add(direita, BorderLayout.EAST);
		add(rodape, BorderLayout.SOUTH);
	}

	private String textoNoturno() {
		return "Tema escuro: " + (Config.isNoturno() ? "Ligado" : "Desligado");
	}

	@Override
	public void aoMostrar() {
		selecionar(sel, false); // o cursor continua no botão em que estava
		lblRecordes.setText("Recorde  Normal: " + Config.texto(Partida.Modo.NORMAL, Config.melhor(Partida.Modo.NORMAL))
				+ "  Avançado: " + Config.texto(Partida.Modo.AVANCADO, Config.melhor(Partida.Modo.AVANCADO)));
		lblDica.setText("Dica: " + DICAS[sorteio.nextInt(DICAS.length)]);
	}

	/** Mantém a seleção no mesmo botão depois de trocar o tema. */
	public void restaurarSelecao(int indice) {
		selecionar(indice, false);
	}

	public int getSelecao() {
		return sel;
	}

	@Override
	protected void aoVoltar() {
		// no menu inicial o ESC não faz nada
	}

	/** Escolha entre o modo Normal e o Avançado. */
	public static class TelaModo extends TelaBase {

		private static final long serialVersionUID = 1L;

		public TelaModo(Controlador controlador) {
			super(controlador, null);
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

			add(Box.createVerticalGlue());
			add(rotulo("Escolha o modo", 30, true, Tema.texto()));
			add(Box.createRigidArea(new Dimension(0, 30)));

			add(botao("Normal", 320, 52, () -> controlador.iniciarPartida(Partida.Modo.NORMAL)));
			add(Box.createRigidArea(new Dimension(0, 6)));
			add(rotulo("Pode abrir o Manual com TAB durante a consulta", 13, false, Tema.textoSuave()));
			add(rotulo("e vê os acertos e erros no final", 13, false, Tema.textoSuave()));

			add(Box.createRigidArea(new Dimension(0, 24)));
			add(botao("Avançado", 320, 52, () -> controlador.iniciarPartida(Partida.Modo.AVANCADO)));
			add(Box.createRigidArea(new Dimension(0, 6)));
			add(rotulo("Sem Manual durante a consulta", 13, false, Tema.textoSuave()));
			add(rotulo("acerte para chegar à saída; erre e você recua", 13, false, Tema.textoSuave()));

			add(Box.createRigidArea(new Dimension(0, 30)));
			add(botao("Voltar", 320, 48, () -> controlador.mostrar("MENU")));
			add(Box.createVerticalGlue());
		}

		@Override
		protected void aoVoltar() {
			controlador.mostrar("MENU");
		}
	}

	/** Pergunta de confirmação com Sim e Não (usada para abandonar a partida). */
	public static class TelaConfirma extends TelaBase {

		private static final long serialVersionUID = 1L;

		private final JLabel lblPergunta;
		private Runnable aoSim = () -> {
		};
		private Runnable aoNao = () -> {
		};

		public TelaConfirma(Controlador controlador) {
			super(controlador, null);
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			colunas = 2;

			add(Box.createVerticalGlue());
			Cartao cartao = new Cartao(null, 0);
			cartao.setLayout(new BoxLayout(cartao, BoxLayout.Y_AXIS));
			cartao.setBorder(new javax.swing.border.EmptyBorder(26, 40, 31, 45));
			cartao.setAlignmentX(Component.CENTER_ALIGNMENT);
			cartao.setMaximumSize(new Dimension(560, 220));

			lblPergunta = rotulo("Tem certeza?", 20, true, Tema.texto());
			cartao.add(lblPergunta);
			cartao.add(Box.createRigidArea(new Dimension(0, 22)));

			JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
			botoes.setOpaque(false);
			botoes.add(botao("Sim", 150, 48, () -> aoSim.run()));
			botoes.add(botao("Não", 150, 48, () -> aoNao.run()));
			cartao.add(botoes);
			add(cartao);
			add(Box.createVerticalGlue());
		}

		/** Prepara a pergunta. A seleção começa no "Não", que é o mais seguro. */
		public void perguntar(String texto, Runnable sim, Runnable nao) {
			lblPergunta.setText(texto);
			aoSim = sim;
			aoNao = nao;
		}

		@Override
		public void aoMostrar() {
			selecionar(1, false);
		}

		@Override
		protected void aoVoltar() {
			aoNao.run();
		}
	}
}
