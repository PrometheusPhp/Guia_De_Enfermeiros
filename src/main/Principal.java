/*
 * Projeto Game POO - Turma TI29
 * Guia de Enfermeiros (Treinamento de Enfermagem)
 *
 * Camada MVC: MAIN (ponto de entrada)
 *
 * Equipe: Bruno Amaral dos Santos, Fernando Bitencourt Silveira, Daniel Antunes
 *
 * NOTA - Criador do jogo: Bruno Amaral dos Santos
 */
package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import controller.Controlador;
import view.Janela;
import view.Som;

/**
 * Ponto de entrada do jogo (o método main). Só monta as três partes do MVC:
 * o Controlador, a Janela (View) e, por trás, o Model (Partida, Config, BancoDeDados).
 */
public class Principal {

	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		} catch (Exception e) {
			e.printStackTrace();
		}
		Som.iniciar(); // música de fundo (em segundo plano)

		SwingUtilities.invokeLater(() -> {
			Controlador controlador = new Controlador();
			Janela janela = new Janela(controlador);
			controlador.ligar(janela);
			janela.mostrar("MENU");
			janela.setVisible(true);
		});
	}
}
