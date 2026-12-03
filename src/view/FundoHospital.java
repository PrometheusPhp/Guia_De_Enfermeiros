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

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

/**
 * Plano de fundo das telas: degradê azul suave, um padrão discreto de cruzes, um hospital
 * em pixel arte no canto inferior direito e uma linha de batimento cardíaco que se move
 * devagar (animação).
 */
public class FundoHospital extends JPanel {

	private static final long serialVersionUID = 1L;

	private boolean cenario = true;

	public FundoHospital(LayoutManager layout) {
		super(layout);
	}

	/** Liga ou desliga o hospital em pixel arte (a tela da consulta não usa). */
	public void setCenario(boolean cenario) {
		this.cenario = cenario;
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int w = getWidth();
		int h = getHeight();

		// degradê
		g2.setPaint(new GradientPaint(0, 0, Tema.fundoTopo(), 0, h, Tema.fundoBase()));
		g2.fillRect(0, 0, w, h);

		// padrão de cruzes pequenas
		g2.setColor(Tema.detalhe());
		int passo = 44;
		for (int linha = 0, y = 22; y < h; linha++, y += passo) {
			int deslocamento = (linha % 2 == 0) ? 0 : passo / 2;
			for (int x = 22 + deslocamento; x < w + passo; x += passo) {
				g2.fillRect(x - 1, y - 6, 3, 13);
				g2.fillRect(x - 6, y - 1, 13, 3);
			}
		}

		// hospital em pixel arte, no canto inferior direito (ampliado sem suavização)
		if (cenario) {
			int lw = CenarioHospital.LARGURA * CenarioHospital.ESCALA;
			int lh = CenarioHospital.ALTURA * CenarioHospital.ESCALA;
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
			g2.drawImage(CenarioHospital.imagem(false), w - lw, h - lh, lw, lh, null);
		}

		g2.dispose();
	}

	/**
	 * Cenário em pixel arte: um hospital com ambulância e árvores, para o fundo das telas.
	 * É desenhado numa imagem pequena (210 x 165) e ampliado 4 vezes sem suavização.
	 * Existe uma versão de dia e uma de noite (com janelas acesas, lua e estrelas).
	 *
	 * Tudo fica nas laterais, para não ficar atrás dos botões do centro da janela.
	 */
	public static final class CenarioHospital {

		public static final int LARGURA = 210;
		public static final int ALTURA = 165;
		public static final int ESCALA = 4;
		private static final int SOLO = 148; // linha do chão

		private static BufferedImage dia;
		private static BufferedImage noite;

		private CenarioHospital() {
		}

		/** Devolve a imagem do cenário (guardada para não redesenhar a cada quadro). */
		public static BufferedImage imagem(boolean modoNoturno) {
			if (modoNoturno) {
				if (noite == null) {
					noite = criar(true);
				}
				return noite;
			}
			if (dia == null) {
				dia = criar(false);
			}
			return dia;
		}

		private static Color cor(int rgb) {
			return new Color(rgb);
		}

		private static void ret(Graphics2D g, int x, int y, int w, int h, int rgb) {
			g.setColor(cor(rgb));
			g.fillRect(x, y, w, h);
		}

		/** Retângulo preenchido com contorno de 1 pixel. */
		private static void caixa(Graphics2D g, int x, int y, int w, int h, int fundo, int contorno) {
			ret(g, x, y, w, h, contorno);
			ret(g, x + 1, y + 1, w - 2, h - 2, fundo);
		}

		private static BufferedImage criar(boolean n) {
			BufferedImage img = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = img.createGraphics();

			int contorno = n ? 0x07131F : 0x35566B;
			int parede = n ? 0x2A4A68 : 0xF4F7F9;
			int paredeSombra = n ? 0x203B54 : 0xDCE6EC;
			int telhado = n ? 0x3A6688 : 0x8FB8CE;
			int vidro = n ? 0x2F5775 : 0x9ED0EA;
			int vidroBrilho = n ? 0x5E8FB0 : 0xD3ECF8;
			int aceso = 0xFFE08A;
			int moldura = n ? 0x57829F : 0x5B7F96;
			int vermelho = n ? 0xFF5A5A : 0xD62828;
			int branco = n ? 0xDCEBF5 : 0xFFFFFF;
			int chao = n ? 0x112638 : 0xDCE8EF;
			int chaoLinha = n ? 0x2B4A66 : 0xB5CBD9;
			int copa = n ? 0x1F5A3B : 0x6DB36F;
			int copaSombra = n ? 0x174832 : 0x4C9A55;
			int tronco = n ? 0x4A3626 : 0x8A5A3A;

			// ---- céu: nuvens de dia, lua e estrelas à noite
			if (n) {
				int[][] estrelas = { { 20, 14 }, { 44, 30 }, { 70, 10 }, { 96, 36 }, { 120, 18 }, { 140, 44 },
						{ 160, 12 }, { 30, 56 }, { 58, 70 }, { 14, 84 }, { 196, 60 }, { 180, 40 }, { 200, 20 },
						{ 150, 66 }, { 108, 58 } };
				g.setColor(cor(0xCFE6F7));
				for (int[] e : estrelas) {
					g.fillRect(e[0], e[1], 1, 1);
				}
				g.setColor(cor(0xF4F1D0));
				g.fillOval(180, 16, 14, 14);
				g.setComposite(AlphaComposite.Clear);
				g.fillOval(185, 14, 13, 13); // recorte: forma a lua crescente
				g.setComposite(AlphaComposite.SrcOver);
			} else {
				g.setColor(new Color(255, 255, 255, 200));
				nuvem(g, 22, 40);
				nuvem(g, 164, 30);
				nuvem(g, 190, 62);
			}

			// ---- chão
			ret(g, 0, SOLO, LARGURA, ALTURA - SOLO, chao);
			ret(g, 0, SOLO, LARGURA, 1, contorno);
			for (int x = 4; x < LARGURA; x += 14) {
				ret(g, x, SOLO + 5, 7, 1, chaoLinha);
			}

			// ---- árvores (à esquerda)
			arvore(g, 54, copa, copaSombra, tronco, contorno);
			arbusto(g, 46, copa, copaSombra, contorno);

			// ---- ambulância
			ambulancia(g, 6, 134, n, contorno, vermelho, vidro, branco);

			// ---- hospital
			int bx = 150;
			int by = 86;
			int bw = 58;
			int bh = SOLO - by;
			caixa(g, bx, by, bw, bh, parede, contorno);
			ret(g, bx + bw - 8, by + 1, 7, bh - 1, paredeSombra); // lado em sombra
			ret(g, bx, by, bw, 1, contorno);
			caixa(g, bx - 1, by - 1, bw + 2, 6, telhado, contorno); // telhado

			// placa com a cruz vermelha, em cima do telhado
			caixa(g, 170, 68, 17, 17, branco, contorno);
			ret(g, 177, 71, 3, 11, vermelho);
			ret(g, 173, 75, 11, 3, vermelho);

			// janelas: 4 colunas x 3 andares
			boolean[][] acesa = { { true, false, true, true }, { false, true, true, false }, { true, true, false, true } };
			for (int linha = 0; linha < 3; linha++) {
				for (int col = 0; col < 4; col++) {
					int wx = 154 + col * 13;
					int wy = 95 + linha * 12;
					caixa(g, wx, wy, 9, 8, moldura, contorno);
					int fundoJanela = (n && acesa[linha][col]) ? aceso : vidro;
					ret(g, wx + 1, wy + 1, 7, 6, fundoJanela);
					if (!(n && acesa[linha][col])) {
						ret(g, wx + 1, wy + 1, 3, 1, vidroBrilho);
					}
					ret(g, wx + 4, wy + 1, 1, 6, moldura); // divisória da janela
				}
			}

			// entrada: marquise, porta de vidro e degraus
			caixa(g, 164, 131, 30, 4, vermelho, contorno);
			caixa(g, 170, 135, 18, 13, moldura, contorno);
			ret(g, 171, 136, 7, 12, n ? aceso : vidro);
			ret(g, 180, 136, 7, 12, n ? aceso : vidro);
			ret(g, 178, 136, 2, 12, moldura);
			ret(g, 166, 146, 26, 2, paredeSombra);
			ret(g, 166, 146, 26, 1, contorno);
			// janelas pequenas ao lado da porta
			for (int lado = 0; lado < 2; lado++) {
				int wx = lado == 0 ? 154 : 194;
				caixa(g, wx, 137, 9, 8, moldura, contorno);
				ret(g, wx + 1, 138, 7, 6, n ? aceso : vidro);
			}

			g.dispose();
			return img;
		}

		private static void nuvem(Graphics2D g, int x, int y) {
			g.fillOval(x, y, 18, 8);
			g.fillOval(x + 8, y - 4, 16, 10);
			g.fillOval(x + 16, y, 18, 8);
		}

		private static void arvore(Graphics2D g, int cx, int copa, int copaSombra, int tronco, int contorno) {
			ret(g, cx - 2, SOLO - 14, 4, 14, contorno);
			ret(g, cx - 1, SOLO - 14, 2, 14, tronco);
			g.setColor(cor(contorno));
			g.fillOval(cx - 10, SOLO - 38, 21, 22);
			g.setColor(cor(copa));
			g.fillOval(cx - 9, SOLO - 37, 19, 20);
			g.setColor(cor(copaSombra));
			g.fillOval(cx - 3, SOLO - 30, 12, 12);
			g.setColor(cor(copa));
			g.fillOval(cx - 8, SOLO - 36, 10, 9);
		}

		private static void arbusto(Graphics2D g, int cx, int copa, int copaSombra, int contorno) {
			g.setColor(cor(contorno));
			g.fillOval(cx - 6, SOLO - 8, 13, 10);
			g.setColor(cor(copa));
			g.fillOval(cx - 5, SOLO - 7, 11, 8);
			g.setColor(cor(copaSombra));
			g.fillOval(cx, SOLO - 5, 6, 5);
		}

		private static void ambulancia(Graphics2D g, int x, int y, boolean n, int contorno, int vermelho, int vidro,
				int branco) {
			// carroceria e cabine
			caixa(g, x, y, 28, 13, branco, contorno);
			caixa(g, x + 27, y + 4, 10, 9, branco, contorno);
			ret(g, x + 32, y + 6, 4, 3, vidro); // para-brisa
			ret(g, x + 1, y + 9, 26, 2, vermelho); // faixa vermelha
			ret(g, x + 11, y + 2, 3, 7, vermelho); // cruz
			ret(g, x + 9, y + 4, 7, 3, vermelho);
			// sirene
			ret(g, x + 10, y - 2, 4, 2, vermelho);
			ret(g, x + 14, y - 2, 4, 2, n ? 0x7FC8FF : 0x2B7BD6);
			// rodas
			for (int rx : new int[] { x + 5, x + 28 }) {
				g.setColor(cor(contorno));
				g.fillOval(rx, y + 9, 7, 7);
				g.setColor(cor(0x9AA8B0));
				g.fillOval(rx + 2, y + 11, 3, 3);
			}
		}
	}
}
