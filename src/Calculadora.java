import java.util.List;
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

    /** aprovado >= 6, recuperacao >= 4, reprovado abaixo disso. */
    public static String situacao(double media) {
        if (media >= 6.0) {
            return "Aprovado";
        }
        if (media >= 4.0) {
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
     * Situacao final considerando a nota de recuperacao (null = nenhuma).
     * Quem estava em recuperacao precisa de media final (media + rec) / 2 >= 6.
     */
    public static String situacaoFinal(double media, Double notaRecuperacao) {
        String base = situacao(media);
        if ("Aprovado".equals(base) || "Reprovado".equals(base)) {
            return base;
        }
        if (notaRecuperacao == null) {
            return base;
        }
        validarNota(notaRecuperacao);
        double depois = (media + notaRecuperacao) / 2.0;
        return depois >= 6.0 ? "Aprovado apos recuperacao" : "Reprovado";
    }

    /** Disciplinas ordenadas da maior para a menor media (copia, nao muta a lista). */
    public static List<Disciplina> ranking(List<Disciplina> disciplinas) {
        return ranking(disciplinas, Disciplina::media);
    }

    /** Ranking pela media ponderada (pesos 1-2-3-4). */
    public static List<Disciplina> rankingPonderado(List<Disciplina> disciplinas) {
        return ranking(disciplinas, Calculadora::mediaPonderada);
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
     * disciplina;media;situacao;conceito
     */
    public static String paraCsv(List<Disciplina> disciplinas) {
        return paraCsv(disciplinas, false);
    }

    /** CSV usando a media ponderada (pesos 1-2-3-4) quando `ponderada` e true. */
    public static String paraCsv(List<Disciplina> disciplinas, boolean ponderada) {
        exigirNaoVazia(disciplinas);
        StringBuilder sb = new StringBuilder("disciplina;media;situacao;conceito");
        for (Disciplina d : disciplinas) {
            double media = ponderada ? mediaPonderada(d) : d.media();
            sb.append('\n')
              .append(d.nome()).append(';')
              .append(String.format(java.util.Locale.forLanguageTag("pt-BR"), "%.1f", media)).append(';')
              .append(situacao(media)).append(';')
              .append(conceito(media));
        }
        return sb.toString();
    }

    private static void exigirNaoVazia(List<Disciplina> disciplinas) {
        if (disciplinas == null || disciplinas.isEmpty()) {
            throw new IllegalArgumentException("A lista de disciplinas nao pode ficar vazia.");
        }
    }
}
