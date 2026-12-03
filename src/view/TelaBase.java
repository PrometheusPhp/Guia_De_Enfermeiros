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

import java.awt.Color;
import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import controller.Controlador;
import view.Componentes.BotaoJogo;

/**
 * Base de todas as telas. Guarda a lista de botões e controla a seleção por teclado
 * (W A S D e setas), pelo mouse e o som de seleção.
 */
public abstract class TelaBase extends FundoHospital {

	private static final long serialVersionUID = 1L;

	protected final Controlador controlador;
	protected final List<BotaoJogo> itens = new ArrayList<>();
	protected int sel = 0;
	/** Quantos botões por linha (1 = lista vertical). */
	protected int colunas = 1;

	protected TelaBase(Controlador controlador, LayoutManager layout) {
		super(layout);
		this.controlador = controlador;
	}

	/** Chamado toda vez que a tela aparece. */
	public void aoMostrar() {
		selecionar(0, false);
	}

	/** Chamado quando a pessoa aperta ESC. */
	protected void aoVoltar() {
	}

	/** Cria um botão que faz parte da navegação por teclado. */
	protected BotaoJogo botao(String texto, int largura, int altura, Runnable acao) {
		BotaoJogo b = new BotaoJogo(texto, largura, altura);
		b.setAlignmentX(Component.CENTER_ALIGNMENT);
		b.addActionListener(e -> acao.run());
		registrar(b);
		return b;
	}

	protected void registrar(BotaoJogo b) {
		itens.add(b);
		final int indice = itens.size() - 1;
		// só reage quando o mouse se MOVE sobre o botão: assim um mouse parado em cima de
		// um botão não atrapalha quem joga pelo teclado
		b.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				selecionar(indice, true);
			}
		});
	}

	protected void selecionar(int i, boolean comSom) {
		if (i < 0 || i >= itens.size() || !itens.get(i).isEnabled()) {
			return;
		}
		boolean mudou = (i != sel);
		for (int k = 0; k < itens.size(); k++) {
			itens.get(k).setSelecionado(k == i);
		}
		sel = i;
		if (mudou && comSom) {
			Som.selecao();
		}
	}

	/** Move a seleção. dx = colunas (A/D), dy = linhas (W/S). */
	protected void mover(int dx, int dy) {
		int n = itens.size();
		if (n == 0) {
			return;
		}
		int novo;
		if (colunas <= 1) {
			if (dy == 0) {
				return;
			}
			novo = ((sel + dy) % n + n) % n; // dá a volta nas pontas
		} else {
			int col = sel % colunas + dx;
			int lin = sel / colunas + dy;
			if (col < 0 || col >= colunas || lin < 0) {
				return;
			}
			novo = lin * colunas + col;
			if (novo >= n) {
				if (dy > 0 && lin * colunas < n) {
					novo = n - 1; // última linha incompleta
				} else {
					return;
				}
			}
		}
		selecionar(novo, true);
	}

	protected void ativar() {
		if (sel >= 0 && sel < itens.size()) {
			itens.get(sel).doClick(0);
		}
	}

	/** Trata uma tecla apertada. Devolve true se a tela usou a tecla. */
	public boolean tecla(KeyEvent e) {
		switch (e.getKeyCode()) {
		case KeyEvent.VK_UP:
		case KeyEvent.VK_W:
			mover(0, -1);
			return true;
		case KeyEvent.VK_DOWN:
		case KeyEvent.VK_S:
			mover(0, 1);
			return true;
		case KeyEvent.VK_LEFT:
		case KeyEvent.VK_A:
			mover(-1, 0);
			return true;
		case KeyEvent.VK_RIGHT:
		case KeyEvent.VK_D:
			mover(1, 0);
			return true;
		case KeyEvent.VK_ENTER:
		case KeyEvent.VK_SPACE:
			ativar();
			return true;
		case KeyEvent.VK_ESCAPE:
			aoVoltar();
			return true;
		default:
			return false;
		}
	}

	// ------------------------------------------------------------------
	// Auxiliares para montar as telas
	// ------------------------------------------------------------------

	protected JLabel rotulo(String texto, int tamanho, boolean negrito, Color cor) {
		JLabel l = new JLabel(texto, SwingConstants.CENTER);
		l.setFont(Tema.fonte(negrito ? java.awt.Font.BOLD : java.awt.Font.PLAIN, tamanho));
		l.setForeground(cor);
		l.setAlignmentX(Component.CENTER_ALIGNMENT);
		return l;
	}
}
