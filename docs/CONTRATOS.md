# Etapas do projeto: Rateio de Conta
Avaliação de Android Aplicado (Ciclo de Vida, SQLite e Listas).

**Dupla:** Guilherme e Ruan.

O app divide a conta de uma refeição em grupo. Despesas compartilhadas (jantar, bebida da mesa) são divididas igualmente entre todos. Despesas específicas (a bebida que só uma pessoa pediu) ficam só com quem consumiu.

## Quem faz o quê
A divisão é por camada:

- **Guilherme:** banco de dados e regra do rateio.
- **Ruan:** telas em XML (Views) com Activities em Kotlin.

As duas partes se conectam pela interface `ContaRepository`, definida em [CONTRATOS.md](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md). Com o contrato fechado, cada um trabalha sem precisar esperar o outro.

| Parte | Responsável | Questão |
|---|---|---|
| Criação do projeto e contratos de dados | Guilherme | — |
| Menu principal e navegação | Ruan | Q1 |
| Tela Cadastrar Pessoa (autocomplete) | Ruan | Q2 |
| Tela Lançar Despesas (CheckBox + Spinner) | Ruan | Q3 |
| Tela Ratear (lista) | Guilherme | Q4 |
| SQLite: BancoHelper e as 3 tabelas | Guilherme | Q2, Q3 |
| SqliteContaRepository | Guilherme | Q2, Q3, Q4 |
| Cálculo do rateio (Rateio) e teste | Guilherme | Q4 |
| FakeContaRepository (dados falsos) | Ruan | — |

**Code review cruzado:** todo código entra em `main` só depois da revisão do parceiro.

- Guilherme revisa o que o Ruan faz (as telas).
- Ruan revisa o que o Guilherme faz (banco, repositório, rateio e a tela Ratear).

Como funciona a revisão está na seção [Code review](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/ETAPAS.md#code-review).

## Documentos
[CONTRATOS.md](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md): esquema SQL, interface Kotlin, regras de validação e regra do rateio.

## Diagramas
As versões em HTML ficam em [diagramas/](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/diagramas). As imagens abaixo foram exportadas delas.

**Modelo de dados (ER)**
[Modelo de dados: tabelas todasAsPessoas, pessoaParaRatear e despesas](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/diagramas/er.png)

**Classes**
[Classes: Telas chamam a interface ContaRepository, implementada por SqliteContaRepository](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/diagramas/classes.png)

**Sequência do rateio (Questão 4)**
[Sequência: da tela de rateio até a lista com o valor de cada pessoa](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/diagramas/sequencia-rateio.png)

> Nota: os diagramas de classes e sequência foram feitos pensando em "telas". Ao usar XML, onde estiver "tela" leia-se "Activity" (por exemplo, `RateioActivity`). Se quiser, atualize os nomes nos diagramas.

---

## Etapa 0: Projeto e contratos de dados
**Responsável:** Guilherme. **Revisão:** Ruan.

**Objetivo:** deixar o projeto criado e o contrato fechado, para que a Etapa 1 rode em paralelo.

**Guilherme**
- [ ] Definir os contratos de dados em [CONTRATOS.md](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md): tabelas, interface, regras e caso de teste.
- [ ] Desenhar os diagramas ER, de classes e de sequência.
- [ ] Criar o projeto no Android Studio dentro desta pasta (**Empty Views Activity**, linguagem Kotlin, com ViewBinding habilitado em `build.gradle`).
- [ ] Criar `data/Despesa.kt` e `data/ContaRepository.kt` exatamente como em [CONTRATOS.md](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md).
- [ ] Subir o repositório no GitHub e dar acesso ao Ruan.

**Ruan**
- [ ] Revisar [CONTRATOS.md](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md) e apontar o que as telas ainda precisam.
- [ ] Mostrar ao Guilherme o básico de telas em XML (~15 min): arquivo de layout, `LinearLayout`, `EditText`, `Button`, `ViewBinding` (ou `findViewById`), `setOnClickListener` e `ArrayAdapter`.

### Componentes do enunciado
Como o enunciado já usa componentes de XML, não há conversão:

| Componente | Uso no app |
|---|---|
| `EditText` | Valor da despesa (`inputType="numberDecimal"`) |
| `AutoCompleteTextView` | Nome da pessoa, com sugestões de `buscarSugestoes` |
| `Spinner` | Quem Paga |
| `CheckBox` | Despesa Compartilhada |
| `ListView` (ou `RecyclerView`) | Lista do rateio |

**Pronto quando:** o projeto compila com a interface no código, o repositório está no GitHub e o Ruan aprovou o contrato.

---

## Etapa 1: Base em paralelo

### Guilherme: banco e regra do rateio
**Branch:** `feat/banco`

- [ ] `BancoHelper : SQLiteOpenHelper` cria as 3 tabelas com o SQL de [CONTRATOS.md §1](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md#1-banco-sqlite).
- [ ] `SqliteContaRepository` implementa a interface seguindo as regras de [CONTRATOS.md §3](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md#3-regras-de-cada-fun%C3%A7%C3%A3o).
- [ ] `object Rateio` com a regra de [CONTRATOS.md §4](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md#4-regra-do-rateio).
- [ ] Teste unitário de `Rateio` com o exemplo do enunciado. Resultado esperado: 20 / 20 / 30.
- [ ] Nos intervalos, rever a aula de listas e adapters (`ArrayAdapter`, `ListView`).
- [ ] Abrir o PR de `feat/banco`. **Revisão:** Ruan.

### Ruan: menu e esqueleto das telas
**Branch:** `feat/telas`

- [ ] `FakeContaRepository`: implementa a interface guardando tudo em listas na memória.
- [ ] `MainActivity` com layout XML e 3 botões: Cadastrar Pessoas, Lançar Despesas, Ratear Conta (Q1).
- [ ] Navegação entre as telas com `Intent` e `startActivity`.
- [ ] Esqueleto das 3 Activities (`CadastroActivity`, `DespesaActivity`, `RateioActivity`) com seus layouts XML, todas declaradas no `AndroidManifest.xml`.
- [ ] Um jeito simples de compartilhar o repositório entre as Activities (por exemplo, um `object RepositorioProvider` ou a classe `Application`).
- [ ] Abrir o PR de `feat/telas`. **Revisão:** Guilherme.

**Pronto quando:**
- o teste do rateio passa (Guilherme);
- dá para navegar pelas telas usando o repositório falso (Ruan);
- os dois PRs foram revisados, aprovados e mergeados em `main`.

---

## Etapa 2: Telas de verdade

### Guilherme: tela Ratear (Q4)
É a tela mais simples, boa para aprender.

- [ ] `activity_rateio.xml` com um `ListView` e um `TextView` de aviso.
- [ ] `RateioActivity`: preenche o `ListView` com um `ArrayAdapter` mostrando nome e valor de cada pessoa, em reais com 2 casas.
- [ ] Quando a lista vier vazia, mostrar o aviso pedindo para cadastrar pessoas (é o ALT do [diagrama de sequência](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/diagramas/sequencia-rateio.html)).
- [ ] Abrir o PR (branch `feat/tela-rateio`). **Revisão:** Ruan.

### Ruan: Cadastrar Pessoa (Q2) e Lançar Despesas (Q3)
- [ ] **Cadastrar Pessoa:**
  - `AutoCompleteTextView` que chama `buscarSugestoes` a cada letra (`addTextChangedListener`) e atualiza o `ArrayAdapter`;
  - o botão Cadastrar chama `cadastrarPessoa` e limpa o campo.
- [ ] **Lançar Despesas:**
  - `EditText` Valor da Despesa com teclado numérico;
  - `CheckBox` Despesa Compartilhada;
  - `Spinner` Quem Paga com os nomes de `listarPessoasRateio`;
  - quando a despesa for compartilhada, o `Spinner` fica desabilitado (`isEnabled = false`) e o valor enviado é `null`;
  - o botão Adicionar Despesa chama `adicionarDespesa`.
- [ ] Abrir um PR por tela (`feat/tela-cadastro`, `feat/tela-despesa`). **Revisão:** Guilherme.

**Pronto quando:** as 4 telas funcionam e os PRs da etapa foram revisados, aprovados e mergeados.

---

## Etapa 3: Integração (Guilherme e Ruan)
- [ ] Trocar `FakeContaRepository` por `SqliteContaRepository` (branch `feat/integracao`; quem abrir o PR, o outro revisa).
- [ ] Refazer no app o exemplo do enunciado e conferir os valores 20 / 20 / 30.
- [ ] **Ciclo de vida (é o tema da avaliação):** girar a tela com campos preenchidos. Nada pode se perder.
  - `EditText`, `CheckBox` e `AutoCompleteTextView` com `android:id` salvam o próprio estado automaticamente, mas conferir.
  - Para o que não é salvo sozinho (item do `Spinner`, lista carregada), usar `onSaveInstanceState` / `onRestoreInstanceState` ou um `ViewModel`.
  - Evitar recriar o banco ou refazer consultas desnecessárias a cada rotação.
- [ ] Testar os casos de borda:
  - [ ] valor da despesa vazio, zero ou com vírgula;
  - [ ] ratear sem ninguém cadastrado;
  - [ ] cadastrar o mesmo nome duas vezes, inclusive com maiúsculas diferentes;
  - [ ] despesa específica sem ninguém escolhido em Quem Paga (bloquear o botão);
  - [ ] lançar despesa antes de cadastrar pessoas.

**Pronto quando:** o exemplo do enunciado dá o resultado certo e nenhum caso de borda trava o app.

---

## Etapa 4: Revisão e entrega (Guilherme e Ruan)
- [ ] Cada um explica ao outro o código que não escreveu: Guilherme explica o banco, Ruan explica as telas.
- [ ] Conferir se os nomes das tabelas são os do enunciado (`todasAsPessoas`, `pessoaParaRatear`, `despesas`).
- [ ] Gravar um vídeo curto ou tirar prints do fluxo completo, se o professor pedir.
- [ ] Entregar.

---

## Como trabalhar no Git
- `main` só recebe código que compila e que foi revisado.
- Cada tarefa tem sua branch (`feat/...`) e entra em `main` por Pull Request.
- Mensagens de commit curtas e no imperativo: `adiciona tabela despesas`, `cria tela de rateio`.

## Code review

| Autor | Revisor | O que revisa |
|---|---|---|
| Ruan | Guilherme | Menu, navegação, FakeContaRepository, telas Cadastrar Pessoa e Lançar Despesas (Activities e layouts XML) |
| Guilherme | Ruan | BancoHelper, SqliteContaRepository, Rateio e teste, tela Ratear |

### Fluxo
1. O autor abre o PR com uma descrição curta: o que fez, como testar e um print, se for tela.
2. O revisor lê o código e roda o app na branch.
3. O revisor aprova ou pede mudanças, com comentários na linha do problema.
4. O autor corrige e responde cada comentário.
5. Com o PR aprovado, o autor faz o merge.

**Prazo:** revisar em até 1 dia, para não travar o parceiro.

### Checklist do revisor
**Para todo PR:**
- [ ] Compila e roda.
- [ ] Faz o que a tarefa pede, e só isso.
- [ ] Segue [CONTRATOS.md](https://github.com/GuilhermeDeitos/RateioConta/blob/main/docs/CONTRATOS.md): nomes, assinaturas e regras.
- [ ] Os nomes de variáveis e funções explicam o que fazem.

**PR de banco ou regra (Ruan revisa):**
- [ ] O SQL usa `?` / `ContentValues`, nunca concatena texto do usuário.
- [ ] As validações com `require(...)` estão nas funções.
- [ ] O teste do rateio passa com o exemplo 20 / 20 / 30.

**PR de tela (Guilherme revisa):**
- [ ] A Activity valida a entrada antes de chamar o repositório e mostra a mensagem ao usuário (`Toast` ou `error` do `EditText`).
- [ ] O layout XML tem `android:id` nos campos e usa `strings.xml` para os textos.
- [ ] Girar a tela não perde o que foi digitado.
- [ ] O caso de borda da tela foi tratado (lista vazia, valor inválido, Quem Paga sem escolha).
