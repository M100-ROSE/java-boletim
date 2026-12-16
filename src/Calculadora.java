import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/**
 * Regras do boletim: media, situacao (aprovado/recuperacao/reprovado),
 * media geral, melhor e pior disciplina. Pura e testavel, sem I/O.
 */
public final class Calculadora {

    private Calculadora() {
    }

    public static void validarNota(double nota) {
        if (Double.isNaN(nota) || nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota invalida: " + nota + " (esperado entre 0 e 10).");
        }
    }

    /** Limiar de aprovacao direta: media >= 7. */
    public static final double LIMITE_APROVACAO = 7.0;

    /** Limiar de recuperacao: media >= 5 (e < LIMITE_APROVACAO) pode fazer a prova final. */
    public static final double LIMITE_RECUPERACAO = 5.0;

    /** Apos a recuperacao, a media final precisa ser >= 5 para aprovar. */
    public static final double LIMITE_APROVACAO_RECUPERACAO = 5.0;

    /** aprovado >= 7, recuperacao >= 5 (e < 7), reprovado abaixo disso. */
    public static String situacao(double media) {
        if (media >= LIMITE_APROVACAO) {
            return "Aprovado";
        }
        if (media >= LIMITE_RECUPERACAO) {
            return "Recuperacao";
        }
        return "Reprovado";
    }

    /** Pesos padrao dos bimestres na media ponderada: o ultimo bimestre vale mais. */
    public static final double[] PESOS_BIMESTRE = {1, 2, 3, 4};

    /**
     * Media ponderada generica: soma(nota * peso) / soma(pesos).
     * Valida tamanhos iguais e nao vazios, pesos positivos e notas entre 0 e 10.
     */
    public static double mediaPonderada(double[] notas, double[] pesos) {
        if (notas == null || pesos == null || notas.length == 0 || notas.length != pesos.length) {
            throw new IllegalArgumentException(
                    "Notas e pesos precisam ter o mesmo tamanho (maior que zero).");
        }
        double somaPonderada = 0;
        double somaPesos = 0;
        for (int i = 0; i < notas.length; i++) {
            validarNota(notas[i]);
            if (Double.isNaN(pesos[i]) || pesos[i] <= 0) {
                throw new IllegalArgumentException("Peso invalido: " + pesos[i] + " (esperado positivo).");
            }
            somaPonderada += notas[i] * pesos[i];
            somaPesos += pesos[i];
        }
        return somaPonderada / somaPesos;
    }

    /** Media ponderada da disciplina com os pesos 1-2-3-4 dos bimestres. */
    public static double mediaPonderada(Disciplina disciplina) {
        if (disciplina == null) {
            throw new IllegalArgumentException("A disciplina nao pode ser nula.");
        }
        return mediaPonderada(disciplina.notas(), PESOS_BIMESTRE);
    }

    /** Media geral simples entre as disciplinas. */
    public static double mediaGeral(List<Disciplina> disciplinas) {
        return mediaGeral(disciplinas, Disciplina::media);
    }

    /** Media geral das medias ponderadas (pesos 1-2-3-4). */
    public static double mediaGeralPonderada(List<Disciplina> disciplinas) {
        return mediaGeral(disciplinas, Calculadora::mediaPonderada);
    }

    /** Media geral das medias finais (com recuperacao aplicada por nome de disciplina; null/vazio = nenhuma). */
    public static double mediaGeralFinal(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
        return mediaGeral(disciplinas, mediaFinalDe(recuperacoes, false));
    }

    /** Media geral das medias finais ponderadas (pesos 1-2-3-4, com recuperacao). */
    public static double mediaGeralFinalPonderada(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
        return mediaGeral(disciplinas, mediaFinalDe(recuperacoes, true));
    }

    private static ToDoubleFunction<Disciplina> mediaFinalDe(Map<String, Double> recuperacoes, boolean ponderada) {
        return disciplina -> mediaFinal(
                ponderada ? mediaPonderada(disciplina) : disciplina.media(),
                recuperacaoDe(recuperacoes, disciplina.nome()));
    }

    private static Double recuperacaoDe(Map<String, Double> recuperacoes, String nomeDisciplina) {
        return recuperacoes == null ? null : recuperacoes.get(nomeDisciplina);
    }

    private static double mediaGeral(List<Disciplina> disciplinas, ToDoubleFunction<Disciplina> funcaoMedia) {
        exigirNaoVazia(disciplinas);
        double soma = 0;
        for (Disciplina d : disciplinas) {
            soma += funcaoMedia.applyAsDouble(d);
        }
        return soma / disciplinas.size();
    }

    public static Disciplina melhorDisciplina(List<Disciplina> disciplinas) {
        return extrema(disciplinas, Disciplina::media, true);
    }

    public static Disciplina melhorDisciplinaPonderada(List<Disciplina> disciplinas) {
        return extrema(disciplinas, Calculadora::mediaPonderada, true);
    }

    public static Disciplina piorDisciplina(List<Disciplina> disciplinas) {
        return extrema(disciplinas, Disciplina::media, false);
    }

    public static Disciplina piorDisciplinaPonderada(List<Disciplina> disciplinas) {
        return extrema(disciplinas, Calculadora::mediaPonderada, false);
    }

    /** Melhor disciplina pela media final (com recuperacao). */
    public static Disciplina melhorDisciplinaFinal(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
        return extrema(disciplinas, mediaFinalDe(recuperacoes, false), true);
    }

    /** Melhor disciplina pela media final ponderada (pesos 1-2-3-4, com recuperacao). */
    public static Disciplina melhorDisciplinaFinalPonderada(List<Disciplina> disciplinas,
                                                           Map<String, Double> recuperacoes) {
        return extrema(disciplinas, mediaFinalDe(recuperacoes, true), true);
    }

    /** Pior disciplina pela media final (com recuperacao). */
    public static Disciplina piorDisciplinaFinal(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
        return extrema(disciplinas, mediaFinalDe(recuperacoes, false), false);
    }

    /** Pior disciplina pela media final ponderada (pesos 1-2-3-4, com recuperacao). */
    public static Disciplina piorDisciplinaFinalPonderada(List<Disciplina> disciplinas,
                                                         Map<String, Double> recuperacoes) {
        return extrema(disciplinas, mediaFinalDe(recuperacoes, true), false);
    }

    private static Disciplina extrema(List<Disciplina> disciplinas, ToDoubleFunction<Disciplina> funcaoMedia,
                                      boolean maior) {
        exigirNaoVazia(disciplinas);
        Disciplina escolhida = disciplinas.get(0);
        for (Disciplina d : disciplinas) {
            double valor = funcaoMedia.applyAsDouble(d);
            double atual = funcaoMedia.applyAsDouble(escolhida);
            if (maior ? valor > atual : valor < atual) {
                escolhida = d;
            }
        }
        return escolhida;
    }

    public static long aprovadas(List<Disciplina> disciplinas) {
        return aprovadas(disciplinas, Disciplina::media);
    }

    public static long aprovadasPonderadas(List<Disciplina> disciplinas) {
        return aprovadas(disciplinas, Calculadora::mediaPonderada);
    }

    private static long aprovadas(List<Disciplina> disciplinas, ToDoubleFunction<Disciplina> funcaoMedia) {
        exigirNaoVazia(disciplinas);
        return disciplinas.stream()
                .filter(d -> situacao(funcaoMedia.applyAsDouble(d)).equals("Aprovado")).count();
    }

    /** Aprovadas considerando a recuperacao (direto ou "apos recuperacao"). */
    public static long aprovadasFinais(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
        return aprovadasFinais(disciplinas, recuperacoes, Disciplina::media);
    }

    /** Aprovadas pela media ponderada considerando a recuperacao. */
    public static long aprovadasFinaisPonderadas(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
        return aprovadasFinais(disciplinas, recuperacoes, Calculadora::mediaPonderada);
    }

    private static long aprovadasFinais(List<Disciplina> disciplinas, Map<String, Double> recuperacoes,
                                        ToDoubleFunction<Disciplina> funcaoMediaBase) {
        exigirNaoVazia(disciplinas);
        return disciplinas.stream()
                .filter(d -> situacaoFinal(funcaoMediaBase.applyAsDouble(d),
                        recuperacaoDe(recuperacoes, d.nome())).startsWith("Aprovado"))
                .count();
    }

    /** Conceito por letra: A >= 9, B >= 7, C >= 6, D >= 4, E abaixo disso. */
    public static String conceito(double media) {
        if (media >= 9.0) {
            return "A";
        }
        if (media >= 7.0) {
            return "B";
        }
        if (media >= 6.0) {
            return "C";
        }
        if (media >= 4.0) {
            return "D";
        }
        return "E";
    }

    /**
     * Media final apos a recuperacao, para quem ficou em recuperacao (5 <= media < 7):
     * max(media, (media + recuperacao) / 2) — a prova so pode subir a media, nunca derruba.
     * Fora dessa faixa (ou sem nota de recuperacao) a media final e a propria media.
     * A nota de recuperacao, quando presente, e sempre validada (0 a 10).
     */
    public static double mediaFinal(double media, Double notaRecuperacao) {
        if (notaRecuperacao == null) {
            return media;
        }
        validarNota(notaRecuperacao);
        if (!"Recuperacao".equals(situacao(media))) {
            return media;
        }
        return Math.max(media, (media + notaRecuperacao) / 2.0);
    }

    /**
     * Situacao final considerando a nota de recuperacao (null = nenhuma).
     * So quem estava em recuperacao faz a prova; apos ela, aprova se a
     * media final (ver mediaFinal) for >= 5.
     */
    public static String situacaoFinal(double media, Double notaRecuperacao) {
        double depois = mediaFinal(media, notaRecuperacao);
        if (notaRecuperacao == null || !"Recuperacao".equals(situacao(media))) {
            return situacao(media);
        }
        return depois >= LIMITE_APROVACAO_RECUPERACAO ? "Aprovado apos recuperacao" : "Reprovado";
    }

    /** Disciplinas ordenadas da maior para a menor media (copia, nao muta a lista). */
    public static List<Disciplina> ranking(List<Disciplina> disciplinas) {
        return ranking(disciplinas, Disciplina::media);
    }

    /** Ranking pela media ponderada (pesos 1-2-3-4). */
    public static List<Disciplina> rankingPonderado(List<Disciplina> disciplinas) {
        return ranking(disciplinas, Calculadora::mediaPonderada);
    }

    /** Ranking pela media final (com recuperacao aplicada por nome de disciplina). */
    public static List<Disciplina> rankingFinal(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
        return ranking(disciplinas, mediaFinalDe(recuperacoes, false));
    }

    /** Ranking pela media final ponderada (pesos 1-2-3-4, com recuperacao). */
    public static List<Disciplina> rankingFinalPonderado(List<Disciplina> disciplinas,
                                                         Map<String, Double> recuperacoes) {
        return ranking(disciplinas, mediaFinalDe(recuperacoes, true));
    }

    private static List<Disciplina> ranking(List<Disciplina> disciplinas,
                                            ToDoubleFunction<Disciplina> funcaoMedia) {
        exigirNaoVazia(disciplinas);
        return disciplinas.stream()
                .sorted((a, b) -> Double.compare(funcaoMedia.applyAsDouble(b), funcaoMedia.applyAsDouble(a)))
                .toList();
    }

    /**
     * Exportacao CSV (separador ';', padrao pt-BR/Excel):
     * disciplina;media;mediaFinal;situacao;conceito
     * `media` e a media do periodo (ponderada se pedido), `mediaFinal` ja com a
     * recuperacao aplicada; situacao e conceito sao da media final.
     */
    public static String paraCsv(List<Disciplina> disciplinas) {
        return paraCsv(disciplinas, false);
    }

    /** CSV usando a media ponderada (pesos 1-2-3-4) quando `ponderada` e true. */
    public static String paraCsv(List<Disciplina> disciplinas, boolean ponderada) {
        return paraCsv(disciplinas, ponderada, Map.of());
    }

    /** CSV com recuperacoes por nome de disciplina (null/vazio = nenhuma). */
    public static String paraCsv(List<Disciplina> disciplinas, boolean ponderada,
                                 Map<String, Double> recuperacoes) {
        exigirNaoVazia(disciplinas);
        java.util.Locale ptBr = java.util.Locale.forLanguageTag("pt-BR");
        StringBuilder sb = new StringBuilder("disciplina;media;mediaFinal;situacao;conceito");
        for (Disciplina d : disciplinas) {
            double media = ponderada ? mediaPonderada(d) : d.media();
            Double recuperacao = recuperacaoDe(recuperacoes, d.nome());
            double mediaFinal = mediaFinal(media, recuperacao);
            sb.append('\n')
              .append(d.nome()).append(';')
              .append(String.format(ptBr, "%.1f", media)).append(';')
              .append(String.format(ptBr, "%.1f", mediaFinal)).append(';')
              .append(situacaoFinal(media, recuperacao)).append(';')
              .append(conceito(mediaFinal));
        }
        return sb.toString();
    }

    private static void exigirNaoVazia(List<Disciplina> disciplinas) {
        if (disciplinas == null || disciplinas.isEmpty()) {
            throw new IllegalArgumentException("A lista de disciplinas nao pode ficar vazia.");
        }
    }
}
