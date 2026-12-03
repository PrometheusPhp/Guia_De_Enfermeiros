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

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;

import model.Config;

/**
 * Áudio do jogo: música de fundo em repetição e o som de seleção.
 *
 * O volume geral ({@link Config#volume}) é aplicado direto nas amostras do áudio,
 * por isso funciona igual em qualquer computador e muda na hora, sem reiniciar.
 * Os arquivos ficam na pasta audio, no mesmo nivel de model/view/controller (formato WAV).
 *
 * Se o computador não tiver saída de áudio, o jogo continua normalmente, só sem som.
 */
public final class Som {

	private static final String PASTA = "/audio/"; // dentro do projeto (classpath)
	private static final double GANHO_MUSICA = 0.45; // a música é bem mais forte que o efeito
	private static final double GANHO_EFEITO = 0.8;

	private static final class Audio {
		final AudioFormat formato;
		final byte[] dados;

		Audio(AudioFormat formato, byte[] dados) {
			this.formato = formato;
			this.dados = dados;
		}
	}

	private static volatile Audio efeito;
	private static volatile Mixer.Info saidaEscolhida = null; // saída de áudio que funcionou (null = padrão)
	private static volatile boolean ativo = false;
	private static volatile boolean semAudio = false;
	private static volatile String problema = null; // motivo do som não funcionar (null = tudo bem)
	private static boolean avisou = false;
	private static volatile String ultimoErro = null;
	private static long ultimoEfeito = 0;

	private Som() {
	}

	/** Carrega os arquivos e começa a música (em segundo plano, para a janela abrir logo). */
	public static void iniciar() {
		if (ativo) {
			return;
		}
		ativo = true;
		Thread t = new Thread(() -> {
			if (Config.getVolume() <= 0) {
				System.out.println("Som: o volume do jogo está em 0. Aumente em Sons no menu.");
			}
			efeito = carregar("selecao.wav");
			Audio musica = carregar("musica.wav");
			if (musica != null) {
				tocarMusica(musica);
			} else {
				semAudio = true;
				if (problema == null) {
					falhar("não foi possível carregar musica.wav.");
				}
			}
		}, "musica");
		t.setDaemon(true);
		t.start();
	}

	public static void parar() {
		ativo = false;
	}

	/** True se não foi possível usar o áudio deste computador. */
	public static boolean semAudio() {
		return semAudio;
	}

	/** Texto explicando por que o som não funciona, ou null se está tudo certo. */
	public static String problema() {
		return problema;
	}

	/** Guarda o motivo e mostra um aviso uma única vez, para a equipe saber o que corrigir. */
	private static synchronized void falhar(String motivo) {
		problema = motivo;
		System.err.println("Som: " + motivo);
		if (avisou) {
			return;
		}
		avisou = true;
		SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
				"O jogo está sem som.\n\nMotivo: " + motivo
						+ "\n\nO jogo funciona normalmente sem o som. Veja o README.md (\"Se o som não sair\").",
				"Guia de Enfermeiros - Som", JOptionPane.WARNING_MESSAGE));
	}

	// ------------------------------------------------------------------

	private static Audio carregar(String nome) {
		try (AudioInputStream original = abrir(nome)) {
			if (original == null) {
				falhar("arquivo de áudio não encontrado: " + nome
						+ ". A pasta audio precisa estar dentro de src, ao lado de main (veja o README.md).");
				return null;
			}
			AudioInputStream pcm = original;
			AudioFormat f = original.getFormat();
			if (f.getEncoding() != AudioFormat.Encoding.PCM_SIGNED || f.getSampleSizeInBits() != 16
					|| f.isBigEndian()) {
				AudioFormat alvo = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, f.getSampleRate(), 16,
						f.getChannels(), f.getChannels() * 2, f.getSampleRate(), false);
				pcm = AudioSystem.getAudioInputStream(alvo, original);
			}
			return new Audio(pcm.getFormat(), pcm.readAllBytes());
		} catch (Exception e) {
			falhar("não foi possível ler " + nome + " (" + e + "). O arquivo precisa ser .wav PCM de 16 bits.");
			return null;
		}
	}

	/** Procura o arquivo dentro do projeto (classpath) e, se não achar, nas pastas comuns. */
	private static AudioInputStream abrir(String nome) throws Exception {
		// tenta a pasta esperada e variantes antigas (caso o projeto tenha um pacote extra)
		String[] caminhos = { PASTA + nome, "/treinamento/audio/" + nome, "/treinamento/treinamento/audio/" + nome };
		for (String caminho : caminhos) {
			URL url = Som.class.getResource(caminho);
			if (url != null) {
				return AudioSystem.getAudioInputStream(url);
			}
		}
		String[] pastas = { "src/audio/", "audio/", "src/treinamento/audio/", "treinamento/audio/" };
		for (String pasta : pastas) {
			File arquivo = new File(pasta + nome);
			if (arquivo.isFile()) {
				return AudioSystem.getAudioInputStream(arquivo);
			}
		}
		// último recurso: procura o arquivo na pasta do programa, na do projeto e acima delas
		File achado = procurar(nome);
		if (achado != null) {
			System.out.println("Som: " + nome + " encontrado em " + achado.getAbsolutePath());
			return AudioSystem.getAudioInputStream(achado);
		}
		return null;
	}

	/** Procura nome numa pasta chamada audio, a partir da pasta atual e da pasta das classes, subindo até 3 níveis. */
	private static File procurar(String nome) {
		List<File> bases = new ArrayList<>();
		bases.add(new File(System.getProperty("user.dir", ".")));
		try {
			bases.add(new File(Som.class.getProtectionDomain().getCodeSource().getLocation().toURI()));
		} catch (Exception e) {
			// sem informação da pasta das classes
		}
		for (File base : bases) {
			File dir = base.getAbsoluteFile();
			for (int nivel = 0; nivel < 4 && dir != null; nivel++, dir = dir.getParentFile()) {
				if (dir.getParentFile() == null) {
					break; // não varre a raiz do disco
				}
				try (Stream<Path> achados = Files.find(dir.toPath(), 5, (p, a) -> a.isRegularFile()
						&& p.getFileName().toString().equalsIgnoreCase(nome))) {
					Path p = achados.findFirst().orElse(null);
					if (p != null) {
						return p.toFile();
					}
				} catch (Exception e) {
					// pasta sem permissão: segue para a próxima
				}
			}
		}
		return null;
	}

	/**
	 * Toca a música em repetição. Tenta a saída de áudio padrão e, se ela falhar,
	 * tenta cada uma das outras saídas do computador (fones, alto-falantes, HDMI...).
	 */
	private static void tocarMusica(Audio musica) {
		DataLine.Info info = new DataLine.Info(SourceDataLine.class, musica.formato);
		List<Mixer.Info> opcoes = new ArrayList<>();
		opcoes.add(null); // null = saída padrão do sistema
		for (Mixer.Info mi : AudioSystem.getMixerInfo()) {
			try {
				if (AudioSystem.getMixer(mi).isLineSupported(info)) {
					opcoes.add(mi);
				}
			} catch (Exception e) {
				// ignora saídas com problema
			}
		}
		for (Mixer.Info mi : opcoes) {
			if (!ativo) {
				return;
			}
			if (tocarEm(mi, musica, info)) {
				return;
			}
		}
		semAudio = true;
		StringBuilder saidas = new StringBuilder();
		for (Mixer.Info mi : AudioSystem.getMixerInfo()) {
			saidas.append(saidas.length() == 0 ? "" : ", ").append(mi.getName());
		}
		falhar("o Java não conseguiu usar nenhuma saída de áudio deste computador"
				+ (ultimoErro != null ? " (" + ultimoErro + ")" : "") + ". Saídas encontradas: "
				+ (saidas.length() == 0 ? "nenhuma" : saidas) + ".");
	}

	/** Tenta tocar a música numa saída. Devolve true se tocou até o jogo fechar. */
	private static boolean tocarEm(Mixer.Info mi, Audio musica, DataLine.Info info) {
		SourceDataLine linha = null;
		String nome = (mi == null) ? "saída padrão" : mi.getName();
		try {
			linha = (mi == null) ? AudioSystem.getSourceDataLine(musica.formato)
					: AudioSystem.getSourceDataLine(musica.formato, mi);
			linha.open(musica.formato);
			linha.start();
			saidaEscolhida = mi;
			System.out.println("Som: música tocando em: " + nome);

			byte[] bloco = new byte[4096];
			int frame = musica.formato.getFrameSize();
			int pos = 0;
			while (ativo) {
				int n = Math.min(bloco.length, musica.dados.length - pos);
				n -= n % frame;
				if (n <= 0) {
					pos = 0; // chegou ao fim: volta ao começo
					continue;
				}
				escalar(musica.dados, pos, bloco, n, ganho(GANHO_MUSICA));
				linha.write(bloco, 0, n);
				pos += n;
			}
			return true;
		} catch (Exception e) {
			ultimoErro = e.getClass().getSimpleName() + ": " + e.getMessage();
			System.err.println("Som: não deu para usar \"" + nome + "\": " + e);
			return false;
		} finally {
			if (linha != null) {
				linha.stop();
				linha.close();
			}
		}
	}

	/** Toca o som de seleção (ao mover entre as caixas). */
	public static void selecao() {
		Audio a = efeito;
		if (a == null || semAudio || Config.getVolume() <= 0) {
			return;
		}
		long agora = System.currentTimeMillis();
		if (agora - ultimoEfeito < 40) {
			return; // evita sons empilhados se a pessoa apertar muito rápido
		}
		ultimoEfeito = agora;

		byte[] saida = new byte[a.dados.length];
		escalar(a.dados, 0, saida, a.dados.length, ganho(GANHO_EFEITO));

		Thread t = new Thread(() -> {
			try {
				Mixer.Info escolhida = saidaEscolhida;
				Clip clip = (escolhida == null) ? AudioSystem.getClip() : AudioSystem.getClip(escolhida);
				clip.open(a.formato, saida, 0, saida.length);
				clip.addLineListener(ev -> {
					if (ev.getType() == LineEvent.Type.STOP) {
						clip.close();
					}
				});
				clip.start();
			} catch (Exception e) {
				System.err.println("Som: não foi possível tocar o efeito: " + e);
			}
		}, "som-selecao");
		t.setDaemon(true);
		t.start();
	}

	// ------------------------------------------------------------------

	/** Ganho de 0 a 1 a partir do volume geral (curva quadrática, mais natural ao ouvido). */
	private static double ganho(double base) {
		double v = Config.getVolume() / 100.0;
		return v * v * base;
	}

	/** Copia amostras de 16 bits (little-endian) multiplicando pelo ganho. */
	private static void escalar(byte[] origem, int de, byte[] destino, int quantidade, double ganho) {
		for (int i = 0; i + 1 < quantidade; i += 2) {
			int amostra = (short) ((origem[de + i + 1] << 8) | (origem[de + i] & 0xFF));
			amostra = (int) Math.round(amostra * ganho);
			destino[i] = (byte) (amostra & 0xFF);
			destino[i + 1] = (byte) ((amostra >> 8) & 0xFF);
		}
	}
}