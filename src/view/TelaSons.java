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
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import controller.Controlador;
import model.Config;
import view.Componentes.BarraVolume;
import view.Componentes.Cartao;

/** Menu de Sons: volume geral da música e dos efeitos. */
public class TelaSons extends TelaBase {

	private static final long serialVersionUID = 1L;

	private final BarraVolume barra;
	private final JLabel lblValor;
	private final JLabel lblAviso;
	private boolean noVolume = true; // true = a barra está selecionada; false = o botão Voltar

	public TelaSons(Controlador controlador) {
		super(controlador, new BorderLayout());

		JPanel centro = new JPanel();
		centro.setOpaque(false);
		centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
		centro.add(Box.createVerticalGlue());
		centro.add(rotulo("Sons", 30, true, Tema.texto()));
		centro.add(Box.createRigidArea(new Dimension(0, 24)));

		Cartao cartao = new Cartao(new BorderLayout(0, 6), 22);
		cartao.setAlignmentX(Component.CENTER_ALIGNMENT);
		cartao.setMaximumSize(new Dimension(520, 190));

		JPanel linha = new JPanel(new BorderLayout());
		linha.setOpaque(false);
		JLabel titulo = new JLabel("Volume geral");
		titulo.setFont(Tema.fonte(java.awt.Font.BOLD, 17));
		titulo.setForeground(Tema.texto());
		lblValor = new JLabel(Config.getVolume() + "%");
		lblValor.setFont(Tema.fonte(java.awt.Font.BOLD, 17));
		lblValor.setForeground(Tema.acentoEscuro());
		linha.add(titulo, BorderLayout.WEST);
		linha.add(lblValor, BorderLayout.EAST);
		cartao.add(linha, BorderLayout.NORTH);

		barra = new BarraVolume(Config.getVolume(), this::aoMudarVolume);
		barra.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				irParaVolume();
			}
		});
		JPanel meio = new JPanel(new BorderLayout());
		meio.setOpaque(false);
		meio.add(barra, BorderLayout.CENTER);
		cartao.add(meio, BorderLayout.CENTER);

		JLabel dica = new JLabel("A/D ou ←/→ ajustam o volume");
		dica.setFont(Tema.fonte(java.awt.Font.PLAIN, 12));
		dica.setForeground(Tema.textoSuave());
		cartao.add(dica, BorderLayout.SOUTH);
		centro.add(cartao);

		centro.add(Box.createRigidArea(new Dimension(0, 8)));
		lblAviso = rotulo(" ", 12, false, Tema.erro());
		centro.add(lblAviso);
		centro.add(Box.createRigidArea(new Dimension(0, 16)));
		centro.add(botao("Voltar", 260, 48, () -> controlador.mostrar("MENU")));
		centro.add(Box.createVerticalGlue());
		add(centro, BorderLayout.CENTER);
	}

	private void aoMudarVolume(int v) {
		controlador.mudarVolume(v);
		lblValor.setText(v + "%");
		Som.selecao(); // deixa a pessoa ouvir o novo volume
	}

	private void irParaVolume() {
		if (!noVolume) {
			noVolume = true;
			barra.setSelecionada(true);
			itens.get(0).setSelecionado(false);
			Som.selecao();
		}
	}

	/** O único botão da lista é o Voltar: selecioná-lo tira a seleção da barra. */
	@Override
	protected void selecionar(int i, boolean comSom) {
		boolean estavaNoVolume = noVolume;
		noVolume = false;
		barra.setSelecionada(false);
		super.selecionar(i, false);
		if (estavaNoVolume && comSom) {
			Som.selecao();
		}
	}

	@Override
	public void aoMostrar() {
		barra.sincronizar(Config.getVolume());
		lblValor.setText(Config.getVolume() + "%");
		noVolume = true;
		barra.setSelecionada(true);
		itens.get(0).setSelecionado(false);
		lblAviso.setText(Som.problema() != null ? "Sem som: veja a mensagem no console ou o README." : " ");
	}

	@Override
	public boolean tecla(KeyEvent e) {
		switch (e.getKeyCode()) {
		case KeyEvent.VK_UP:
		case KeyEvent.VK_W:
			irParaVolume();
			return true;
		case KeyEvent.VK_DOWN:
		case KeyEvent.VK_S:
			if (noVolume) {
				selecionar(0, true);
			}
			return true;
		case KeyEvent.VK_LEFT:
		case KeyEvent.VK_A:
			if (noVolume) {
				barra.definir(barra.getValor() - 5);
			}
			return true;
		case KeyEvent.VK_RIGHT:
		case KeyEvent.VK_D:
			if (noVolume) {
				barra.definir(barra.getValor() + 5);
			}
			return true;
		case KeyEvent.VK_ENTER:
		case KeyEvent.VK_SPACE:
			if (!noVolume) {
				ativar();
			}
			return true;
		default:
			return super.tecla(e);
		}
	}

	@Override
	protected void aoVoltar() {
		controlador.mostrar("MENU");
	}
}