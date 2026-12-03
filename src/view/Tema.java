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
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.RenderingHints;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;

import model.Config;

/**
 * Todas as cores e fontes do jogo ficam aqui. Cada cor tem uma versão clara
 * (azul hospitalar suave) e uma noturna, escolhida por {@link Config#noturno}.
 */
public final class Tema {

	private Tema() {
	}

	private static boolean n() {
		return Config.isNoturno();
	}

	private static Color cor(int dia, int noite) {
		return new Color(n() ? noite : dia);
	}

	public static Color fundoTopo() {
		return cor(0xEAF4FA, 0x0E1B2B);
	}

	public static Color fundoBase() {
		return cor(0xCFE6F3, 0x17304A);
	}

	public static Color painel() {
		return cor(0xFFFFFF, 0x1B2F47);
	}

	public static Color texto() {
		return cor(0x1F3A4D, 0xE6F2F9);
	}

	public static Color textoSuave() {
		return cor(0x5B7A8E, 0x93B4C9);
	}

	public static Color acento() {
		return cor(0x3F95C6, 0x5BB5E6);
	}

	public static Color acentoEscuro() {
		return cor(0x2B6F9A, 0x3A8FBF);
	}

	public static Color textoSobreAcento() {
		return cor(0xFFFFFF, 0x0A1828);
	}

	public static Color borda() {
		return cor(0x2B4A5E, 0x9CCBE6);
	}

	public static Color sombraBotao() {
		return cor(0xAFCDE0, 0x08121E);
	}

	public static Color detalhe() {
		return cor(0xC6DFEE, 0x1F3A55);
	}

	public static Color desativado() {
		return cor(0xE3ECF1, 0x223A52);
	}

	public static Color acerto() {
		return cor(0x1E8449, 0x58D68D);
	}

	public static Color erro() {
		return cor(0xC0392B, 0xFF7B6B);
	}

	/** Converte uma cor para o formato #RRGGBB (usado no HTML das telas). */
	public static String hex(Color c) {
		return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
	}

	/** Fonte monoespaçada, que lembra os jogos antigos. */
	public static Font fonte(int estilo, int tamanho) {
		return new Font(Font.MONOSPACED, estilo, tamanho);
	}

	/** Cria barras de rolagem com as cores do tema e permite rolar pelo teclado. */
	public static final class Rolagem {

		private static final int PASSO = 48;

		private Rolagem() {
		}

		public static JScrollPane criar(Component conteudo) {
			JScrollPane sp = new JScrollPane(conteudo, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
					JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
			sp.setBorder(null);
			sp.setOpaque(false);
			sp.getViewport().setOpaque(true);
			sp.getViewport().setBackground(Tema.painel());
			JScrollBar barra = sp.getVerticalScrollBar();
			barra.setUI(new BarraUI());
			barra.setPreferredSize(new Dimension(14, 0));
			barra.setUnitIncrement(24);
			return sp;
		}

		/** Rola para cima (direcao negativa) ou para baixo (positiva). */
		public static void rolar(JScrollPane sp, int direcao) {
			JScrollBar barra = sp.getVerticalScrollBar();
			barra.setValue(barra.getValue() + direcao * PASSO);
		}

		private static class BarraUI extends BasicScrollBarUI {

			@Override
			protected JButton createDecreaseButton(int orientation) {
				return botaoVazio();
			}

			@Override
			protected JButton createIncreaseButton(int orientation) {
				return botaoVazio();
			}

			private JButton botaoVazio() {
				JButton b = new JButton();
				b.setPreferredSize(new Dimension(0, 0));
				b.setMinimumSize(new Dimension(0, 0));
				b.setMaximumSize(new Dimension(0, 0));
				return b;
			}

			@Override
			protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
				g.setColor(Tema.fundoTopo());
				g.fillRect(r.x, r.y, r.width, r.height);
			}

			@Override
			protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
				if (r.isEmpty()) {
					return;
				}
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(Tema.acento());
				g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
				g2.dispose();
			}
		}
	}
}
