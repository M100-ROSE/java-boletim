# Boletim — Java puro (javac) · M-1000

Uma calculadora de boletim escolar em **Java puro**, sem Maven nem Gradle: só `javac` + `java`, parte do portfólio de [Kaike Guerlinguer (@M100-ROSE)](https://github.com/M100-ROSE). Depois dos back-ends em Node, Python e C#, este projeto explora a **JVM na mão**: records com validação no construtor compacto, classes utilitárias finais, streams e um harness de testes próprio — compilado e testado com **OpenJDK 26** (compatível com Java 21+).

## O que dá para fazer

- **Cadastrar disciplinas** com as 4 notas bimestrais (0–10 validados no construtor).
- **Situação por disciplina**: aprovado (média ≥ 6), recuperação (≥ 4) ou reprovado.
- **Resumo do boletim**: média geral, melhor e pior disciplina e quantas foram aprovadas.
- **Conceito por letra** (A–E) junto de cada média.
- **Recuperação final**: quem ficou entre 4 e 6 pode fazer a prova de recuperação — a média final `(média + recuperação) / 2 ≥ 6` decide aprovado/reprovado (sufixo `@nota` nos argumentos, pergunta automática no modo interativo).
- **Ranking** das disciplinas da maior para a menor média.
- **Exportação CSV** com `--csv` (separador `;`, pronto para abrir no Excel/Sheets).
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
java -cp out BoletimTestes   # 54 verificações automáticas

# modo interativo
java -cp out Boletim

# modo argumentos
java -cp out Boletim "Matemática:8,7,9,6" "Física:5,6,4,7" "História:3,4,2,3"
```

Saída do exemplo:

```
===== BOLETIM =====
Matematica             media 7,5  (Aprovado)
Fisica                 media 5,5  (Recuperacao)
Historia               media 3,0  (Reprovado)
---------------------
Media geral:        5,3  (Recuperacao)
Melhor disciplina:  Matematica (7,5)
Pior disciplina:    Historia (3,0)
Disciplinas aprovadas: 1 de 3
```

## Estrutura

```
src/
  Disciplina.java     # record (nome, 4 notas) com validação no construtor
  Calculadora.java    # regras puras: média, situação, agregados
  Boletim.java        # CLI interativa e por argumentos
  BoletimTestes.java  # verificações automáticas (main)
```
