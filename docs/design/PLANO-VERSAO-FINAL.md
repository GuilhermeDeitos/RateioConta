# ContaFácil: plano da versão final

Redesign completo do app (direção "B · Mesa"), novo nome, ícone, mascote e uma
funcionalidade nova (acerto da conta). Este documento é o que o implementador segue.

- Telas de referência: `docs/design/telas/telas-principais.html` (Início, Pessoas,
  Nova despesa, Rateio) e `docs/design/telas/telas-estados.html` (mesa vazia,
  despesa sem pessoas, todos pagaram). São maquetes em HTML/CSS: os tamanhos, cores
  e animações do CSS são a especificação visual. Onde este texto e as maquetes
  divergirem, vale este texto.
- Recursos prontos: `app/src/main/res/` (ícone, mascote Nota em 4 poses, fonte).
  Copiar para `app/src/main/res/` mantendo as pastas.

## 1. Regras que não mudam

1. **Nada de commit, push ou PR.** Os autores fazem os commits.
2. Views + XML + Kotlin, como hoje. Sem Compose e **sem dependência nova** no Gradle.
3. O enunciado exige estes componentes pelo nome; eles ficam, só mudam de aparência:
   - menu principal com as três opções (pessoas, despesas, ratear);
   - `AutoCompleteTextView` no nome, sugerindo a partir da tabela `pessoa`;
   - `CheckBox` "Despesa compartilhada" e `Spinner` "Quem paga" (desativado quando o CheckBox está marcado);
   - lista (`ListView` + adapter próprio) no rateio.
4. Tabelas `pessoa`, `rateio` e `despesas` continuam. `ContaRepository` continua sendo a única porta para o banco.
5. Pacote `com.example.rateioconta`, nomes de classes e `rootProject.name` não mudam. Só o nome exibido vira **ContaFácil** (`app_name`).
6. Todo texto novo vai em `values/strings.xml` **e** `values-en/strings.xml`. Nenhum texto fixo em layout ou código.
7. Continua valendo: tema claro e escuro, girar a tela sem perder estado, telas roláveis em paisagem, vírgula ou ponto no valor.
8. Comentários só onde o código não explica o porquê, no estilo dos que já existem.

## 2. Linguagem visual

| Token | Claro | Escuro |
|---|---|---|
| `fundo` | `#F4F0FF` | `#1B1333` |
| `superficie` (cartões, campos) | `#FFFFFF` | `#2A1F4D` |
| `tinta` (texto, contorno, sombra dura) | `#1B1333` | `#F4F0FF` |
| `texto_suave` | `#3F3466` | `#CFC6EE` |
| `lima` | `#C8F169` | igual |
| `rosa` | `#FF9CCB` | igual |
| `azul` | `#8FB4FF` | igual |
| `laranja` (a mesa) | `#FFB85C` | igual |
| `amarelo` (aviso) | `#FFD84D` | igual |
| `sobre_cor` (texto em cima das cores doces) | `#1B1333` | `#1B1333` |

- **Fonte:** Bricolage Grotesque (`res/font/bricolage_grotesque.ttf`, variável). Pesos por `fontVariationSettings`: 500 corpo, 700 rótulos, 800 títulos e valores. Títulos de tela 34–38sp, valores grandes 56–60sp, corpo 15–16sp.
- **Bloco:** contorno de 2,5dp na cor `tinta`, cantos de 16–18dp, e **sombra dura** de 4dp para baixo e para a direita, sem desfoque. Fazer com `layer-list` (um retângulo `tinta` deslocado + o retângulo colorido por cima), em drawables reutilizáveis (`bg_bloco_branco`, `bg_bloco_lima`, `bg_bloco_rosa`...). Não usar `elevation`.
- **Botão principal:** 58dp de altura, bloco colorido, texto 800 18sp. Ao pressionar, o botão desce 3dp para dentro da própria sombra (`StateListAnimator` com `translationX/Y`).
- **Avatar:** círculo com as iniciais (primeira letra do primeiro e do último nome, no máximo duas), contorno `tinta`. A cor vem da posição da pessoa na lista, em ciclo: rosa, azul, lima, laranja, amarelo. A mesma pessoa tem a mesma cor em todas as telas.
- Alvos de toque com pelo menos 48dp. `contentDescription` em todo botão só de ícone e nas imagens do mascote que informam algo; mascote decorativo com `importantForAccessibility="no"`.
- Sem `MaterialToolbar` azul: o botão voltar é um bloco branco de 44dp no topo do conteúdo. Continuar edge-to-edge, com ícones da barra de status escuros no tema claro e claros no escuro, e os insets aplicados como hoje.

## 3. Telas

### 3.1 Início (`MainActivity`)
- Topo: Nota (pose neutra, 56dp) + "ContaFácil". Título "Bora dividir?".
- Cena da mesa: círculo laranja com "total da mesa", o total em reais e a quantidade de despesas. As pessoas ficam em volta, como avatares com o primeiro nome, distribuídas por código em torno do círculo (ângulo = 360° / n). Até 6 avatares; acima disso, o sexto vira "+N". Um lugar tracejado com "+" leva ao cadastro.
- Ações: dois blocos lado a lado, "Pessoas" (rosa) e "Despesa" (azul), e o botão "Ratear conta" (lima).
- Os dados são recarregados em `onResume`, para refletir o que foi feito nas outras telas.
- **Mesa vazia** (ninguém cadastrado): Nota acenando grande, "A mesa está vazia", "Comece chamando quem vai dividir a conta.", botão "Adicionar pessoas"; "Despesa" e "Ratear conta" aparecem tracejados e desativados.

### 3.2 Pessoas (`CadastroActivity`)
- Título "Quem senta à mesa?". Campo de nome em bloco branco: continua `AutoCompleteTextView` com o filtro que já consulta o banco; só a lista suspensa ganha a aparência nova (fundo `superficie`, contorno `tinta`, itens de 48dp).
- "Na mesa · N": grade de duas colunas com um cartão colorido por pessoa (avatar + nome) e um último cartão tracejado "lugar vago". A lista é atualizada ao cadastrar, com o cartão novo entrando com um pulo.
- Botão "Adicionar à mesa". Mensagens de nome vazio, duplicado e sucesso continuam (Toast).

### 3.3 Nova despesa (`DespesasActivity`)
- Título "Quanto foi?". Cartão branco com "Valor", prefixo R$ e o número em 60sp (mesmo `TextInputEditText`/`EditText` de hoje, com os mesmos `digits`).
- `CheckBox` "Despesa compartilhada" dentro de um bloco branco de 60dp, com o quadradinho no estilo do app.
- `Spinner` "Quem paga" em bloco branco de 64dp: o item mostra o avatar da pessoa + nome (adapter próprio com layout de item). Desativado e esmaecido quando o CheckBox está marcado.
- Linha de apoio abaixo: "Só o José paga esta despesa." ou "Os 3 dividem. R$ 5,00 para cada.", atualizada ao digitar e ao mudar a escolha.
- Botão "Adicionar despesa". Depois de lançar: limpa o valor e mostra o Toast de sucesso, como hoje.
- **Sem ninguém cadastrado:** aviso amarelo com a Nota de atenção e o texto atual (`aviso_sem_pessoas`), campos desativados, e o botão vira "Cadastrar pessoas", que abre o cadastro.

### 3.4 Rateio (`RateioActivity`)
- Título "Cada um paga", Nota no canto, e a pílula "X de N já pagou".
- `ListView` com `RateioAdapter`: cada linha tem uma barra colorida (cor do avatar) com nome e valor, de largura proporcional ao maior valor, e à direita um botão redondo de visto. Tocar no visto marca ou desmarca "pago".
- Botão "Compartilhar rateio" (ver 4.3).
- **Todos pagaram:** título vira "Conta fechada!", Nota comemorando maior, confete, e aparece o botão "Começar outra conta" (ver 4.2).
- **Sem pessoas:** o aviso atual (`aviso_rateio_vazio`) com a Nota de atenção.

## 4. Funcionalidade nova: acerto da conta

### 4.1 Marcar quem já pagou
- Banco: coluna `pago INTEGER NOT NULL DEFAULT 0 CHECK (pago IN (0, 1))` na tabela `rateio`. `DATABASE_VERSION` passa a 2.
- `onUpgrade` deixa de apagar tudo: `if (oldVersion < 2) ALTER TABLE rateio ADD COLUMN pago ...`. Quem já tem dados não perde nada.
- `ContaRepository` ganha `pessoasQuePagaram(): Set<Long>` e `marcarPago(pessoaId: Long, pago: Boolean)`. `ratear()` não muda de assinatura.
- Lançar uma despesa ou cadastrar uma pessoa muda o valor de todos, então zera os "pago" (`UPDATE rateio SET pago = 0`).

### 4.2 Começar outra conta
- `ContaRepository.fecharConta()`: apaga `rateio` e `despesas` numa transação e **mantém `pessoa`**, que é a origem das sugestões do cadastro. Pede confirmação num diálogo antes.
- **Correção necessária junto:** `BancoHelper.listarPessoasRateio()` hoje lê a tabela `pessoa`. Tem de ler `rateio` (id e nome), senão depois de fechar a conta todo mundo continua aparecendo. `listarDespesas()` já faz o `JOIN` com `rateio`, então os ids passam a bater sempre.

### 4.3 Compartilhar o rateio
- `Intent.ACTION_SEND` com `text/plain`: total, uma linha por pessoa com o valor e "(pago)" quando for o caso. Sem permissão nova.

### 4.4 Dados para o Início
- `ContaRepository.listarDespesas(): List<Despesa>` (o `BancoHelper` já tem). O total é a soma.

## 5. Movimento

Tudo com a API de animação da plataforma (`ObjectAnimator`, `ValueAnimator`, `ViewPropertyAnimator`, `OvershootInterpolator`).

| Onde | O que acontece |
|---|---|
| Início | Avatares flutuam 8dp para cima e para baixo, em laço, cada um com um atraso. O total conta de 0 até o valor em ~600ms. A mesa dá um pulo curto quando o total muda. |
| Botões em bloco | Afundam na sombra ao toque (ver seção 2). |
| Troca de tela | A tela nova sobe e aparece (~250ms); ao voltar, desce e some. |
| Pessoas | Cartão da pessoa recém-cadastrada entra com escala 0,6 → 1 e overshoot. |
| Nova despesa | O avatar do Spinner pula ao trocar de pessoa. O bloco do Spinner esmaece em ~150ms ao marcar o CheckBox. |
| Rateio | As barras crescem da esquerda, uma depois da outra (~80ms de intervalo). O visto pula ao marcar e a pílula troca o texto com crossfade. |
| Todos pagaram | Nota troca de pose com um salto, e um confete simples cai por ~2s (uma `View` própria desenhando ~24 formas no `Canvas`). |

- As entradas tocam só na primeira criação da tela, não ao girar (`savedInstanceState == null`).
- Se o usuário desligou animações no sistema (`ValueAnimator.areAnimatorsEnabled()` falso), nada de laços nem confete: tudo aparece no estado final.
- Animações em laço param em `onPause` e voltam em `onResume`.

## 6. Arquivos

- Novos em `res/`: fonte, ícones e mascote; drawables de bloco; `values/dimens.xml` se ajudar; layouts de item (`item_pessoa`, `item_spinner_pessoa`); `colors.xml` e `values-night/colors.xml` com a tabela da seção 2; `themes.xml` sem a barra azul.
- Alterados: os quatro layouts de tela, `elemento_rateio.xml`, as quatro Activities, `RateioAdapter`, `BancoHelper`, `ContaRepository`, `SqliteContaRepository`, `strings.xml` (pt e en), `AndroidManifest.xml` só se o ícone exigir.
- Código repetido entre telas (insets, avatar, iniciais, cor da pessoa) vai para um único arquivo auxiliar, não copiado quatro vezes.
- Remover o que ficar sem uso (`bg_campo.xml`, ícones antigos, cores do tema azul).

## 7. Como conferir

1. `./gradlew assembleDebug testDebugUnitTest` sem erros. `RateioTest` continua passando sem alteração.
2. Teste novo, puro (sem Android), para iniciais e cor do avatar, e para a regra "todos pagaram".
3. No emulador, com o banco limpo:
   - mesa vazia mostra o estado vazio e leva ao cadastro;
   - exemplo do enunciado: José Pereira, Maria e João; 45 e 15 compartilhadas, 10 do José → 30, 20 e 20;
   - marcar José como pago → "1 de 3 já pagou"; fechar e abrir o app mantém; lançar outra despesa zera;
   - marcar os três → "Conta fechada!" e confete; "Começar outra conta" esvazia a mesa, e ao digitar "Ma" no cadastro "Maria" aparece como sugestão;
   - despesa sem ninguém cadastrado mostra o aviso e bloqueia;
   - girar cada tela com dados preenchidos não perde nada e não repete as entradas;
   - tema escuro e inglês em todas as telas;
   - paisagem: tudo alcançável por rolagem.
4. Atualização: instalar a versão anterior, cadastrar pessoas e despesas, instalar a nova por cima → os dados continuam lá.

## 8. Fora do escopo

Descrição ou categoria de despesa, editar ou excluir pessoas e despesas, várias contas ao mesmo tempo, Pix, câmera, login, sincronização e qualquer biblioteca nova.
