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
import java.awt.event.KeyEvent;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import controller.Controlador;
import view.Componentes.Cartao;
import view.Tema.Rolagem;

/** Instruções: como o jogo funciona, os atalhos e como o resultado é apresentado. */
public class TelaInstrucoes extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final JScrollPane rolagem;

	public TelaInstrucoes(Controlador controlador) {
		super(controlador, new BorderLayout(0, 14));
		setBorder(new EmptyBorder(24, 44, 18, 44));

		add(rotulo("Instruções", 28, true, Tema.texto()), BorderLayout.NORTH);

		JEditorPane texto = new JEditorPane();
		texto.setContentType("text/html");
		texto.setEditable(false);
		texto.setFocusable(false);
		texto.setBackground(Tema.painel());
		texto.setBorder(new EmptyBorder(6, 10, 6, 10));
		texto.setText(html());
		texto.setCaretPosition(0);

		rolagem = Rolagem.criar(texto);
		Cartao cartao = new Cartao(new BorderLayout(), 6);
		cartao.add(rolagem, BorderLayout.CENTER);
		add(cartao, BorderLayout.CENTER);

		JPanel sul = new JPanel();
		sul.setOpaque(false);
		sul.setLayout(new BoxLayout(sul, BoxLayout.Y_AXIS));
		sul.add(botao("Voltar", 220, 44, () -> controlador.mostrar("MENU")));
		sul.add(Box.createRigidArea(new Dimension(0, 2)));
		sul.add(rotulo("W/S ou ↑/↓ rolam o texto  ·  ESC volta", 12, false, Tema.textoSuave()));
		add(sul, BorderLayout.SOUTH);
	}

	private String html() {
		String t = Tema.hex(Tema.texto());
		String suave = Tema.hex(Tema.textoSuave());
		String acento = Tema.hex(Tema.acentoEscuro());
		String fundo = Tema.hex(Tema.painel());

		return "<html><head><style>" //
				+ "body { font-family: monospaced; font-size: 13pt; color: " + t + "; background-color: " + fundo
				+ "; }" //
				+ "h2 { font-family: monospaced; font-size: 15pt; color: " + acento + "; margin-top: 10px; margin-bottom: 2px; }" //
				+ "p { margin-top: 3px; margin-bottom: 3px; }" //
				+ "td { font-family: monospaced; font-size: 12pt; color: " + t + "; padding: 3px; }" //
				+ "</style></head><body>" //

				+ "<h2>Como funciona</h2>" //
				+ "<p>Você é o enfermeiro de plantão. Serão <b>10 consultas</b>. Em cada uma, um paciente chega, "
				+ "conta o que está sentindo e você escolhe, entre <b>5 medicações</b>, a mais indicada para o "
				+ "sintoma dele.</p>" //
				+ "<p>Os pacientes e os sintomas são sorteados a cada partida. Não há tempo limite.</p>" //

				+ "<h2>Modos de jogo</h2>" //
				+ "<table border=0 cellpadding=3 cellspacing=0>" //
				+ "<tr><td valign=top><b>Normal</b></td><td>Durante a consulta você pode abrir o "
				+ "<b>Manual de Remédios</b> apertando TAB.</td></tr>" //
				+ "<tr><td valign=top><b>Avançado</b></td><td>O Manual fica bloqueado durante as consultas. "
				+ "Você precisa saber de cabeça. Você começa no canto direito do consultório e anda até a "
				+ "<b>placa de saída</b>, no canto esquerdo: cada acerto avança uma casa, cada erro faz "
				+ "recuar uma casa (na primeira casa você fica parado). São 10 casas, então o dia só termina "
				+ "quando você chega à saída, sem limite de consultas.</td></tr>" //
				+ "</table>" //

				+ "<h2>Atalhos</h2>" //
				+ "<table border=0 cellpadding=3 cellspacing=0>" //
				+ "<tr><td><b>W A S D</b> ou <b>setas</b></td><td>mover a seleção</td></tr>" //
				+ "<tr><td><b>Enter</b> ou <b>Espaço</b></td><td>confirmar</td></tr>" //
				+ "<tr><td><b>1</b> a <b>5</b></td><td>escolher a medicação direto</td></tr>" //
				+ "<tr><td><b>TAB</b></td><td>abrir e fechar o Manual (modo normal, nas consultas)</td></tr>" //
				+ "<tr><td><b>ESC</b></td><td>voltar ou abandonar a partida</td></tr>" //
				+ "<tr><td><b>Mouse</b></td><td>também funciona: passe por cima para selecionar e clique "
				+ "para confirmar</td></tr>" //
				+ "</table>" //

				+ "<h2>Resultado final</h2>" //
				+ "<p>Ao terminar, o resultado aparece na tela.</p>" //
				+ "<table border=0 cellpadding=3 cellspacing=0>" //
				+ "<tr><td valign=top><b>Normal</b></td><td>depois das 10 consultas mostra a <b>porcentagem de acertos</b> e todos os pacientes: o que você "
				+ "respondeu e, nos erros, o sintoma e a medicação correta. É a hora de aprender.</td></tr>" //
				+ "<tr><td valign=top><b>Avançado</b></td><td>mostra <b>quantas consultas</b> foram necessárias para chegar à saída. Quanto menos, melhor.</td></tr>" //
				+ "</table>" //
				+ "<p style=\"color:" + suave + "\">Seu melhor resultado de cada modo fica salvo na tela inicial.</p>" //
				+ "</body></html>";
	}

	@Override
	public boolean tecla(KeyEvent e) {
		switch (e.getKeyCode()) {
		case KeyEvent.VK_UP:
		case KeyEvent.VK_W:
			Rolagem.rolar(rolagem, -1);
			return true;
		case KeyEvent.VK_DOWN:
		case KeyEvent.VK_S:
			Rolagem.rolar(rolagem, 1);
			return true;
		case KeyEvent.VK_PAGE_UP:
			Rolagem.rolar(rolagem, -5);
			return true;
		case KeyEvent.VK_PAGE_DOWN:
			Rolagem.rolar(rolagem, 5);
			return true;
		default:
			return super.tecla(e);
		}
	}

	@Override
	public void aoMostrar() {
		super.aoMostrar();
		rolagem.getVerticalScrollBar().setValue(0);
	}

	@Override
	protected void aoVoltar() {
		controlador.mostrar("MENU");
	}
}
