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

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JPanel;

import controller.Controlador;
import view.TelaMenu.TelaConfirma;
import view.TelaMenu.TelaModo;

/**
 * Janela principal (a View): guarda as telas em um CardLayout e troca de uma para outra
 * pelo nome: MENU, MODO, MANUAL, INSTRUCOES, SONS, CONSULTA, RESULTADO e CONFIRMA.
 * Não tem regra de jogo: as telas avisam o Controlador e ele decide o que fazer.
 */
public class Janela extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final int LARGURA = 840;
	private static final int ALTURA = 660;

	private final Controlador controlador;
	private final CardLayout cartoes = new CardLayout();
	private final JPanel raiz = new JPanel(cartoes);
	private final Map<String, TelaBase> telas = new HashMap<>();
	private String telaAtual = "MENU";

	public Janela(Controlador controlador) {
		super("Treinamento de Enfermagem");
		this.controlador = controlador;

		add(raiz);
		construirTelas();

		setDefaultCloseOperation(EXIT_ON_CLOSE);
		raiz.setPreferredSize(new Dimension(LARGURA, ALTURA));
		pack();
		setResizable(false);
		setLocationRelativeTo(null);

		// Interceptador de teclado: recebe as teclas antes de qualquer componente.
		// Assim o TAB (que o Swing usaria para mudar o foco) vira o atalho do Manual.
		KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(this::tratarTecla);

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				controlador.aoFecharJanela();
			}
		});
	}

	/** Cria todas as telas (de novo, quando o tema muda, para pegar as cores novas). */
	private void construirTelas() {
		raiz.removeAll();
		telas.clear();
		adicionar("MENU", new TelaMenu(controlador));
		adicionar("MODO", new TelaModo(controlador));
		adicionar("MANUAL", new TelaManual(controlador));
		adicionar("INSTRUCOES", new TelaInstrucoes(controlador));
		adicionar("SONS", new TelaSons(controlador));
		adicionar("CONSULTA", new TelaConsulta(controlador));
		adicionar("RESULTADO", new TelaResultado(controlador));
		adicionar("CONFIRMA", new TelaConfirma(controlador));
	}

	private void adicionar(String nome, TelaBase tela) {
		telas.put(nome, tela);
		raiz.add(tela, nome);
	}

	public void mostrar(String nome) {
		telaAtual = nome;
		cartoes.show(raiz, nome);
		telas.get(nome).aoMostrar();
	}

	public String getTelaAtual() {
		return telaAtual;
	}

	public TelaConsulta getConsulta() {
		return (TelaConsulta) telas.get("CONSULTA");
	}

	public TelaResultado getResultado() {
		return (TelaResultado) telas.get("RESULTADO");
	}

	public TelaConfirma getConfirma() {
		return (TelaConfirma) telas.get("CONFIRMA");
	}

	/** Refaz todas as telas (usado quando o tema claro/escuro muda) e volta ao menu. */
	public void reconstruirTelas() {
		int selecao = ((TelaMenu) telas.get("MENU")).getSelecao();
		construirTelas();
		mostrar("MENU");
		((TelaMenu) telas.get("MENU")).restaurarSelecao(selecao);
		raiz.revalidate();
		raiz.repaint();
	}

	/**
	 * Teclado global. O TAB é entregue ao Controlador (ele sabe a regra do Manual) e nunca
	 * muda o foco do Swing. As demais teclas vão para a tela que está aberta.
	 */
	private boolean tratarTecla(KeyEvent e) {
		// só vale se a janela do jogo está ativa
		if (KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow() != this) {
			return false;
		}

		boolean tab = e.getKeyCode() == KeyEvent.VK_TAB || e.getKeyChar() == '\t';
		if (tab) {
			if (e.getID() == KeyEvent.KEY_PRESSED) {
				controlador.aoApertarTab();
			}
			return true;
		}

		if (e.getID() == KeyEvent.KEY_PRESSED) {
			return telas.get(telaAtual).tecla(e);
		}
		return false;
	}
}
