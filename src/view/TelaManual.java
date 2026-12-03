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
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import controller.Controlador;
import model.BancoDeDados.Medicamento;
import model.BancoDeDados;
import view.Componentes.Cartao;
import view.Tema.Rolagem;

/** Manual de Remédios: qual medicamento serve para qual sintoma. */
public class TelaManual extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final JScrollPane rolagem;

	public TelaManual(Controlador controlador) {
		super(controlador, new BorderLayout(0, 14));
		setBorder(new EmptyBorder(24, 44, 18, 44));

		add(rotulo("Manual de Remédios", 28, true, Tema.texto()), BorderLayout.NORTH);

		// Tabela com os medicamentos em ordem alfabética
		List<Medicamento> lista = new ArrayList<>(BancoDeDados.MEDICAMENTOS);
		lista.sort(Comparator.comparing(Medicamento::getNome, String.CASE_INSENSITIVE_ORDER));
		JTable tabela = criarTabela(lista);

		rolagem = Rolagem.criar(tabela);
		Cartao cartao = new Cartao(new BorderLayout(), 6);
		cartao.add(rolagem, BorderLayout.CENTER);
		add(cartao, BorderLayout.CENTER);

		// Rodapé: aviso, botão e dica de teclas
		JPanel sul = new JPanel();
		sul.setOpaque(false);
		sul.setLayout(new javax.swing.BoxLayout(sul, javax.swing.BoxLayout.Y_AXIS));
		if (!BancoDeDados.AVISO.isEmpty()) {
			sul.add(rotulo(BancoDeDados.AVISO, 11, false, Tema.textoSuave()));
			sul.add(javax.swing.Box.createRigidArea(new Dimension(0, 6)));
		}
		sul.add(botao("Voltar", 220, 44, controlador::voltarDoManual));
		sul.add(javax.swing.Box.createRigidArea(new Dimension(0, 2)));
		sul.add(rotulo("W/S ou ↑/↓ rolam a lista  ·  ESC volta (TAB também, durante a consulta)", 12, false, Tema.textoSuave()));
		add(sul, BorderLayout.SOUTH);
	}

	private JTable criarTabela(List<Medicamento> lista) {
		AbstractTableModel modelo = new AbstractTableModel() {
			private static final long serialVersionUID = 1L;

			@Override
			public int getRowCount() {
				return lista.size();
			}

			@Override
			public int getColumnCount() {
				return 2;
			}

			@Override
			public String getColumnName(int c) {
				return c == 0 ? "Remédio" : "Serve para";
			}

			@Override
			public Object getValueAt(int linha, int c) {
				Medicamento m = lista.get(linha);
				return c == 0 ? m.getNome() : m.getIndicacao();
			}
		};

		JTable t = new JTable(modelo);
		t.setFocusable(false);
		t.setRowSelectionAllowed(false);
		t.setShowGrid(false);
		t.setIntercellSpacing(new Dimension(0, 0));
		t.setRowHeight(38);
		t.setFont(Tema.fonte(java.awt.Font.PLAIN, 15));
		t.setForeground(Tema.texto());
		t.setBackground(Tema.painel());
		t.getColumnModel().getColumn(0).setPreferredWidth(310);
		t.getColumnModel().getColumn(1).setPreferredWidth(400);

		DefaultTableCellRenderer celula = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int linha,
					int coluna) {
				JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, linha, coluna);
				l.setBorder(new EmptyBorder(0, 14, 0, 10));
				l.setOpaque(true);
				l.setBackground(linha % 2 == 0 ? Tema.painel() : Tema.fundoTopo());
				l.setForeground(Tema.texto());
				l.setFont(Tema.fonte(coluna == 0 ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 15));
				return l;
			}
		};
		t.setDefaultRenderer(Object.class, celula);

		JTableHeader cab = t.getTableHeader();
		cab.setReorderingAllowed(false);
		cab.setResizingAllowed(false);
		cab.setPreferredSize(new Dimension(0, 36));
		cab.setDefaultRenderer(new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int linha,
					int coluna) {
				JLabel l = new JLabel(String.valueOf(v), SwingConstants.LEFT);
				l.setOpaque(true);
				l.setBackground(Tema.acento());
				l.setForeground(Tema.textoSobreAcento());
				l.setFont(Tema.fonte(java.awt.Font.BOLD, 14));
				l.setBorder(new EmptyBorder(0, 14, 0, 10));
				return l;
			}
		});
		return t;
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
		controlador.voltarDoManual();
	}

}
