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
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;

import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import controller.Controlador;
import model.Config;
import model.Partida;
import view.Componentes.Cartao;
import view.Tema.Rolagem;

/**
 * Resultado da partida. No modo normal lista todos os pacientes (acertos e erros);
 * no avançado mostra quantas consultas foram necessárias para chegar à saída.
 */
public class TelaResultado extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final JEditorPane texto = new JEditorPane();
	private final JScrollPane rolagem;

	public TelaResultado(Controlador controlador) {
		super(controlador, new BorderLayout(0, 14));
		colunas = 2;
		setBorder(new EmptyBorder(24, 44, 18, 44));

		add(rotulo("Resultado do treinamento", 28, true, Tema.texto()), BorderLayout.NORTH);

		texto.setContentType("text/html");
		texto.setEditable(false);
		texto.setFocusable(false);
		texto.setBackground(Tema.painel());
		texto.setBorder(new EmptyBorder(6, 12, 6, 12));
		rolagem = Rolagem.criar(texto);
		Cartao cartao = new Cartao(new BorderLayout(), 6);
		cartao.add(rolagem, BorderLayout.CENTER);
		add(cartao, BorderLayout.CENTER);

		JPanel sul = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
		sul.setOpaque(false);
		sul.add(botao("Jogar novamente", 260, 48, () -> controlador.mostrar("MODO")));
		sul.add(botao("Menu", 200, 48, () -> controlador.mostrar("MENU")));
		sul.setPreferredSize(new Dimension(100, 58));
		add(sul, BorderLayout.SOUTH);
	}

	/** Mostra o resultado da partida (o Controlador já registrou o recorde e informa se é novo). */
	public void mostrar(Partida p, boolean recorde) {
		texto.setText(html(p, recorde));
		texto.setCaretPosition(0);
	}

	private String html(Partida p, boolean recorde) {
		String t = Tema.hex(Tema.texto());
		String suave = Tema.hex(Tema.textoSuave());
		String acento = Tema.hex(Tema.acentoEscuro());
		String ok = Tema.hex(Tema.acerto());
		String erro = Tema.hex(Tema.erro());
		String fundo = Tema.hex(Tema.painel());

		StringBuilder sb = new StringBuilder();
		sb.append("<html><head><style>");
		sb.append("body { font-family: monospaced; font-size: 13pt; color: ").append(t).append("; background-color: ")
				.append(fundo).append("; }");
		sb.append("p { margin-top: 3px; margin-bottom: 5px; }");
		sb.append("</style></head><body>");

		Partida.Modo m = p.getModo();
		if (m == Partida.Modo.NORMAL) {
			sb.append("<p align=center><font size=7 color=").append(acento).append("><b>").append(p.porcentagem())
					.append("%</b></font></p>");
			sb.append("<p align=center>Você acertou <b>").append(p.totalAcertos()).append(" de ").append(Partida.TOTAL)
					.append("</b> consultas</p>");
		} else {
			sb.append("<p align=center>Você chegou à saída após</p>");
			sb.append("<p align=center><font size=7 color=").append(acento).append("><b>")
					.append(p.getConsultaAtual()).append("</b></font></p>");
			sb.append("<p align=center>").append(p.getConsultaAtual() == 1 ? "consulta" : "consultas").append("</p>");
		}
		if (recorde) {
			sb.append("<p align=center><font color=").append(ok).append("><b>Novo recorde neste modo!</b></font></p>");
		} else {
			sb.append("<p align=center><font color=").append(suave).append(">Melhor resultado neste modo: ")
					.append(Config.texto(m, Config.melhor(m))).append("</font></p>");
		}

		if (p.getModo() == Partida.Modo.NORMAL) {
			sb.append("<hr>");
			for (int i = 0; i < Partida.TOTAL; i++) {
				sb.append("<p><b>").append(i + 1).append(". ").append(esc(p.getPaciente(i))).append("</b> - ");
				if (p.acertou(i)) {
					sb.append("<font color=").append(ok).append("><b>ACERTOU</b></font> (")
							.append(esc(p.getEscolhida(i).getNome())).append(")</p>");
				} else {
					sb.append("<font color=").append(erro).append("><b>ERROU</b></font><br>");
					sb.append("Sintoma: ").append(esc(p.getCaso(i).getFala())).append("<br>");
					sb.append("Você escolheu: ").append(esc(p.getEscolhida(i).getNome())).append("<br>");
					sb.append("Correto: <b>").append(esc(p.getCaso(i).getCorreto().getNome())).append("</b></p>");
				}
			}
		}
		sb.append("</body></html>");
		return sb.toString();
	}

	/** Troca caracteres especiais do HTML, para o texto aparecer como foi escrito. */
	private static String esc(String t) {
		return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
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
