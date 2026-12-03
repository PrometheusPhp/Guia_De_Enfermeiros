# 🏥 Guia de Enfermeiros (Treinamento de Enfermagem)

Jogo de treinamento desenvolvido em **Java** com interface gráfica em **Swing**, em pixel art. O jogador atende pacientes e escolhe, entre **5 medicamentos**, o mais adequado ao sintoma de cada um. O projeto usa a arquitetura **MVC (Model-View-Controller)** e foi feito para a disciplina de Programação Orientada a Objetos (Turma **TI29**).

**Criador do jogo:** Bruno Amaral dos Santos
**Equipe:** Bruno Amaral dos Santos, Fernando Bitencourt Silveira e Daniel Antunes

> ⚠️ **Aviso:** os **12 medicamentos e casos clínicos** do jogo são **provisórios e didáticos**. Antes de qualquer uso real, precisam ser validados por um profissional de enfermagem.

---

## 📋 Funcionalidades

* **Dois modos de jogo:**
  * **Normal (`PartidaNormal`):** 10 consultas diferentes. No fim, o resultado é a **porcentagem de acertos** e a lista de pacientes. O **Manual de Medicamentos** pode ser aberto com a tecla **TAB**.
  * **Avançado (`PartidaAvancada`):** a enfermeira caminha por 10 casas até a placa **SAÍDA**. Cada **acerto avança** uma casa e cada **erro volta** uma (na primeira casa ela fica parada). Não há limite de consultas e o resultado é **quantas consultas foram necessárias**. O **TAB é bloqueado**.
* **5 alternativas por consulta:** o medicamento correto e outros 4 sorteados da base, embaralhados.
* **Feedback imediato** de acerto ou erro e animação da enfermeira no modo Avançado.
* **Manual de Medicamentos** com a tabela de remédios e indicações.
* **Recordes salvos no computador** (maior porcentagem no Normal, menor número de consultas no Avançado), junto com o volume e o tema.
* **Tema claro e escuro**, música de fundo e som de seleção, com menu de **Sons** (volume de 0 a 100).
* **Controles pelo mouse ou teclado:** teclas **1 a 5**, setas ou **W/A/S/D**, **ENTER** para confirmar e **ESC** para abandonar a partida (com tela de confirmação).

---

## 🏗️ Arquitetura e Estrutura do Projeto

O código-fonte está organizado em cinco pastas dentro de `src/`, no estilo da aula de MVC (**20 arquivos `.java`** e **2 arquivos de som**):

```text
treinamento/
├── LEIAME.txt
├── README.md                      # Este arquivo
├── verificar.bat                  # Confere pastas e arquivos (Windows)
├── verificar.sh                   # Confere pastas e arquivos (Linux e Mac)
└── src/
    ├── main/
    │   └── Principal.java         # Ponto de entrada (único método main)
    ├── model/
    │   ├── Partida.java           # Classe abstrata (método-modelo e fábrica)
    │   ├── PartidaNormal.java     # Regras do modo Normal
    │   ├── PartidaAvancada.java   # Regras do modo Avançado
    │   ├── BancoDeDados.java      # 12 medicamentos e casos (Medicamento e Caso)
    │   └── Config.java            # Volume, tema e recordes (Preferences)
    ├── view/
    │   ├── Janela.java            # Janela principal (CardLayout) e bloqueio do TAB
    │   ├── TelaBase.java          # Classe abstrata das telas
    │   ├── TelaMenu.java          # Menu, escolha de modo e confirmação
    │   ├── TelaConsulta.java      # Paciente, 5 opções e animação
    │   ├── TelaResultado.java     # Resultado da partida
    │   ├── TelaManual.java        # Manual de Medicamentos
    │   ├── TelaInstrucoes.java    # Instruções do jogo
    │   ├── TelaSons.java          # Volume da música e dos sons
    │   ├── Cena.java              # Pixel art: cenário e enfermeira
    │   ├── Componentes.java       # Botões e caixas reutilizáveis
    │   ├── Tema.java              # Cores dos temas claro e escuro
    │   ├── FundoHospital.java     # Fundo de hospital
    │   └── Som.java               # Reprodução dos arquivos de áudio
    ├── controller/
    │   └── Controlador.java       # Liga a View ao Model
    └── audio/
        ├── musica.wav             # Música de fundo
        └── selecao.wav            # Som ao selecionar
```

**Conceitos de POO aplicados:** abstração (`Partida`, `TelaBase`), herança, polimorfismo (`aoResponder`), encapsulamento (`Config`), método-modelo (`Partida.responder()` é `final`) e fábrica (`Partida.criar(Modo)`).

---

## 🚀 Como Executar

O jogo roda em qualquer computador com Java instalado. Escolha **uma** das opções: NetBeans, VS Code ou terminal.

### Pré-requisitos

* **JDK** (Java Development Kit) instalado. O código compila a partir do **Java 8** e foi testado com o **JDK 21**. Recomenda-se o JDK 17 ou superior. É preciso o **JDK**, não só o JRE.
* Para conferir, abra um terminal e digite `javac -version`. Se aparecer um número de versão, está instalado. Se aparecer "não é reconhecido como comando", instale o JDK e abra o terminal de novo.
* **Apache NetBeans** (recomendado) ou **VS Code** com a extensão *Extension Pack for Java*.

### 1. Baixar o projeto

1. Entre no repositório oficial do projeto no GitHub: https://github.com/PrometheusPhp/Guia_De_Enfermeiros.git
2. Clique no botão verde **Code** e depois em **Download ZIP**. (Ou use o arquivo `treinamento.zip` entregue pela equipe.)
3. Clique com o botão direito no arquivo baixado e escolha **Extrair tudo**.

> Se o repositório ainda tiver a versão antiga (pacote `treinamento`), use o `treinamento.zip`, que é a versão MVC atual.

### Pasta do projeto

Todas as opções partem da **pasta do projeto**, que é a que contém a pasta `src`:

```text
treinamento/           <- pasta do projeto (é ela que se abre no NetBeans e no VS Code)
└── src/
    ├── main/
    ├── model/
    ├── view/
    ├── controller/
    └── audio/
```

> **Importante:** a pasta `audio` precisa ficar **dentro de `src`**, ao lado de `main`. É de lá que o jogo carrega `musica.wav` e `selecao.wav`.

---

### 🟦 Opção 1: Apache NetBeans

**A) Abrir o projeto que já existe (caminho mais simples)**

1. Abra o NetBeans e vá em **File → Open Project**.
2. Escolha a pasta extraída e clique em **Open Project**.
3. Clique com o botão direito no projeto, escolha **Clean and Build** e confira se o painel **Output** termina com `BUILD SUCCESSFUL`.
4. Clique no botão verde **Run Project** (▶) ou aperte **F6**. A janela do jogo abre.

Se o botão Run pedir uma classe principal, vá em **botão direito no projeto → Properties → Run**, clique em **Browse** ao lado de **Main Class**, selecione `main.Principal` e confirme com **OK**.

**B) Criar o projeto a partir dos arquivos `.java`**

1. Vá em **File → New Project → Java with Ant → Java Application** e clique em **Next**.
2. Digite o nome do projeto, **desmarque "Create Main Class"** e clique em **Finish**.
3. Na aba **Projects**, clique com o botão direito em **Source Packages → New → Java Package** e crie, um de cada vez, os pacotes `main`, `model`, `view`, `controller` e `audio`.
4. No Explorador de Arquivos, abra a pasta do projeto, entre em `src` e cole os arquivos dentro da pasta de cada pacote (os dois `.wav` vão em `audio`). De volta ao NetBeans, eles aparecem nos pacotes. Se não aparecerem, clique com o botão direito no projeto, escolha **Close** e abra de novo com **File → Open Project**.
5. Defina a classe principal: **botão direito no projeto → Properties → Run → Main Class → Browse → `main.Principal` → OK**.
6. Faça **Clean and Build** e depois **Run Project** (**F6**).

**Atalho sem configurar a classe principal:** abra o pacote `main`, clique com o botão direito em `Principal.java` e escolha **Run File** (ou **Shift+F6**).

**Problemas comuns no NetBeans**

| O que aparece | O que fazer |
|---|---|
| `Arquivo de áudio não encontrado: selecao.wav / musica.wav` | A pasta `audio` não está dentro de `src`, ou existe um pacote repetido (ex.: `treinamento.treinamento`). Veja a seção "Conferir pastas, arquivos e som". |
| O botão Run pede "Main class" ou não faz nada | Defina a classe principal: **Properties → Run → Main Class → `main.Principal`**. |
| Erros de "package does not exist" | A pasta ou o nome do pacote está errado. A primeira linha de cada arquivo (por exemplo `package model;`) precisa combinar com a pasta onde ele está. |
| Sobrou o pacote antigo `treinamento` | Apague-o do projeto. A versão MVC usa só `main`, `model`, `view`, `controller` e `audio`. |
| Acentos aparecem como `?` ou símbolos estranhos | **Properties → Sources → Encoding → UTF-8**, e depois **Clean and Build**. |
| `Warning: ... modified in the future` | É só um aviso sobre a data dos arquivos. Não impede nada. |

---

### 🟪 Opção 2: Visual Studio Code

**Preparação (só na primeira vez)**

1. Instale o **JDK 17 ou superior** e confira com `javac -version`.
2. Instale o **VS Code**.
3. Abra a aba de extensões (**Ctrl+Shift+X**), procure **Extension Pack for Java** (da Microsoft) e clique em **Install**. Depois feche e abra o VS Code.

**Abrir o projeto**

1. Vá em **File → Open Folder**.
2. Escolha a **pasta que contém a `src`**, e não a própria `src`.
3. Se aparecer "Você confia nos autores desta pasta?", clique em **Sim, confio nos autores**.
4. No painel da esquerda, confira se aparece `src` com `main`, `model`, `view`, `controller` e `audio`.
5. Espere a barra azul de baixo mostrar **Java: Ready**.

**Rodar o jogo**

1. Abra o arquivo `src/main/Principal.java`.
2. Clique em **Run**, que aparece logo acima da linha `public static void main`, ou no botão de triângulo (▷) no canto superior direito.

**Problemas comuns no VS Code**

| O que aparece | O que fazer |
|---|---|
| O botão **Run** não aparece | Espere o `Java: Ready` na barra inferior e clique em um ponto do `Principal.java`. Confirme que a extensão **Extension Pack for Java** está instalada. |
| Erros em vermelho em todos os arquivos | Provavelmente a pasta aberta é a `src`. Use **File → Close Folder** e abra a pasta que **contém** a `src`. |
| Sem som | Confirme que a pasta `audio` está dentro de `src` e que o volume do computador e o do jogo (botão **Sons**) não estão no zero. |

---

### ⬛ Opção 3: Terminal (sem IDE)

1. Abra um terminal **dentro da pasta do projeto**. No Windows, entre na pasta no Explorador de Arquivos, clique na barra de endereço, digite `cmd` e aperte Enter.
2. Confira com `dir src` (Windows) ou `ls src` (Linux e Mac). Devem aparecer `audio`, `controller`, `main`, `model` e `view`.
3. Compile e copie os sons para a pasta de saída:

**Windows**

```bash
mkdir out
javac -encoding UTF-8 -d out -sourcepath src src/main/Principal.java
xcopy src\audio out\audio\ /E /I
```

**Linux e Mac**

```bash
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src src/main/Principal.java
cp -r src/audio out/audio
```

Quando dá certo, o `javac` não escreve nada.

4. Execute:

```bash
java -cp out main.Principal
```

> O parâmetro `-encoding UTF-8` é importante: sem ele, no Windows, os acentos do código podem sair errados.

---

## 🔄 Fluxo Básico de Uso

1. Inicie a aplicação (`Principal`). O menu abre com os recordes de cada modo.
2. Clique em **Iniciar** e escolha o modo **Normal** ou **Avançado**.
3. Leia o sintoma do paciente e escolha um dos 5 medicamentos (mouse, teclas **1 a 5**, setas/**W/A/S/D** e **ENTER**).
4. No **Normal**, atenda as 10 consultas. Use **TAB** para consultar o Manual. No **Avançado**, acerte para a enfermeira chegar à **SAÍDA** (o TAB não funciona).
5. Na tela de **Resultado**, confira a porcentagem (Normal) ou o número de consultas (Avançado) e se bateu o recorde.
6. Use o botão **Sons** para ajustar a música e o volume, e o botão de tema para alternar entre claro e escuro. **ESC** abandona a partida, com confirmação.

---

## ✅ Conferir pastas, arquivos e som

### Conferência automática (recomendada)

* **Windows:** copie o `verificar.bat` para a pasta do projeto (a que contém `src`) e dê dois cliques.
* **Linux e Mac:** na pasta do projeto, rode `sh verificar.sh`.

O verificador mostra `[OK]`, `[FALTA]` ou `[VAZIO]` para cada pasta e arquivo, inclusive `musica.wav` e `selecao.wav`, confere as **20 classes**, avisa se sobrou a pasta antiga `src/treinamento` e, se existir `build/classes`, confere se os sons foram copiados para lá. No fim aparece **TUDO CERTO** ou a quantidade de itens com problema.

### Conferência manual

1. Abra `src` e veja se existem as 5 pastas: `main`, `model`, `view`, `controller` e `audio`.
2. Conte os arquivos `.java`: **1** (`main`) + **5** (`model`) + **13** (`view`) + **1** (`controller`) = **20**.
3. Abra `src/audio` e confirme os **dois** arquivos: `musica.wav` e `selecao.wav`, com esses nomes exatos, em minúsculas e sem espaços. A `musica.wav` tem vários MB (não pode ter 0 KB).
4. Os sons precisam ser **`.wav`**. Arquivos `.mp3` não tocam neste jogo.

### Conferir o som no NetBeans

1. **Properties → Run → Main Class:** `main.Principal`.
2. Faça **Clean and Build** e depois **Run**.
3. Na aba **Files**, abra `build → classes` e confirme que existe a pasta `audio` com `musica.wav` e `selecao.wav`. O NetBeans copia os sons sozinho; se a pasta não existir, os sons não estavam dentro de `src`.
4. Ao abrir o jogo, a música toca no menu e o clique nos botões faz o som de seleção. Confira também se o volume do computador e o do jogo não estão no zero.

### Se o som não sair (passo a passo)

1. Veja o painel **Output** do NetBeans (ou o terminal). O jogo escreve mensagens que começam com `Som:`:
   * `Som: música tocando em: ...` — o som está sendo enviado para essa saída de áudio. Se você não ouve, o problema é o volume ou a saída escolhida no Windows.
   * `Som: o volume do jogo está em 0` — abra **Sons** no menu e aumente o volume.
   * `Arquivo de áudio não encontrado` — a pasta `audio` não está dentro de `src` (veja a seção de conferência abaixo).
   * `Som: nenhuma saída de áudio funcionou` — o Java não conseguiu abrir nenhuma saída do computador (veja o próximo item).
2. O jogo agora tenta **todas as saídas de áudio** do computador (fones, alto-falantes, HDMI, Bluetooth) até uma funcionar. Se a saída padrão do Windows for um dispositivo desligado ou virtual, troque-a para os alto-falantes ou fones em **Configurações → Sistema → Som** e abra o jogo de novo.
3. Feche outros programas que estejam usando o áudio em modo exclusivo e abra o jogo de novo.
4. Os arquivos precisam ser `.wav` PCM de 16 bits (os que acompanham o projeto já são). Se trocar por outro arquivo, use o mesmo formato e o mesmo nome.

### Se o som ou algum arquivo não for encontrado

* Confirme que `audio` está **dentro de `src`**, no mesmo nível de `main`.
* Confirme que não há pasta repetida (ex.: `src/treinamento/treinamento/...`). Se houver o pacote antigo `treinamento`, apague-o.
* Feche e abra o projeto e faça **Clean and Build** de novo.
* Se faltar uma classe, compare com a lista da seção "Arquitetura" e copie o arquivo do `treinamento.zip` original.

---

## 📤 Entrega: como chegar à pasta do grupo

1. No portal (Moodle), entre no curso **T129** e role até o tópico **"16ª Aula 04/11 - Demonstração do PONG e Construindo Jogo"**.
2. Abra a tarefa **"TAREFA - IMPLEMENTANDO GAME"** (aberta em 04/11/2026, vencimento em 01/12/2026, 00:00). Confirme com o professor se ainda aceita entrega.
3. Abaixo da tarefa estão as instruções: criar um repositório, criar uma pasta com o nome do grupo e postar todo o material do projeto no link **AQUI**.
4. O link abre o **Google Drive**. Vá em **Compartilhados comigo → T29-2026 → Bruno , Fernando e Daniel**.
5. Envie os arquivos com **Novo → Upload de arquivo** (ou arrastando). A pasta do jogo deve ir compactada em `.zip`.

**Conferência da pasta do grupo no Drive:**

- [ ] `treinamento.zip` (jogo completo, versão MVC)
- [ ] Documentação do projeto (`Documentacao_Projeto_Treinamento_Enfermagem_melhorada.docx`)
- [ ] Modelagem e Planejamento (PDF)
- [ ] Elementos, bibliotecas e esboços (PDF)
- [ ] Explicação do código, versão MVC (PDF)
- [ ] Apresentação de 15 minutos (PDF) e, se quiser, a apresentação simples
- [ ] Vídeo `treinamento_video.mp4` (1 min 30)
- [ ] Tutorial do Sistema e Questionário (teste de usabilidade com 2 colegas)

> Já existe um `treinamento.zip` no Drive, da versão **antiga** (pacote `treinamento`). Apague-o e envie este, que é a versão MVC, para ninguém abrir a versão errada.

---

## 👥 Créditos

Projeto Game POO, Turma TI29. **Criador do jogo: Bruno Amaral dos Santos.** Equipe: Bruno Amaral dos Santos, Fernando Bitencourt Silveira e Daniel Antunes.
