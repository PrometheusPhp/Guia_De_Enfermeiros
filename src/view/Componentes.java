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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.function.IntConsumer;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Componentes visuais do jogo (botões, cartões, molduras, barra de volume...),
 * todos desenhados à mão no estilo pixel art e reunidos numa só classe.
 */
public final class Componentes {

	private Componentes() {
	}

	/**
	 * Moldura das caixas do jogo, no estilo das janelas de diálogo dos jogos antigos:
	 * borda grossa com os cantos cortados, uma linha fina por dentro (borda dupla) e sombra.
	 */
	public static final class Moldura {

		/** Tamanho do corte nos cantos, em pixels. */
		private static final int CORTE = 5;
		/** Distância da linha interna até a borda. */
		private static final int RECUO = 6;

		private Moldura() {
		}

		/** Retângulo com os cantos cortados. */
		private static Shape forma(double x, double y, double w, double h, double c) {
			Path2D p = new Path2D.Double();
			p.moveTo(x + c, y);
			p.lineTo(x + w - c, y);
			p.lineTo(x + w, y + c);
			p.lineTo(x + w, y + h - c);
			p.lineTo(x + w - c, y + h);
			p.lineTo(x + c, y + h);
			p.lineTo(x, y + h - c);
			p.lineTo(x, y + c);
			p.closePath();
			return p;
		}

		/**
		 * Desenha uma caixa completa: sombra (se houver), fundo, linha interna e borda.
		 * A sombra é desenhada deslocada em (sombra, sombra) pixels.
		 */
		public static void desenhar(Graphics2D g, int x, int y, int w, int h, Color fundo, Color borda, Color linhaInterna,
				Color corSombra, int sombra) {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
			if (corSombra != null) {
				g.setColor(corSombra);
				g.fill(forma(x + sombra, y + sombra, w, h, CORTE));
			}
			g.setColor(fundo);
			g.fill(forma(x, y, w, h, CORTE));

			// linha interna (a "borda dupla")
			g.setColor(linhaInterna);
			g.setStroke(new BasicStroke(1));
			g.draw(forma(x + RECUO, y + RECUO, w - 2 * RECUO - 1, h - 2 * RECUO - 1, CORTE - 2));

			// borda externa
			g.setColor(borda);
			g.setStroke(new BasicStroke(3));
			g.draw(forma(x + 1.5, y + 1.5, w - 3, h - 3, CORTE));
		}

		/** Borda para colocar em volta de outro componente (usada na cena da consulta). */
		public static class Borda implements Border {

			private static final int ESPESSURA = 10;

			@Override
			public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
				Shape externa = forma(x, y, w, h, CORTE);
				g2.setColor(Tema.painel());
				g2.fill(externa);
				g2.setColor(Tema.detalhe());
				g2.setStroke(new BasicStroke(1));
				g2.draw(forma(x + RECUO, y + RECUO, w - 2 * RECUO - 1, h - 2 * RECUO - 1, CORTE - 2));
				g2.setColor(Tema.borda());
				g2.setStroke(new BasicStroke(3));
				g2.draw(forma(x + 1.5, y + 1.5, w - 3, h - 3, CORTE));
				g2.dispose();
			}

			@Override
			public Insets getBorderInsets(Component c) {
				return new Insets(ESPESSURA, ESPESSURA, ESPESSURA, ESPESSURA);
			}

			@Override
			public boolean isBorderOpaque() {
				return false;
			}
		}
	}

	/** Painel em forma de "cartão": fundo do tema, borda grossa e sombra. */
	public static class Cartao extends JPanel {

		private static final long serialVersionUID = 1L;
		private static final int SOMBRA = 5;

		public Cartao(LayoutManager layout, int margem) {
			super(layout);
			setOpaque(false);
			setBorder(new EmptyBorder(margem, margem, margem + SOMBRA, margem + SOMBRA));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			Moldura.desenhar(g2, 0, 0, getWidth() - SOMBRA, getHeight() - SOMBRA, Tema.painel(), Tema.borda(),
					Tema.detalhe(), Tema.sombraBotao(), SOMBRA);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	/**
	 * Botão desenhado pelo próprio jogo: borda grossa, sombra e destaque quando está
	 * selecionado (pelo teclado ou pelo mouse). Usa as cores do {@link Tema}.
	 */
	public static class BotaoJogo extends JButton {

		private static final long serialVersionUID = 1L;
		private static final int SOMBRA = 4;

		private boolean selecionado = false;

		public BotaoJogo(String texto, int largura, int altura) {
			super(texto);
			setFont(Tema.fonte(java.awt.Font.BOLD, 16));
			setFocusable(false); // o foco do teclado é controlado pelo jogo, não pelo Swing
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setOpaque(false);
			Dimension d = new Dimension(largura, altura);
			setPreferredSize(d);
			setMinimumSize(d);
			setMaximumSize(d);
		}

		public void setSelecionado(boolean selecionado) {
			if (this.selecionado != selecionado) {
				this.selecionado = selecionado;
				repaint();
			}
		}

		public boolean isSelecionado() {
			return selecionado;
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
			int w = getWidth() - SOMBRA;
			int h = getHeight() - SOMBRA;
			boolean ativo = isEnabled();
			boolean apertado = ativo && getModel().isPressed();
			int desloca = apertado ? SOMBRA - 1 : 0; // o botão "afunda" quando é apertado

			Color fundo;
			if (!ativo) {
				fundo = Tema.desativado();
			} else if (selecionado) {
				fundo = Tema.acento();
			} else {
				fundo = Tema.painel();
			}
			Color interna = selecionado && ativo ? new Color(255, 255, 255, 130) : Tema.detalhe();
			Moldura.desenhar(g2, desloca, desloca, w, h, fundo, ativo ? Tema.borda() : Tema.textoSuave(), interna,
					apertado ? null : Tema.sombraBotao(), SOMBRA);

			// texto
			Color corTexto = !ativo ? Tema.textoSuave() : selecionado ? Tema.textoSobreAcento() : Tema.texto();
			g2.setColor(corTexto);
			g2.setFont(getFont());
			FontMetrics fm = g2.getFontMetrics();
			String texto = getText();
			int x = desloca + (w - fm.stringWidth(texto)) / 2;
			int y = desloca + (h - fm.getHeight()) / 2 + fm.getAscent();
			g2.drawString(texto, x, y);

			// setinha de seleção, à esquerda
			if (selecionado && ativo) {
				int cy = desloca + h / 2;
				int cx = desloca + 14;
				g2.fillPolygon(new int[] { cx, cx, cx + 8 }, new int[] { cy - 6, cy + 6, cy }, 3);
			}
			g2.dispose();
		}
	}

	/** Barra de volume (0 a 100) que se ajusta com o mouse ou pelo teclado. */
	public static class BarraVolume extends JComponent {

		private static final long serialVersionUID = 1L;

		private int valor;
		private boolean selecionada = false;
		private final IntConsumer aoMudar;

		public BarraVolume(int valorInicial, IntConsumer aoMudar) {
			this(valorInicial, 420, aoMudar);
		}

		public BarraVolume(int valorInicial, int largura, IntConsumer aoMudar) {
			this.valor = valorInicial;
			this.aoMudar = aoMudar;
			Dimension d = new Dimension(largura, 56);
			setPreferredSize(d);
			setMaximumSize(d);
			setMinimumSize(d);

			MouseAdapter mouse = new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e) {
					definirPeloMouse(e.getX());
				}

				@Override
				public void mouseDragged(MouseEvent e) {
					definirPeloMouse(e.getX());
				}
			};
			addMouseListener(mouse);
			addMouseMotionListener(mouse);
		}

		private int margem() {
			return 16;
		}

		private void definirPeloMouse(int x) {
			int ini = margem();
			int larg = getWidth() - 2 * margem();
			double p = (x - ini) / (double) larg;
			definir((int) Math.round(Math.max(0, Math.min(1, p)) * 100));
		}

		public int getValor() {
			return valor;
		}

		/** Muda o valor (0 a 100) e avisa quem estiver ouvindo, se mudou. */
		public void definir(int novo) {
			novo = Math.max(0, Math.min(100, novo));
			if (novo != valor) {
				valor = novo;
				repaint();
				aoMudar.accept(valor);
			}
		}

		/** Ajusta o valor mostrado sem avisar ninguém (usado para sincronizar duas barras). */
		public void sincronizar(int novo) {
			novo = Math.max(0, Math.min(100, novo));
			if (novo != valor) {
				valor = novo;
				repaint();
			}
		}

		public void setSelecionada(boolean s) {
			if (selecionada != s) {
				selecionada = s;
				repaint();
			}
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int ini = margem();
			int larg = getWidth() - 2 * margem();
			int cy = getHeight() / 2;
			int altura = 14;

			// trilha
			g2.setColor(Tema.desativado());
			g2.fillRoundRect(ini, cy - altura / 2, larg, altura, altura, altura);
			// parte preenchida
			int cheio = (int) Math.round(larg * valor / 100.0);
			g2.setColor(Tema.acento());
			g2.fillRoundRect(ini, cy - altura / 2, Math.max(cheio, altura), altura, altura, altura);
			g2.setStroke(new BasicStroke(2));
			g2.setColor(Tema.borda());
			g2.drawRoundRect(ini, cy - altura / 2, larg, altura, altura, altura);

			// botão deslizante
			int kx = ini + cheio;
			int kw = 18;
			int kh = selecionada ? 36 : 30;
			g2.setColor(selecionada ? Tema.acento() : Tema.painel());
			g2.fillRoundRect(kx - kw / 2, cy - kh / 2, kw, kh, 8, 8);
			g2.setStroke(new BasicStroke(3));
			g2.setColor(Tema.borda());
			g2.drawRoundRect(kx - kw / 2, cy - kh / 2, kw, kh, 8, 8);
			g2.dispose();
		}
	}
}
