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
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import javax.swing.JPanel;

import model.Partida;

/**
 * Cena em pixel arte (estilo Game Boy / Pokémon Red): a enfermeira (você) de costas,
 * em frente ao balcão, e o paciente atrás dele. Ao fundo, um corredor com uma maca
 * vazia à esquerda e cadeiras à direita, e o piso é quadriculado.
 *
 * A cena é desenhada numa imagem pequena (160 x 68) e depois ampliada 4 vezes
 * sem suavização, o que deixa os pixels "quadrados".
 */
public class Cena extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final int LARGURA = 160;
	public static final int ALTURA = 68;
	public static final int ESCALA = 4;

	// Letras: K contorno, W branco, R vermelho, H cabelo, S pele, E olho, M boca,
	// G roupa, g sombra da roupa, B detalhe azul. "." = transparente.
	private static final String[] ENFERMEIRA = {
			"....KKKKKKKK....",
			"...KWWWWWWWWK...",
			"...KWWWRRWWWK...",
			"..KKHHHHHHHHKK..",
			"..KHHHHHHHHHHK..",
			"..KHHHHHHHHHHK..",
			"..KHHHHHHHHHHK..",
			"..KHHHHHHHHHHK..",
			"...KKHHHHHHKK...",
			"....KSSSSSSK....",
			"...KKWWWWWWKK...",
			"..KWWWWWWWWWWK..",
			".KWWWWWWWWWWWWK.",
			".KWWWWWWWWWWWWK.",
			".KSWWWWWWWWWWSK.",
			".KSWWWWWWWWWWSK.",
			"..KKWWWWWWWWKK..",
			"...KWWWWWWWWK...",
			"...KWWWWWWWWK...",
			"...KBBBBBBBBK...",
			"...KWWWKKWWWK...",
			"...KKKKKKKKKK..." };

	private static final String[] PACIENTE = {
			"......KKKK......",
			"....KKHHHHKK....",
			"...KHHHHHHHHK...",
			"...KHHHHHHHHK...",
			"..KHHSSSSSSHHK..",
			"..KHSSSSSSSSHK..",
			"..KSSESSSSESSK..",
			"..KSSSSSSSSSSK..",
			"...KSSSMMSSSK...",
			"....KKSSSSKK....",
			"...KGGKSSKGGK...",
			"..KGGGGGGGGGGK..",
			".KGGGGGGGGGGGGK.",
			".KGGgGGGGGGgGGK.",
			".KSGGGGGGGGGGSK.",
			".KSGGGGGGGGGGSK.",
			"..KKGGGGGGGGKK..",
			"...KGGGGGGGGK...",
			"...KGGGGGGGGK...",
			"...KgGGGGGGgK...",
			"...KSSKKKKSSK...",
			"...KKKK..KKKK..." };

	// Maca vazia que fica no corredor. A = colchão, a = sombra do colchão, F = estrutura.
	private static final String[] MACA = {
			"..KKKKK...............",
			".KWWWWWK..............",
			".KWWWWWKKKKKKKKKKKKKK.",
			".KAAAAAAAAAAAAAAAAAAK.",
			".KaaaaaaaaaaaaaaaaaaK.",
			".KKKKKKKKKKKKKKKKKKKK.",
			"...KFK..........KFK...",
			"...KFK..........KFK...",
			"..KKFKK........KKFKK..",
			"..KKKKK........KKKKK.." };

	// Variações sorteadas para cada paciente
	private static final Color[] CABELOS = { new Color(58, 42, 26), new Color(201, 201, 201), new Color(224, 176, 48),
			new Color(30, 30, 30), new Color(170, 80, 40) };
	private static final Color[] PELES = { new Color(241, 194, 125), new Color(198, 134, 66), new Color(255, 219, 172),
			new Color(141, 85, 36) };
	private static final Color[][] ROUPAS = { { new Color(142, 202, 230), new Color(90, 169, 201) },
			{ new Color(244, 162, 97), new Color(217, 138, 69) }, { new Color(181, 228, 140), new Color(138, 193, 106) },
			{ new Color(205, 180, 219), new Color(170, 140, 190) } };

	private final BufferedImage quadro = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
	private final Map<Character, Color> paletaEnfermeira = new HashMap<>();
	private final Map<Character, Color> paletaPaciente = new HashMap<>();
	private final Map<Character, Color> paletaMaca = new HashMap<>();
	private final Random sorteio = new Random();

	// Modo avançado: a enfermeira começa à direita e anda até a placa de saída, à esquerda.
	private static final int X_INICIO = 136;
	private static final int X_SAIDA = 30;
	private static final int X_NORMAL = 22;
	private boolean avancado = false;
	private double enfermeiraX = X_NORMAL;
	private double alvoX = X_NORMAL;
	private boolean andando = false;
	private final javax.swing.Timer passos = new javax.swing.Timer(16, e -> andar());

	private boolean preto = false; // tela preta (transição)
	private boolean pacienteVisivel = false;

	public Cena() {
		setPreferredSize(new Dimension(LARGURA * ESCALA, ALTURA * ESCALA));

		paletaEnfermeira.putAll(paletaBase());
		paletaEnfermeira.put('H', new Color(107, 62, 38));
		paletaEnfermeira.put('S', new Color(241, 194, 125));

		paletaMaca.put('K', new Color(26, 26, 46));
		paletaMaca.put('W', Color.WHITE);
		paletaMaca.put('A', new Color(142, 202, 230));
		paletaMaca.put('a', new Color(90, 169, 201));
		paletaMaca.put('F', new Color(154, 168, 176));

		sortearAparencia();
	}

	private Map<Character, Color> paletaBase() {
		Map<Character, Color> p = new HashMap<>();
		p.put('K', new Color(26, 26, 46));
		p.put('W', Color.WHITE);
		p.put('R', new Color(214, 40, 40));
		p.put('E', new Color(26, 26, 46));
		p.put('M', new Color(139, 44, 44));
		p.put('B', new Color(42, 157, 143));
		return p;
	}

	/** Sorteia cabelo, pele e roupa do próximo paciente. */
	public void sortearAparencia() {
		Color[] roupa = ROUPAS[sorteio.nextInt(ROUPAS.length)];
		paletaPaciente.clear();
		paletaPaciente.putAll(paletaBase());
		paletaPaciente.put('H', CABELOS[sorteio.nextInt(CABELOS.length)]);
		paletaPaciente.put('S', PELES[sorteio.nextInt(PELES.length)]);
		paletaPaciente.put('G', roupa[0]);
		paletaPaciente.put('g', roupa[1]);
	}

	/** Liga o modo avançado: a enfermeira vai para a casa inicial (canto direito) e a saída aparece. */
	public void setModoAvancado(boolean avancado) {
		this.avancado = avancado;
		irParaPosicao(0, false);
	}

	/** Leva a enfermeira à casa indicada (0 = início, Partida.META = saída). */
	public void irParaPosicao(int casa, boolean animar) {
		alvoX = X_INICIO - casa * (X_INICIO - X_SAIDA) / (double) Partida.META;
		if (animar) {
			andando = true;
			passos.start();
		} else {
			passos.stop();
			andando = false;
			enfermeiraX = alvoX;
			repaint();
		}
	}

	private void andar() {
		double dif = alvoX - enfermeiraX;
		if (Math.abs(dif) <= 0.8) {
			enfermeiraX = alvoX;
			andando = false;
			passos.stop();
		} else {
			enfermeiraX += Math.signum(dif) * 0.8;
		}
		repaint();
	}

	/** Placa de saída em pé, no canto esquerdo do piso (letras em pixel arte 3 x 5). */
	private void desenharSaida(Graphics2D g) {
		int x = 3, y = 52;
		retangulo(g, x, y, 25, 12, 0x1A1A2E);
		retangulo(g, x + 1, y + 1, 23, 10, 0x2A9D8F);
		retangulo(g, x + 1, y + 1, 23, 1, 0x57C4B6);
		String[][] letras = { { "###", "#..", "###", "..#", "###" }, { ".#.", "#.#", "###", "#.#", "#.#" },
				{ "###", ".#.", ".#.", ".#.", "###" }, { "##.", "#.#", "#.#", "#.#", "##." },
				{ ".#.", "#.#", "###", "#.#", "#.#" } };
		for (int n = 0; n < letras.length; n++) {
			for (int r = 0; r < 5; r++) {
				for (int c = 0; c < 3; c++) {
					if (letras[n][r].charAt(c) == '#') {
						retangulo(g, x + 3 + n * 4 + c, y + 3 + r, 1, 1, 0xFFFFFF);
					}
				}
			}
		}
		retangulo(g, x + 2, y + 12, 2, 2, 0x1A1A2E); // pés da placa
		retangulo(g, x + 21, y + 12, 2, 2, 0x1A1A2E);
		sombra(g, x + 2, y + 14, 22, 2, 40);
	}

	public void setPreto(boolean preto) {
		this.preto = preto;
		repaint();
	}

	public void setPacienteVisivel(boolean visivel) {
		this.pacienteVisivel = visivel;
		repaint();
	}

	private void desenharSprite(Graphics2D g, String[] sprite, int x, int y, Map<Character, Color> paleta) {
		for (int linha = 0; linha < sprite.length; linha++) {
			for (int coluna = 0; coluna < sprite[linha].length(); coluna++) {
				Color cor = paleta.get(sprite[linha].charAt(coluna));
				if (cor != null) {
					g.setColor(cor);
					g.fillRect(x + coluna, y + linha, 1, 1);
				}
			}
		}
	}

	private void retangulo(Graphics2D g, int x, int y, int largura, int altura, int rgb) {
		g.setColor(new Color(rgb));
		g.fillRect(x, y, largura, altura);
	}

	private void poligono(Graphics2D g, int[] xs, int[] ys, int rgb) {
		g.setColor(new Color(rgb));
		g.fillPolygon(xs, ys, xs.length);
	}

	/** Parede do fundo com o corredor em perspectiva e a maca vazia. */
	private void desenharFundo(Graphics2D g) {
		// parede, faixa e rodapé
		retangulo(g, 0, 0, 160, 24, 0xE4EEF2);
		retangulo(g, 0, 12, 160, 2, 0xA9CDD9);
		retangulo(g, 0, 22, 160, 2, 0x8FA6B0);

		// corredor em perspectiva (centro da parede): teto, paredes laterais, piso e porta ao fundo
		final int L = 38, R = 90, T = 2, B = 23; // abertura externa
		final int l = 57, r = 71, t = 8, b = 17; // fundo do corredor (menor = mais longe)
		retangulo(g, L - 1, T - 1, R - L + 2, B - T + 2, 0x3E4C54); // moldura
		poligono(g, new int[] { L, R, r, l }, new int[] { T, T, t, t }, 0xEEF3F5); // teto
		poligono(g, new int[] { L, l, l, L }, new int[] { T, t, b, B }, 0xB7C6CE); // parede esquerda
		poligono(g, new int[] { R, r, r, R }, new int[] { T, t, b, B }, 0x9DAEB8); // parede direita
		poligono(g, new int[] { L, R, r, l }, new int[] { B, B, b, b }, 0xDCE5E9); // piso
		retangulo(g, l, t, r - l, b - t, 0xCFDAE0); // parede do fundo
		retangulo(g, 61, 10, 7, 7, 0x6E8795); // porta do fundo
		retangulo(g, 62, 11, 5, 6, 0x8AA0AC);
		retangulo(g, 66, 14, 1, 1, 0xF2D16B); // maçaneta
		retangulo(g, 62, 8, 5, 1, 0x2A9D8F); // placa de saída
		g.setColor(new Color(0xA7B6BE)); // corrimão e linhas do piso
		g.drawLine(L, 16, l, 13);
		g.drawLine(R - 1, 16, r, 13);
		g.setColor(new Color(0xBBC8CE));
		g.drawLine(48, B - 1, 60, b);
		g.drawLine(64, B - 1, 64, b);
		g.drawLine(80, B - 1, 68, b);
		retangulo(g, 58, 3, 12, 1, 0xFFF3A8); // luz do teto
		retangulo(g, 60, 5, 8, 1, 0xFFF3A8);

		// maca vazia no canto esquerdo, com uma sombra no chão
		sombraOval(g, 3, 21, 24, 4, 50);
		desenharSprite(g, MACA, 4, 14, paletaMaca);

		// cadeiras de espera no canto direito
		for (int x = 118; x <= 144; x += 13) {
			desenharCadeira(g, x, 12);
		}
	}

	/** Cadeira de sala de espera vista de frente: encosto, assento e pernas. */
	private void desenharCadeira(Graphics2D g, int x, int y) {
		retangulo(g, x, y, 11, 7, 0x1A1A2E); // contorno do encosto
		retangulo(g, x + 1, y + 1, 9, 5, 0x2B6FA8);
		retangulo(g, x + 1, y + 1, 9, 1, 0x5AA9C9); // brilho
		retangulo(g, x - 1, y + 7, 13, 4, 0x1A1A2E); // contorno do assento
		retangulo(g, x, y + 8, 11, 2, 0x3D8BC4);
		retangulo(g, x + 1, y + 11, 2, 5, 0x1A1A2E); // pernas
		retangulo(g, x + 8, y + 11, 2, 5, 0x1A1A2E);
		sombraOval(g, x - 1, y + 15, 13, 3, 45);
	}

	/** Piso quadriculado (ladrilhos de 8 x 8 pixels). */
	private void desenharPiso(Graphics2D g) {
		for (int y = 24; y < ALTURA; y += 8) {
			for (int x = 0; x < LARGURA; x += 8) {
				boolean claro = ((x / 8) + ((y - 24) / 8)) % 2 == 0;
				retangulo(g, x, y, 8, 8, claro ? 0xF4F4F4 : 0xC3D0D6);
			}
		}
		sombra(g, 0, 24, 160, 2, 25); // escurece o piso junto da parede
	}

	/** Retângulo preto translúcido, usado para sombras (alfa de 0 a 255). */
	private void sombra(Graphics2D g, int x, int y, int largura, int altura, int alfa) {
		g.setColor(new Color(0, 0, 0, alfa));
		g.fillRect(x, y, largura, altura);
	}

	private void sombraOval(Graphics2D g, int x, int y, int largura, int altura, int alfa) {
		g.setColor(new Color(0, 0, 0, alfa));
		g.fillOval(x, y, largura, altura);
	}

	/**
	 * Balcão de atendimento, entre a enfermeira e o paciente. A profundidade vem do
	 * tampo claro (visto de cima), da frente com luz no alto e sombra embaixo, e da
	 * sombra projetada no piso.
	 */
	private void desenharBalcao(Graphics2D g) {
		int topo = 34;
		retangulo(g, 4, topo, 152, 4, 0xF0DFBD); // tampo
		retangulo(g, 4, topo + 3, 152, 1, 0xD9BF8C); // espessura do tampo
		retangulo(g, 4, topo + 4, 152, 12, 0xC9976A); // frente
		retangulo(g, 4, topo + 4, 152, 2, 0xD6AA7C); // luz no alto da frente
		retangulo(g, 4, topo + 12, 152, 2, 0xB58455); // sombra na parte de baixo
		retangulo(g, 4, topo + 14, 152, 2, 0x8A5A3A); // rodapé do balcão
		for (int x = 20; x < 156; x += 16) {
			retangulo(g, x, topo + 6, 1, 7, 0xB0824F); // divisórias do móvel
		}
		retangulo(g, 4, topo, 1, 16, 0x8A5A3A);
		retangulo(g, 155, topo, 1, 16, 0x8A5A3A);
		retangulo(g, 79, topo + 6, 1, 5, 0xD62828); // cruz vermelha
		retangulo(g, 77, topo + 8, 5, 1, 0xD62828);

		// sombra do balcão no piso (mais forte perto do balcão)
		sombra(g, 4, topo + 16, 152, 2, 90);
		sombra(g, 4, topo + 18, 152, 2, 50);
		sombra(g, 4, topo + 20, 152, 2, 22);

		// caixas de remédio em cima do balcão: {x, largura, altura, cor do corpo, cor da faixa}
		int base = topo + 3;
		int[][] caixas = {
				{ 12, 7, 9, 0xFFFFFF, 0x2A9D8F }, { 20, 6, 7, 0xF4A261, 0xE76F51 }, { 27, 8, 10, 0xFFFFFF, 0xD62828 },
				{ 36, 6, 6, 0x8ECAE6, 0x2B6FA8 }, { 43, 7, 8, 0xFFFFFF, 0x7B2CBF }, { 62, 7, 9, 0xFFFFFF, 0x2A9D8F },
				{ 70, 6, 7, 0xF4A261, 0xE76F51 }, { 77, 8, 10, 0xFFFFFF, 0xD62828 }, { 86, 6, 6, 0x8ECAE6, 0x2B6FA8 } };
		for (int[] c : caixas) {
			desenharCaixa(g, c[0], base, c[1], c[2], c[3], c[4]);
		}

		// duas caixas empilhadas
		desenharCaixa(g, 94, base, 9, 6, 0xFFFFFF, 0xD62828);
		desenharCaixa(g, 95, base - 6, 7, 6, 0xF4A261, 0xE76F51);

		// frasco de remédio
		retangulo(g, 105, base - 9, 5, 9, 0x1A1A2E); // contorno
		retangulo(g, 106, base - 7, 3, 6, 0xF4A261); // corpo
		retangulo(g, 106, base - 8, 3, 1, 0xFFFFFF); // tampa
		sombra(g, 110, base - 2, 2, 2, 70);

		// garrafa de álcool em gel (com bomba)
		desenharAlcoolGel(g, 52, base);
	}

	/** Garrafa de álcool em gel: corpo transparente com rótulo e a bomba em cima. */
	private void desenharAlcoolGel(Graphics2D g, int x, int base) {
		retangulo(g, x, base - 9, 7, 9, 0x1A1A2E); // contorno
		retangulo(g, x + 1, base - 8, 5, 7, 0xBFE8F7); // corpo (gel transparente)
		retangulo(g, x + 1, base - 6, 5, 3, 0xFFFFFF); // rótulo
		retangulo(g, x + 2, base - 5, 3, 1, 0x2B9FD8); // detalhe azul do rótulo
		retangulo(g, x + 1, base - 8, 1, 2, 0xE8F7FD); // brilho
		retangulo(g, x + 3, base - 11, 1, 2, 0x1A1A2E); // haste da bomba
		retangulo(g, x + 2, base - 13, 5, 2, 0x1A1A2E); // cabeça da bomba
		retangulo(g, x + 3, base - 12, 3, 1, 0x2B9FD8);
		retangulo(g, x + 7, base - 12, 1, 1, 0x1A1A2E); // bico
		sombra(g, x + 8, base - 2, 2, 2, 70);
	}

	/** Caixa de remédio: contorno, corpo, faixa colorida e etiqueta branca. */
	private void desenharCaixa(Graphics2D g, int x, int base, int largura, int altura, int corpo, int faixa) {
		int y = base - altura;
		retangulo(g, x, y, largura, altura, 0x1A1A2E);
		retangulo(g, x + 1, y + 1, largura - 2, altura - 2, corpo);
		retangulo(g, x + 1, y + 2, largura - 2, 2, faixa);
		if (altura >= 8) {
			retangulo(g, x + 2, y + altura - 4, largura - 4, 2, 0xFFFFFF);
		}
		sombra(g, x + largura, base - 2, 2, 2, 70); // sombra da caixa no tampo
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		// 1) desenha a cena na imagem pequena
		Graphics2D q = quadro.createGraphics();
		q.setColor(preto ? Color.BLACK : Color.WHITE);
		q.fillRect(0, 0, LARGURA, ALTURA);

		if (!preto) {
			desenharFundo(q);
			desenharPiso(q);
			if (pacienteVisivel) {
				desenharSprite(q, PACIENTE, 98, 16, paletaPaciente); // atrás do balcão
			}
			desenharBalcao(q);
			if (avancado) {
				desenharSaida(q);
			}
			int nx = avancado ? (int) Math.round(enfermeiraX) : X_NORMAL;
			int balanco = andando && ((nx / 4) % 2 == 0) ? 1 : 0; // pequeno pulinho ao andar
			sombraOval(q, nx - 1, 55, 18, 6, 70); // sombra sob a enfermeira
			desenharSprite(q, ENFERMEIRA, nx, 38 - balanco, paletaEnfermeira); // na frente do balcão
		}
		q.dispose();

		// 2) amplia sem suavizar, para manter o visual de pixel arte
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		g2.drawImage(quadro, 0, 0, getWidth(), getHeight(), null);
	}
}
