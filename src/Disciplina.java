/**
 * Uma disciplina do boletim, com as 4 notas bimestrais (0 a 10).
 * Validacao no construtor compacto do record: nenhuma disciplina invalida existe.
 */
public record Disciplina(String nome, double[] notas) {

    public Disciplina {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da disciplina nao pode ficar vazio.");
        }
        nome = nome.trim();
        if (notas == null || notas.length != 4) {
            throw new IllegalArgumentException(
                    "A disciplina '" + nome + "' precisa de exatamente 4 notas bimestrais.");
        }
        for (double nota : notas) {
            Calculadora.validarNota(nota);
        }
        notas = notas.clone();
    }

    /** Media aritmetica das 4 notas bimestrais. */
    public double media() {
        double soma = 0;
        for (double nota : notas) {
            soma += nota;
        }
        return soma / notas.length;
    }
}
