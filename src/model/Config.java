/*
 * Projeto Game POO - Turma TI29
 * Guia de Enfermeiros (Treinamento de Enfermagem)
 *
 * Camada MVC: MODEL
 *
 * Equipe: Bruno Amaral dos Santos, Fernando Bitencourt Silveira, Daniel Antunes
 *
 * NOTA - Criador do jogo: Bruno Amaral dos Santos
 */
package model;

import java.util.prefs.Preferences;

/**
 * Configurações e recordes salvos no computador do jogador (Preferences do Java).
 * Se não for possível salvar, o jogo continua funcionando com os valores padrão.
 */
public final class Config {

	private static final Preferences PREFS = Preferences.userNodeForPackage(Config.class);

	/** Volume geral (0 a 100). */
	private static int volume = 80;
	/** Tema escuro ligado ou desligado. */
	private static boolean noturno = false;

	static {
		try {
			volume = PREFS.getInt("volume", 80);
			noturno = PREFS.getBoolean("noturno", false);
		} catch (Exception e) {
			// usa os valores padrão
		}
	}

	private Config() {
	}

	public static int getVolume() {
		return volume;
	}

	/** Troca o volume, mantendo-o sempre entre 0 e 100. */
	public static void setVolume(int v) {
		volume = Math.max(0, Math.min(100, v));
	}

	public static boolean isNoturno() {
		return noturno;
	}

	public static void setNoturno(boolean ligado) {
		noturno = ligado;
	}

	public static void salvar() {
		try {
			PREFS.putInt("volume", volume);
			PREFS.putBoolean("noturno", noturno);
			PREFS.flush();
		} catch (Exception e) {
			// não foi possível salvar: sem problema
		}
	}

	/** Chave salva: o avançado guarda número de consultas (chaves próprias). */
	private static String chave(String base, Partida.Modo modo) {
		return base + (modo == Partida.Modo.AVANCADO ? "c_" : "_") + modo.name();
	}

	/** Melhor resultado do modo (% no normal, nº de consultas no avançado), ou -1 se ainda não jogou. */
	public static int melhor(Partida.Modo modo) {
		try {
			return PREFS.getInt(chave("melhor", modo), -1);
		} catch (Exception e) {
			return -1;
		}
	}

	/** Último resultado do modo, ou -1 se ainda não jogou. */
	public static int ultima(Partida.Modo modo) {
		try {
			return PREFS.getInt(chave("ultima", modo), -1);
		} catch (Exception e) {
			return -1;
		}
	}

	/**
	 * Registra o resultado de uma partida. Devolve true se foi um novo recorde.
	 * Normal: maior porcentagem. Avançado: menor número de consultas.
	 */
	public static boolean registrar(Partida.Modo modo, int valor) {
		int melhor = melhor(modo);
		boolean recorde = melhor < 0 || (modo == Partida.Modo.AVANCADO ? valor < melhor : valor > melhor);
		try {
			PREFS.putInt(chave("ultima", modo), valor);
			if (recorde) {
				PREFS.putInt(chave("melhor", modo), valor);
			}
			PREFS.flush();
		} catch (Exception e) {
			// ignora
		}
		return recorde;
	}

	/** Texto de um resultado: "80%", "14 consultas" ou "--" se ainda não jogou. */
	public static String texto(Partida.Modo modo, int valor) {
		if (valor < 0) {
			return "--";
		}
		return modo == Partida.Modo.AVANCADO ? valor + (valor == 1 ? " consulta" : " consultas") : valor + "%";
	}
}
