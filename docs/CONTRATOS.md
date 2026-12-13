# Contratos de dados

Este documento define o que é combinado entre as duas partes do app:

- **Banco e regras**, com Guilherme.
- **Telas**, com Ruan.

As telas só conhecem a interface `ContaRepository` e a `data class Despesa`. Elas não fazem SQL e não sabem que existe SQLite.

> **Regra:** ninguém muda o que está aqui sozinho. Se uma tela precisar de algo novo, a mudança é combinada e entra primeiro neste documento, depois no código.

Diagramas relacionados: [ER](diagramas/er.html) · [Classes](diagramas/classes.html) · [Sequência do rateio](diagramas/sequencia-rateio.html)

---

## 1. Banco (SQLite)

- Arquivo: `rateio.db`
- Versão: `1`
- Os nomes das tabelas são os do enunciado.

```sql
CREATE TABLE todasAsPessoas (
    id   INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE COLLATE NOCASE
);

CREATE TABLE pessoaParaRatear (
    id   INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL UNIQUE COLLATE NOCASE
);

CREATE TABLE despesas (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    valor         REAL    NOT NULL CHECK (valor > 0),
    compartilhada INTEGER NOT NULL CHECK (compartilhada IN (0, 1)),
    quemPaga      TEXT,
    CHECK ((compartilhada = 1 AND quemPaga IS NULL)
        OR (compartilhada = 0 AND quemPaga IS NOT NULL))
);
```

| Tabela | Para que serve | Quem escreve | Quem lê |
|---|---|---|---|
| `todasAsPessoas` | Histórico de todos os nomes já digitados; alimenta o autocomplete | `cadastrarPessoa` | `buscarSugestoes` |
| `pessoaParaRatear` | Quem participa deste rateio; alimenta o Spinner e a lista final | `cadastrarPessoa` | `listarPessoasRateio`, `calcularRateio` |
| `despesas` | Cada valor lançado | `adicionarDespesa` | `calcularRateio` |

**Decisões:**

- **`COLLATE NOCASE`:** "José" e "josé" contam como a mesma pessoa, e cadastrar de novo não duplica.
- **`CHECK` em `despesas`:** o próprio banco recusa uma despesa compartilhada que tenha `quemPaga`, e uma específica que venha sem `quemPaga`.
- **`quemPaga` guarda o nome, e não o id.** É o valor que o Spinner já entrega, e `nome` é único em `pessoaParaRatear`.

---

## 2. Kotlin

Pacote base: `br.edu.rateioconta` (ajustar para o pacote real na criação do projeto).

### `data/Despesa.kt`

```kotlin
data class Despesa(
    val valor: Double,          // em reais, > 0
    val compartilhada: Boolean,
    val quemPaga: String?       // null se compartilhada; senão, um nome de listarPessoasRateio()
)
```

### `data/ContaRepository.kt`

```kotlin
interface ContaRepository {

    /** Grava o nome em todasAsPessoas (se ainda não existir) e em pessoaParaRatear (se ainda não estiver). */
    fun cadastrarPessoa(nome: String)

    /** Até 10 nomes de todasAsPessoas que começam com [texto], em ordem alfabética. Texto vazio → lista vazia. */
    fun buscarSugestoes(texto: String): List<String>

    /** Nomes de pessoaParaRatear, na ordem de cadastro. Alimenta o Spinner "Quem Paga". */
    fun listarPessoasRateio(): List<String>

    /** Grava em despesas. */
    fun adicionarDespesa(despesa: Despesa)

    /** Nome → quanto paga, na ordem de listarPessoasRateio(). Sem pessoas → lista vazia. */
    fun calcularRateio(): List<Pair<String, Double>>
}
```

### Implementações

| Classe | Dono | Uso |
|---|---|---|
| `SqliteContaRepository(context)` | Guilherme | A real. Usa `BancoHelper` e `Rateio`. |
| `FakeContaRepository` | Ruan | Guarda tudo em listas na memória. Usado enquanto o banco não fica pronto e nos `@Preview`. |

Para trocar a falsa pela real, basta mudar uma linha onde o repositório é criado. As telas não mudam.

---

## 3. Regras de cada função

**Quem valida o quê:**

- **A tela** valida antes de chamar e mostra a mensagem ao usuário.
- **O repositório** valida de novo com `require(...)`, que lança `IllegalArgumentException`. É uma segunda barreira: se ela disparar, é bug na tela.

| Função | Entrada válida | Comportamento |
|---|---|---|
| `cadastrarPessoa(nome)` | `nome.trim()` não vazio | Grava o nome sem espaços nas pontas. Repetido não é erro, apenas não duplica. |
| `buscarSugestoes(texto)` | qualquer | Busca por prefixo (`LIKE 'texto%'`), no máximo 10 resultados. |
| `listarPessoasRateio()` | — | Pode ser vazia. |
| `adicionarDespesa(d)` | `d.valor > 0`; `compartilhada` ⇒ `quemPaga == null`; senão `quemPaga` ∈ `listarPessoasRateio()` | Grava uma linha. |
| `calcularRateio()` | — | Ver a seção 4. |

**SQL seguro:** valores sempre passam por `?` com `selectionArgs`, ou por `ContentValues`. Nunca concatenar texto do usuário no SQL.

---

## 4. Regra do rateio

```
parteComum   = soma(despesas compartilhadas) / quantidade de pessoas
valor(pessoa) = parteComum + soma(despesas específicas dessa pessoa)
```

Fica em `object Rateio { fun calcular(pessoas: List<String>, despesas: List<Despesa>): List<Pair<String, Double>> }`. É uma função pura, sem Android, testada com teste unitário comum.

**Caso de teste obrigatório (exemplo do enunciado):**

| Entrada | |
|---|---|
| Pessoas | Ana, Bruno, José Pereira |
| Despesas | 45,00 compartilhada · 15,00 compartilhada · 10,00 de José Pereira |

| Saída esperada | |
|---|---|
| Ana | 20,00 |
| Bruno | 20,00 |
| José Pereira | 30,00 |

**Casos de borda:**

- **Sem pessoas:** devolve lista vazia, e a tela mostra um aviso.
- **Pessoas sem despesas:** todos pagam 0,00.
- **Centavos:** o arredondamento para 2 casas acontece só na exibição (`"%.2f"`). Por exemplo, R$ 10 entre 3 pessoas mostra 3,33 para cada uma.

---

## 5. Fora do escopo (por enquanto)

- **Botão para "novo rateio"** (limpar `pessoaParaRatear` e `despesas`): o enunciado não pede.
- **Editar ou excluir despesa:** também não é pedido.
- **Acesso ao banco fora da thread principal:** com poucas linhas não trava a tela, então fica na thread principal.
