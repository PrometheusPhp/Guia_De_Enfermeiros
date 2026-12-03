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

import java.util.ArrayList;
import java.util.List;

/**
 * Banco de medicamentos, sintomas e nomes de pacientes.
 *
 * ATENÇÃO: os dados abaixo são apenas EXEMPLOS PROVISÓRIOS para testar o jogo.
 * Devem ser substituídos pelos dados validados pela enfermeira.
 * Para trocar, basta editar os comandos adicionar(...) no bloco static.
 */
public class BancoDeDados {

	public static final String AVISO = "Conteúdo de exemplo: substituir pelos dados validados pela enfermeira.";

	public static final List<Medicamento> MEDICAMENTOS = new ArrayList<>();
	public static final List<Caso> CASOS = new ArrayList<>();

	public static final String[] NOMES = { "Maria", "José", "Ana", "Carlos", "Lúcia", "Pedro", "Joana", "Marcos",
			"Helena", "Paulo", "Sandra", "Roberto" };

	static {
		// adicionar(nome do remédio, para que serve, fala do paciente)
		adicionar("Dipirona", "Febre", "Estou com febre de 39 graus desde ontem à noite.");
		adicionar("Paracetamol", "Dor de cabeça leve", "Estou com uma dor de cabeça leve desde hoje cedo.");
		adicionar("Omeprazol", "Azia e queimação no estômago", "Sinto uma queimação forte no estômago depois de comer.");
		adicionar("Loratadina", "Alergia (coriza e coceira)", "Estou com coriza, os olhos coçando e espirrando muito.");
		adicionar("Dimenidrato", "Enjoo e tontura em viagem", "Estou enjoado e tonto desde que entrei no ônibus.");
		adicionar("Salbutamol", "Falta de ar e chiado no peito", "Estou com falta de ar e um chiado no peito.");
		adicionar("Ibuprofeno", "Dor e inchaço por inflamação", "Torci o tornozelo, ele está doendo e inchado.");
		adicionar("Loperamida", "Diarreia", "Estou com diarreia desde cedo, já fui ao banheiro várias vezes.");
		adicionar("Ambroxol", "Tosse com catarro", "Estou com tosse e muito catarro no peito.");
		adicionar("Escopolamina", "Cólica abdominal", "Estou com uma cólica forte na barriga.");
		adicionar("Simeticona", "Gases", "Minha barriga está inchada e cheia de gases.");
		adicionar("Sais de reidratação oral", "Desidratação",
				"Vomitei o dia todo e estou com a boca seca, muita sede e tontura.");
	}

	private static void adicionar(String nome, String indicacao, String fala) {
		Medicamento m = new Medicamento(nome, indicacao);
		MEDICAMENTOS.add(m);
		CASOS.add(new Caso(fala, m));
	}

	/** Um caso clinico: o que o paciente fala e qual e o medicamento correto. */
	public static class Caso {

		private final String fala;
		private final Medicamento correto;

		public Caso(String fala, Medicamento correto) {
			this.fala = fala;
			this.correto = correto;
		}

		public String getFala() {
			return fala;
		}

		public Medicamento getCorreto() {
			return correto;
		}
	}

	/** Um medicamento e para qual sintoma ele serve. */
	public static class Medicamento {

		private final String nome;
		private final String indicacao;

		public Medicamento(String nome, String indicacao) {
			this.nome = nome;
			this.indicacao = indicacao;
		}

		public String getNome() {
			return nome;
		}

		public String getIndicacao() {
			return indicacao;
		}

		@Override
		public String toString() {
			return nome;
		}
	}
}
