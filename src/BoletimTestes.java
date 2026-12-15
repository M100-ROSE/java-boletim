import java.util.List;

/**
 * Testes manuais (sem JUnit): cada verificacao lanca AssertionError se falhar,
 * fazendo o processo sair com codigo != 0. Rode com:
 *   javac -d out src/*.java && java -cp out BoletimTestes
 */
public class BoletimTestes {

    private static int verificacoes = 0;

    private static void verificar(boolean condicao, String mensagem) {
        verificacoes++;
        if (!condicao) {
            throw new AssertionError("FALHOU: " + mensagem);
        }
    }

    private static void verificarPerto(double esperado, double obtido, String mensagem) {
        verificar(Math.abs(esperado - obtido) < 1e-9,
                mensagem + " (esperado " + esperado + ", obtido " + obtido + ")");
    }

    private static void verificarLanca(Runnable acao, String mensagem) {
        verificacoes++;
        try {
            acao.run();
        } catch (IllegalArgumentException esperada) {
            return;
        }
        throw new AssertionError("FALHOU (nao lancou IllegalArgumentException): " + mensagem);
    }

    public static void main(String[] args) {
        // Media de disciplina
        Disciplina matematica = new Disciplina("Matematica", new double[]{8, 7, 9, 6});
        verificarPerto(7.5, matematica.media(), "media de Matematica");

        Disciplina fisica = new Disciplina("Fisica", new double[]{5, 6, 4, 7});
        verificarPerto(5.5, fisica.media(), "media de Fisica");

        Disciplina historia = new Disciplina("Historia", new double[]{3, 4, 2, 3});
        verificarPerto(3.0, historia.media(), "media de Historia");

        // Situacao nos limiares
        verificar("Aprovado".equals(Calculadora.situacao(6.0)), "6.0 aprova");
        verificar("Aprovado".equals(Calculadora.situacao(10.0)), "10 aprova");
        verificar("Recuperacao".equals(Calculadora.situacao(4.0)), "4.0 e recuperacao");
        verificar("Recuperacao".equals(Calculadora.situacao(5.99)), "5.99 e recuperacao");
        verificar("Reprovado".equals(Calculadora.situacao(3.99)), "3.99 reprova");
        verificar("Reprovado".equals(Calculadora.situacao(0.0)), "0 reprova");

        // Validacoes do record
        verificarLanca(() -> new Disciplina("X", new double[]{11, 5, 5, 5}), "nota maior que 10");
        verificarLanca(() -> new Disciplina("X", new double[]{-1, 5, 5, 5}), "nota negativa");
        verificarLanca(() -> new Disciplina("X", new double[]{5, 5, 5}), "apenas 3 notas");
        verificarLanca(() -> new Disciplina("  ", new double[]{5, 5, 5, 5}), "nome vazio");
        verificarLanca(() -> Calculadora.validarNota(Double.NaN), "nota NaN");

        // Agregados
        List<Disciplina> boletim = List.of(matematica, fisica, historia);
        verificarPerto((7.5 + 5.5 + 3.0) / 3, Calculadora.mediaGeral(boletim), "media geral");
        verificar(Calculadora.melhorDisciplina(boletim) == matematica, "melhor disciplina");
        verificar(Calculadora.piorDisciplina(boletim) == historia, "pior disciplina");
        verificar(Calculadora.aprovadas(boletim) == 1, "apenas Matematica aprovada");
        verificarLanca(() -> Calculadora.mediaGeral(List.of()), "media geral de lista vazia");

        System.out.println("TODOS OS TESTES PASSARAM (" + verificacoes + " verificacoes)");
    }
}
