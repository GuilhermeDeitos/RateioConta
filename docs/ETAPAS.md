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
| Tela Ratear (lista) | **Guilherme**, com revisão do Ruan | Q4 |
| SQLite: `BancoHelper` e as 3 tabelas | **Guilherme** | Q2, Q3 |
| `SqliteContaRepository` | **Guilherme** | Q2, Q3, Q4 |
| Cálculo do rateio (`Rateio`) e teste | **Guilherme** | Q4 |
| `FakeContaRepository` (dados falsos) | Ruan | — |

## Documentos

- [CONTRATOS.md](CONTRATOS.md): esquema SQL, interface Kotlin, regras de validação e regra do rateio.
- [Modelo de dados (ER)](diagramas/er.html)
- [Classes](diagramas/classes.html)
- [Sequência do rateio](diagramas/sequencia-rateio.html)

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

### Ruan: menu e esqueleto das telas

Branch: `feat/telas`

- [ ] `FakeContaRepository`: implementa a interface guardando tudo em listas na memória.
- [ ] Menu principal com 3 botões: Cadastrar Pessoas, Lançar Despesas, Ratear Conta (**Q1**).
- [ ] Navegação entre as telas.
- [ ] Esqueleto das 3 telas recebendo um `ContaRepository`.

**Pronto quando:**

- o teste do rateio passa (Guilherme);
- dá para navegar pelas telas usando o repositório falso (Ruan).

---

## Etapa 2: Telas de verdade

### Guilherme: tela Ratear (Q4)

É a tela mais simples em Compose, boa para aprender.

- [ ] `RateioScreen`: uma `LazyColumn` com nome e valor de cada pessoa, em reais com 2 casas.
- [ ] Quando a lista vier vazia, mostrar um aviso pedindo para cadastrar pessoas (é o `ALT` do [diagrama de sequência](diagramas/sequencia-rateio.html)).
- [ ] Abrir um PR e pedir revisão do Ruan.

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

**Pronto quando:** as 4 telas funcionam com o repositório falso.

---

## Etapa 3: Integração (Guilherme e Ruan)

- [ ] Fazer o merge de `feat/banco` e `feat/telas` em `main`.
- [ ] Trocar `FakeContaRepository` por `SqliteContaRepository`.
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

- `main` só recebe código que compila.
- Cada um trabalha na própria branch (`feat/banco`, `feat/telas`) e entra em `main` por Pull Request.
- O outro revisa o PR antes do merge. Para o Guilherme, revisar os PRs do Ruan também é uma forma de aprender Compose.
- Mensagens de commit curtas e no imperativo: `adiciona tabela despesas`, `cria tela de rateio`.
