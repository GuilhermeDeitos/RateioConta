# Etapas do projeto: Rateio de Conta

Avaliação de **Android Aplicado** (Ciclo de Vida, SQLite e Listas).

**Dupla:** Guilherme e Ruan.

O app divide a conta de uma refeição em grupo. **Despesas compartilhadas** (jantar, bebida da mesa) são divididas igualmente entre todos. **Despesas específicas** (a bebida que só uma pessoa pediu) ficam só com quem consumiu.

## Quem faz o quê

A divisão é por camada:

- **Guilherme:** banco de dados e regra do rateio.
- **Ruan:** telas em Jetpack Compose.

As duas partes se conectam pela interface `ContaRepository`, definida em [CONTRATOS.md](CONTRATOS.md). Com o contrato fechado, cada um trabalha sem precisar esperar o outro.

| Parte | Responsável | Questão |
|---|---|---|
| Criação do projeto e contratos de dados | **Guilherme** | — |
| Menu principal e navegação | Ruan | Q1 |
| Tela Cadastrar Pessoa (autocomplete) | Ruan | Q2 |
| Tela Lançar Despesas (CheckBox + Spinner) | Ruan | Q3 |
| Tela Ratear (lista) | **Guilherme** | Q4 |
| SQLite: `BancoHelper` e as 3 tabelas | **Guilherme** | Q2, Q3 |
| `SqliteContaRepository` | **Guilherme** | Q2, Q3, Q4 |
| Cálculo do rateio (`Rateio`) e teste | **Guilherme** | Q4 |
| `FakeContaRepository` (dados falsos) | Ruan | — |

**Code review cruzado:** todo código entra em `main` só depois da revisão do parceiro.

- **Guilherme** revisa o que o **Ruan** faz (as telas).
- **Ruan** revisa o que o **Guilherme** faz (banco, repositório, rateio e a tela Ratear).

Como funciona a revisão está na seção [Code review](#code-review).

## Documentos

- [CONTRATOS.md](CONTRATOS.md): esquema SQL, interface Kotlin, regras de validação e regra do rateio.

## Diagramas

As versões em HTML ficam em [`diagramas/`](diagramas/). As imagens abaixo foram exportadas delas.

### Modelo de dados (ER)

![Modelo de dados: tabelas todasAsPessoas, pessoaParaRatear e despesas](diagramas/er.png)

### Classes

![Classes: Telas chamam a interface ContaRepository, implementada por SqliteContaRepository](diagramas/classes.png)

### Sequência do rateio (Questão 4)

![Sequência: da tela de rateio até a lista com o valor de cada pessoa](diagramas/sequencia-rateio.png)

---

## Etapa 0: Projeto e contratos de dados

**Responsável:** Guilherme. **Revisão:** Ruan.

**Objetivo:** deixar o projeto criado e o contrato fechado, para que a Etapa 1 rode em paralelo.

### Guilherme

- [x] Definir os contratos de dados em [CONTRATOS.md](CONTRATOS.md): tabelas, interface, regras e caso de teste.
- [x] Desenhar os diagramas ER, de classes e de sequência.
- [ ] Criar o projeto no Android Studio dentro desta pasta (Empty Activity com Compose, linguagem Kotlin).
- [ ] Criar `data/Despesa.kt` e `data/ContaRepository.kt` exatamente como em [CONTRATOS.md](CONTRATOS.md).
- [ ] Subir o repositório no GitHub e dar acesso ao Ruan.
- [ ] Perguntar ao professor se pode usar Compose. O enunciado cita `EditText`, `AutoCompleteTextView` e `Spinner`, que são componentes de XML.

### Ruan

- [ ] Revisar [CONTRATOS.md](CONTRATOS.md) e apontar o que as telas ainda precisam.
- [ ] Mostrar ao Guilherme o básico de Compose (~15 min): `@Composable`, `remember { mutableStateOf() }`, `Column`, `Button`, `TextField`.

### Componentes do enunciado → Compose

| Enunciado (XML) | Compose |
|---|---|
| `EditText` | `OutlinedTextField` |
| `AutoCompleteTextView` | `ExposedDropdownMenuBox` + `OutlinedTextField` |
| `Spinner` | `ExposedDropdownMenuBox` (somente leitura) |
| `CheckBox` | `Checkbox` |
| Lista | `LazyColumn` |

**Pronto quando:** o projeto compila com a interface no código, o repositório está no GitHub e o Ruan aprovou o contrato.

---

## Etapa 1: Base em paralelo

### Guilherme: banco e regra do rateio

Branch: `feat/banco`

- [ ] `BancoHelper : SQLiteOpenHelper` cria as 3 tabelas com o SQL de [CONTRATOS.md §1](CONTRATOS.md#1-banco-sqlite).
- [ ] `SqliteContaRepository` implementa a interface seguindo as regras de [CONTRATOS.md §3](CONTRATOS.md#3-regras-de-cada-função).
- [ ] `object Rateio` com a regra de [CONTRATOS.md §4](CONTRATOS.md#4-regra-do-rateio).
- [ ] Teste unitário de `Rateio` com o exemplo do enunciado. Resultado esperado: 20 / 20 / 30.
- [ ] Nos intervalos, assistir a aula de Compose.
- [ ] Abrir o PR de `feat/banco`. **Revisão: Ruan.**

### Ruan: menu e esqueleto das telas

Branch: `feat/telas`

- [ ] `FakeContaRepository`: implementa a interface guardando tudo em listas na memória.
- [ ] Menu principal com 3 botões: Cadastrar Pessoas, Lançar Despesas, Ratear Conta (**Q1**).
- [ ] Navegação entre as telas.
- [ ] Esqueleto das 3 telas recebendo um `ContaRepository`.
- [ ] Abrir o PR de `feat/telas`. **Revisão: Guilherme.**

**Pronto quando:**

- o teste do rateio passa (Guilherme);
- dá para navegar pelas telas usando o repositório falso (Ruan);
- os dois PRs foram revisados, aprovados e mergeados em `main`.

---

## Etapa 2: Telas de verdade

### Guilherme: tela Ratear (Q4)

É a tela mais simples em Compose, boa para aprender.

- [ ] `RateioScreen`: uma `LazyColumn` com nome e valor de cada pessoa, em reais com 2 casas.
- [ ] Quando a lista vier vazia, mostrar um aviso pedindo para cadastrar pessoas (é o `ALT` do [diagrama de sequência](diagramas/sequencia-rateio.html)).
- [ ] Abrir o PR (branch `feat/tela-rateio`). **Revisão: Ruan.**

### Ruan: Cadastrar Pessoa (Q2) e Lançar Despesas (Q3)

- [ ] **Cadastrar Pessoa:**
  - campo com autocomplete que chama `buscarSugestoes` a cada letra;
  - o botão **Cadastrar** chama `cadastrarPessoa` e limpa o campo.
- [ ] **Lançar Despesas:**
  - campo **Valor da Despesa** com teclado numérico;
  - `Checkbox` **Despesa Compartilhada**;
  - lista **Quem Paga** com os nomes de `listarPessoasRateio`;
  - quando a despesa for compartilhada, **Quem Paga fica desabilitado** e vai `null`;
  - o botão **Adicionar Despesa** chama `adicionarDespesa`.
- [ ] Abrir um PR por tela (`feat/tela-cadastro`, `feat/tela-despesa`). **Revisão: Guilherme.**

**Pronto quando:** as 4 telas funcionam e os PRs da etapa foram revisados, aprovados e mergeados.

---

## Etapa 3: Integração (Guilherme e Ruan)

- [ ] Trocar `FakeContaRepository` por `SqliteContaRepository` (branch `feat/integracao`; quem abrir o PR, o outro revisa).
- [ ] Refazer no app o exemplo do enunciado e conferir os valores 20 / 20 / 30.
- [ ] **Ciclo de vida** (é o tema da avaliação): girar a tela com campos preenchidos. Nada pode se perder. Usar `rememberSaveable` ou um `ViewModel`.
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
| Ruan | **Guilherme** | Menu, navegação, `FakeContaRepository`, telas Cadastrar Pessoa e Lançar Despesas |
| Guilherme | **Ruan** | `BancoHelper`, `SqliteContaRepository`, `Rateio` e teste, tela Ratear |

### Fluxo

1. O autor abre o PR com uma descrição curta: o que fez, como testar e um print, se for tela.
2. O revisor lê o código e roda o app na branch.
3. O revisor aprova ou pede mudanças, com comentários na linha do problema.
4. O autor corrige e responde cada comentário.
5. Com o PR aprovado, **o autor** faz o merge.

**Prazo:** revisar em até 1 dia, para não travar o parceiro.

### Checklist do revisor

**Para todo PR:**

- [ ] Compila e roda.
- [ ] Faz o que a tarefa pede, e só isso.
- [ ] Segue [CONTRATOS.md](CONTRATOS.md): nomes, assinaturas e regras.
- [ ] Os nomes de variáveis e funções explicam o que fazem.

**PR de banco ou regra (Ruan revisa):**

- [ ] O SQL usa `?` / `ContentValues`, nunca concatena texto do usuário.
- [ ] As validações com `require(...)` estão nas funções.
- [ ] O teste do rateio passa com o exemplo 20 / 20 / 30.

**PR de tela (Guilherme revisa):**

- [ ] A tela valida a entrada antes de chamar o repositório e mostra a mensagem ao usuário.
- [ ] Girar a tela não perde o que foi digitado.
- [ ] O caso de borda da tela foi tratado (lista vazia, valor inválido, Quem Paga sem escolha).
