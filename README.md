# Boletim — Java puro (javac) · M-1000

Uma calculadora de boletim escolar em **Java puro**, sem Maven nem Gradle: só `javac` + `java`, parte do portfólio de [Kaike Guerlinguer (@M100-ROSE)](https://github.com/M100-ROSE). Depois dos back-ends em Node, Python e C#, este projeto explora a **JVM na mão**: records com validação no construtor compacto, classes utilitárias finais, streams e um harness de testes próprio — compilado e testado com **OpenJDK 26** (compatível com Java 21+).

## O que dá para fazer

- **Cadastrar disciplinas** com as 4 notas bimestrais (0–10 validados no construtor).
- **Situação por disciplina**: aprovado (média ≥ 7), recuperação (≥ 5 e < 7) ou reprovado (< 5) — constantes `LIMITE_APROVACAO`/`LIMITE_RECUPERACAO` em `Calculadora`.
- **Resumo do boletim**: média geral (das médias finais), melhor e pior disciplina e quantas foram aprovadas já contando a recuperação.
- **Conceito por letra** (A–E) junto de cada média (da média final, quando há recuperação).
- **Recuperação final**: quem ficou entre 5 e 7 pode fazer a prova de recuperação — a média final `max(média, (média + recuperação) / 2) ≥ 5` decide aprovado/reprovado, e a prova nunca derruba a média (sufixo `@nota` nos argumentos, pergunta automática no modo interativo).
- **Ranking** das disciplinas da maior para a menor **média final** (com a recuperação aplicada).
- **Exportação CSV** com `--csv` (separador `;`, pronto para abrir no Excel/Sheets), com colunas `disciplina;media;mediaFinal;situacao;conceito`.
- **Média ponderada** ⚖️: flag `--ponderada` usa pesos **1-2-3-4** por bimestre (o último vale mais) em tudo — situação, conceito, recuperação, ranking, melhor/pior disciplina e CSV. A função genérica `Calculadora.mediaPonderada(notas, pesos)` valida tamanhos, pesos positivos e notas.
- **Dois modos de uso**: interativo pelo console ou direto por argumentos (`"Matemática:8,7,9,6"`).
- Erros de entrada com mensagem clara e saída com código `1`.

## Tecnologias

- **Java 26** (records, `List.of`, streams, switch por faixa) — compila com `javac`
- **Sem dependências**: zero bibliotecas externas, zero Maven/Gradle
- **Testes próprios** (`BoletimTestes`) com verificações que lançam `AssertionError`
- **GitHub Actions** (setup-java Temurin 21 — o código é compatível —, `javac` + testes + demo)

## Como rodar

```bash
javac -d out src/*.java      # compila tudo
java -cp out BoletimTestes   # 81 verificações automáticas

# modo interativo
java -cp out Boletim

# modo argumentos (@8 lança a nota de recuperação de Física)
java -cp out Boletim "Matematica:8,7,9,6" "Fisica:5,6,4,7@8" "Historia:3,4,2,3"
```

Saída do exemplo:

```
===== BOLETIM =====
Matematica             media 7,5  conceito B  (Aprovado)
Fisica                 media 5,5 -> final 6,8  conceito C  (Aprovado apos recuperacao)
Historia               media 3,0  conceito E  (Reprovado)
---------------------
Media geral:        5,8  conceito D  (Recuperacao)
Melhor disciplina:  Matematica (7,5)
Pior disciplina:    Historia (3,0)
Disciplinas aprovadas: 2 de 3

Ranking (maior para menor media final):
  1o. Matematica           7,5
  2o. Fisica               6,8
  3o. Historia             3,0
```

## Novidades

- **Limiares novos (constantes em `Calculadora`)**: aprovado com média ≥ 7 (`LIMITE_APROVACAO`), recuperação com média ≥ 5 e < 7 (`LIMITE_RECUPERACAO`), reprovado abaixo de 5. A situação aparece no boletim, no ranking e no CSV.
- **Recuperação só para quem ficou em recuperação (5 ≤ média < 7)**, lançada por disciplina no padrão CLI que o projeto já usava: sufixo `@nota` nos argumentos (`"Fisica:5,6,4,7@8"`) ou pergunta automática no modo interativo. Regra: `mediaFinal = max(media, (media + recuperacao) / 2)`; aprova após a recuperação se `mediaFinal ≥ 5` (`LIMITE_APROVACAO_RECUPERACAO`). Como o `max` preserva a média, uma nota de recuperação baixa nunca derruba a média (ex.: média 5,5 com recuperação 4 continua 5,5). Nota de recuperação fora de 0–10 (ou `NaN`) é erro de entrada, com saída código `1`. Tudo fica **em memória nesta execução** — o projeto não persiste notas em arquivo, então o `@nota` precisa ser repetido a cada execução.
- **Recuperação vale para o boletim inteiro**: média geral, disciplinas aprovadas, melhor/pior disciplina, ranking e CSV passaram a usar a **média final** (antes só o rótulo da disciplina mudava). Por isso o ranking pode inverter: `"Quimica:6,6,6,6@10"` vira 8,0 e ultrapassa quem tinha 7,5.
- 🏆 **Ranking**: lista as disciplinas da maior para a menor média final, com posição (`1o.`, `2o.`...), no mesmo formato de saída de sempre. Neste projeto o boletim é de **disciplinas** (o aluno é implícito; não há cadastro de alunos nem de turma), então o ranking é entre as disciplinas do boletim — não há ranking entre alunos.
- **CSV com contrato novo**: `disciplina;media;mediaFinal;situacao;conceito` (antes era `disciplina;media;situacao;conceito`). `media` é a média do período (ponderada com `--ponderada`), `mediaFinal` já traz a recuperação, e situação/conceito são da média final.
- **Frequência: não incluída de propósito.** O projeto não tem modelo de faltas/presenças (nem de aluno/turma/aulas), então **não** há percentual de frequência no boletim nem no CSV — em vez de inventar esse modelo, a ausência fica documentada aqui. Quem quiser frequência precisa antes modelar as aulas/faltas de cada disciplina.

## Estrutura

```
src/
  Disciplina.java     # record (nome, 4 notas) com validação no construtor
  Calculadora.java    # regras puras: média, situação, agregados
  Boletim.java        # CLI interativa e por argumentos
  BoletimTestes.java  # verificações automáticas (main)
```
