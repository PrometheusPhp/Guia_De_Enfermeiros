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
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import controller.Controlador;
import model.BancoDeDados.Medicamento;
import model.Partida;
import view.Componentes.BotaoJogo;
import view.Componentes.Cartao;
import view.Componentes.Moldura;

/**
 * Tela da consulta: a cena em pixel arte, a fala do paciente e as 5 opções de
 * medicação. As opções são escolhidas com W A S D / setas + Enter, com as teclas
 * 1 a 5 ou com o mouse.
 */
public class TelaConsulta extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final Cena cena = new Cena();
	private final JLabel lblProgresso = new JLabel();
	private final JLabel lblDica = new JLabel();
	private final JTextArea txtFala = new JTextArea(3, 30);
	private final BotaoJogo[] opcoes = new BotaoJogo[Partida.NUM_OPCOES];
	private Timer relogio; // controla as transições (tela preta etc.)

	public TelaConsulta(Controlador controlador) {
		super(controlador, new BorderLayout(10, 10));
		colunas = 2;
		setCenario(false); // aqui as caixas ocupam a tela toda: o hospital só atrapalharia
		setBorder(new EmptyBorder(14, 30, 12, 30));

		// Topo: progresso e botão Menu
		JPanel topo = new JPanel(new BorderLayout());
		topo.setOpaque(false);
		lblProgresso.setFont(Tema.fonte(java.awt.Font.BOLD, 18));
		lblProgresso.setForeground(Tema.texto());
		topo.add(lblProgresso, BorderLayout.WEST);
		BotaoJogo menu = new BotaoJogo("Menu (ESC)", 150, 38);
		menu.addActionListener(e -> controlador.perguntarAbandonar());
		topo.add(menu, BorderLayout.EAST);
		add(topo, BorderLayout.NORTH);

		// Centro: cena, fala e opções
		JPanel centro = new JPanel(new BorderLayout(10, 10));
		centro.setOpaque(false);

		JPanel moldura = new JPanel(new BorderLayout());
		moldura.setOpaque(false);
		moldura.setBorder(new Moldura.Borda());
		moldura.add(cena, BorderLayout.CENTER);
		centro.add(moldura, BorderLayout.NORTH);

		JPanel baixo = new JPanel(new BorderLayout(10, 10));
		baixo.setOpaque(false);

		txtFala.setEditable(false);
		txtFala.setFocusable(false);
		txtFala.setLineWrap(true);
		txtFala.setWrapStyleWord(true);
		txtFala.setFont(Tema.fonte(java.awt.Font.BOLD, 18));
		txtFala.setForeground(Tema.texto());
		txtFala.setOpaque(false);
		Cartao caixaFala = new Cartao(new BorderLayout(), 10);
		caixaFala.add(txtFala, BorderLayout.CENTER);
		caixaFala.setPreferredSize(new Dimension(100, 108));
		baixo.add(caixaFala, BorderLayout.NORTH);

		JPanel grade = new JPanel(new GridLayout(3, 2, 8, 6));
		grade.setOpaque(false);
		for (int k = 0; k < opcoes.length; k++) {
			final int indice = k;
			opcoes[k] = botao("", 100, 46, () -> escolher(indice));
			opcoes[k].setEnabled(false);
			grade.add(opcoes[k]);
		}
		JPanel vazio = new JPanel();
		vazio.setOpaque(false);
		grade.add(vazio);
		baixo.add(grade, BorderLayout.CENTER);

		centro.add(baixo, BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);

		lblDica.setFont(Tema.fonte(java.awt.Font.PLAIN, 13));
		lblDica.setForeground(Tema.textoSuave());
		add(lblDica, BorderLayout.SOUTH);
	}

	/** Começa uma nova partida. */
	public void iniciar() {
		boolean avancado = partida().getModo() == Partida.Modo.AVANCADO;
		cena.setModoAvancado(avancado); // no avançado a enfermeira começa no canto direito
		mostrarConsulta();
	}

	/** Pára as transições (usado ao abandonar a partida). */
	public void parar() {
		if (relogio != null) {
			relogio.stop();
		}
	}

	@Override
	public void aoMostrar() {
		// Ao voltar do Manual (TAB) a consulta continua do ponto em que estava.
	}

	private Partida partida() {
		return controlador.getPartida();
	}

	/**
	 * Prepara a consulta atual. Na 1ª consulta: você sozinho no consultório, depois
	 * a tela fica preta e o paciente aparece. Nas outras, só a tela preta.
	 */
	public void mostrarConsulta() {
		Partida p = partida();
		int i = p.getConsultaAtual();
		if (p.getModo() == Partida.Modo.NORMAL) {
			lblProgresso.setText("Consulta " + (i + 1) + " de " + Partida.TOTAL);
		} else {
			lblProgresso.setText("Consulta " + (i + 1));
		}

		if (p.getModo() == Partida.Modo.NORMAL) {
			lblDica.setText("Modo normal: TAB abre o Manual  ·  W A S D / setas + Enter, ou 1 a 5");
		} else {
			lblDica.setText("Avançado: acerto avança, erro recua  ·  sem Manual  ·  W A S D + Enter, 1 a 5");
		}

		cena.sortearAparencia();
		limparOpcoes();

		if (i == 0) {
			cena.setPreto(false);
			cena.setPacienteVisivel(false);
			txtFala.setText("Você está no consultório.\nUm paciente está chegando...");
			agendar(1500, this::apagarTela);
		} else {
			apagarTela();
		}
	}

	/** A tela fica preta por um instante (o paciente "chega"). */
	private void apagarTela() {
		cena.setPacienteVisivel(false);
		cena.setPreto(true);
		txtFala.setText("");
		limparOpcoes();
		agendar(800, this::pacienteChegou);
	}

	/** A tela volta e o paciente aparece, contando o sintoma. */
	private void pacienteChegou() {
		Partida p = partida();
		int i = p.getConsultaAtual();
		cena.setPreto(false);
		cena.setPacienteVisivel(true);
		txtFala.setText(p.getPaciente(i).toUpperCase() + ":\n\"" + p.getCaso(i).getFala() + "\"");

		List<Medicamento> ops = p.getOpcoes(i);
		for (int k = 0; k < opcoes.length; k++) {
			opcoes[k].setText((k + 1) + ". " + ops.get(k).getNome());
			opcoes[k].setEnabled(true);
		}
		selecionar(0, false);
	}

	private void limparOpcoes() {
		for (BotaoJogo b : opcoes) {
			b.setText("");
			b.setEnabled(false);
			b.setSelecionado(false);
		}
	}

	private void agendar(int milissegundos, Runnable acao) {
		parar();
		relogio = new Timer(milissegundos, e -> acao.run());
		relogio.setRepeats(false);
		relogio.start();
	}

	/** O jogador escolheu uma opção: quem decide o que acontece é o Controlador. */
	private void escolher(int indice) {
		controlador.responder(indice);
	}

	/**
	 * Chamado pelo Controlador depois que a resposta foi registrada no Model. No modo avançado
	 * a enfermeira anda (ou recua) uma casa antes de seguir; no normal segue direto.
	 */
	public void aoResponder() {
		Partida p = partida();
		if (p.getModo() == Partida.Modo.AVANCADO) {
			limparOpcoes();
			cena.irParaPosicao(p.getPosicao(), true);
			agendar(1000, controlador::proximoPasso);
		} else {
			controlador.proximoPasso();
		}
	}

	@Override
	public boolean tecla(KeyEvent e) {
		int k = e.getKeyCode();
		int numero = -1;
		if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_5) {
			numero = k - KeyEvent.VK_1;
		} else if (k >= KeyEvent.VK_NUMPAD1 && k <= KeyEvent.VK_NUMPAD5) {
			numero = k - KeyEvent.VK_NUMPAD1;
		}
		if (numero >= 0) {
			if (opcoes[numero].isEnabled()) {
				selecionar(numero, false);
				opcoes[numero].doClick(0);
			}
			return true;
		}
		return super.tecla(e);
	}

	@Override
	protected void aoVoltar() {
		controlador.perguntarAbandonar();
	}
}
