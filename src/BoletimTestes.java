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

        // Conceito por letra
        verificar("A".equals(Calculadora.conceito(9.0)), "9.0 e conceito A");
        verificar("B".equals(Calculadora.conceito(8.9)), "8.9 e conceito B");
        verificar("B".equals(Calculadora.conceito(7.0)), "7.0 e conceito B");
        verificar("C".equals(Calculadora.conceito(6.0)), "6.0 e conceito C");
        verificar("D".equals(Calculadora.conceito(4.0)), "4.0 e conceito D");
        verificar("E".equals(Calculadora.conceito(3.9)), "3.9 e conceito E");

        // Situacao final com recuperacao
        verificar("Aprovado".equals(Calculadora.situacaoFinal(7.5, null)), "aprovado direto ignora rec");
        verificar("Reprovado".equals(Calculadora.situacaoFinal(3.0, 10.0)), "reprovado nao faz recuperacao");
        verificar("Recuperacao".equals(Calculadora.situacaoFinal(5.5, null)), "recuperacao sem nota continua");
        verificar("Aprovado apos recuperacao".equals(Calculadora.situacaoFinal(5.5, 7.0)),
                "(5.5+7)/2 = 6.25 aprova apos recuperacao");
        verificar("Reprovado".equals(Calculadora.situacaoFinal(5.5, 5.0)),
                "(5.5+5)/2 = 5.25 reprova apos recuperacao");
        verificarLanca(() -> Calculadora.situacaoFinal(5.0, 11.0), "nota de recuperacao invalida");

        // Ranking (copia ordenada, original intocada)
        List<Disciplina> ranking = Calculadora.ranking(boletim);
        verificar(ranking.get(0) == matematica && ranking.get(1) == fisica && ranking.get(2) == historia,
                "ranking da maior para a menor media");
        verificar(boletim.get(0) == matematica && boletim.get(2) == historia,
                "ranking nao muta a lista original");

        // Exportacao CSV
        String csv = Calculadora.paraCsv(boletim);
        String[] linhas = csv.split("\n");
        verificar(linhas.length == 4, "csv tem cabecalho + 3 disciplinas");
        verificar("disciplina;media;situacao;conceito".equals(linhas[0]), "cabecalho do csv");
        verificar(linhas[1].startsWith("Matematica;"), "primeira linha do csv e Matematica");
        verificar(linhas[1].endsWith(";Aprovado;B"), "Matematica 7.5 = Aprovado conceito B");

        // Media ponderada generica e da disciplina (pesos 1-2-3-4)
        verificarPerto(7.0, Calculadora.mediaPonderada(new double[]{5, 6, 7, 8}, new double[]{1, 2, 3, 4}),
                "ponderada generica de 5,6,7,8 com pesos 1-2-3-4");
        verificarPerto(6.0, Calculadora.mediaPonderada(new double[]{6, 6, 6}, new double[]{1, 1, 1}),
                "notas iguais: ponderada == simples");
        verificarPerto(7.3, Calculadora.mediaPonderada(matematica), "Matematica ponderada 8,7,9,6 = 7.3");
        verificarPerto(5.7, Calculadora.mediaPonderada(fisica), "Fisica ponderada 5,6,4,7 = 5.7");
        verificarPerto(2.9, Calculadora.mediaPonderada(historia), "Historia ponderada 3,4,2,3 = 2.9");
        verificarPerto(5.3, Calculadora.mediaGeralPonderada(boletim), "media geral ponderada do boletim");
        verificar(Calculadora.melhorDisciplinaPonderada(boletim) == matematica, "melhor ponderada");
        verificar(Calculadora.piorDisciplinaPonderada(boletim) == historia, "pior ponderada");
        verificar(Calculadora.aprovadasPonderadas(boletim) == 1, "aprovadas ponderadas");
        verificar(Calculadora.rankingPonderado(boletim).get(0) == matematica, "ranking ponderado");

        // Validacoes da media ponderada
        verificarLanca(() -> Calculadora.mediaPonderada(new double[]{5, 6}, new double[]{1}),
                "pesos com tamanho diferente");
        verificarLanca(() -> Calculadora.mediaPonderada(new double[]{}, new double[]{}), "listas vazias");
        verificarLanca(() -> Calculadora.mediaPonderada(new double[]{5, 6}, new double[]{1, 0}), "peso zero");
        verificarLanca(() -> Calculadora.mediaPonderada(new double[]{5, 6}, new double[]{1, -2}), "peso negativo");
        verificarLanca(() -> Calculadora.mediaPonderada(new double[]{11, 6}, new double[]{1, 1}), "nota invalida");

        // CSV ponderado: situacao/conceito pela media ponderada
        String[] linhasPond = Calculadora.paraCsv(boletim, true).split("\n");
        verificar(linhasPond[1].startsWith("Matematica;7,3;"), "csv ponderado: Matematica 7,3");
        verificar(linhasPond[1].endsWith(";Aprovado;B"), "csv ponderado: Matematica continua B");

        System.out.println("TODOS OS TESTES PASSARAM (" + verificacoes + " verificacoes)");
    }
}
