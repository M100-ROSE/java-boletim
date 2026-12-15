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

    private static void exigirNaoVazia(List<Disciplina> disciplinas) {
        if (disciplinas == null || disciplinas.isEmpty()) {
            throw new IllegalArgumentException("A lista de disciplinas nao pode ficar vazia.");
        }
    }
}
