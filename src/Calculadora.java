import java.util.List;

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

    /** Media geral simples entre as disciplinas. */
    public static double mediaGeral(List<Disciplina> disciplinas) {
        if (disciplinas == null || disciplinas.isEmpty()) {
            throw new IllegalArgumentException("A lista de disciplinas nao pode ficar vazia.");
        }
        double soma = 0;
        for (Disciplina d : disciplinas) {
            soma += d.media();
        }
        return soma / disciplinas.size();
    }

    public static Disciplina melhorDisciplina(List<Disciplina> disciplinas) {
        exigirNaoVazia(disciplinas);
        Disciplina melhor = disciplinas.get(0);
        for (Disciplina d : disciplinas) {
            if (d.media() > melhor.media()) {
                melhor = d;
            }
        }
        return melhor;
    }

    public static Disciplina piorDisciplina(List<Disciplina> disciplinas) {
        exigirNaoVazia(disciplinas);
        Disciplina pior = disciplinas.get(0);
        for (Disciplina d : disciplinas) {
            if (d.media() < pior.media()) {
                pior = d;
            }
        }
        return pior;
    }

    public static long aprovadas(List<Disciplina> disciplinas) {
        exigirNaoVazia(disciplinas);
        return disciplinas.stream().filter(d -> situacao(d.media()).equals("Aprovado")).count();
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
        exigirNaoVazia(disciplinas);
        return disciplinas.stream()
                .sorted((a, b) -> Double.compare(b.media(), a.media()))
                .toList();
    }

    /**
     * Exportacao CSV (separador ';', padrao pt-BR/Excel):
     * disciplina;media;situacao;conceito
     */
    public static String paraCsv(List<Disciplina> disciplinas) {
        exigirNaoVazia(disciplinas);
        StringBuilder sb = new StringBuilder("disciplina;media;situacao;conceito");
        for (Disciplina d : disciplinas) {
            double media = d.media();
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
