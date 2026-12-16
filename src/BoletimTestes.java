import java.util.List;
import java.util.Map;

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

        // Situacao nos limiares: aprovado >= 7, recuperacao >= 5, reprovado abaixo
        verificar("Aprovado".equals(Calculadora.situacao(7.0)), "7.0 aprova");
        verificar("Aprovado".equals(Calculadora.situacao(10.0)), "10 aprova");
        verificar("Recuperacao".equals(Calculadora.situacao(6.99)), "6.99 e recuperacao");
        verificar("Recuperacao".equals(Calculadora.situacao(6.0)), "6.0 e recuperacao");
        verificar("Recuperacao".equals(Calculadora.situacao(5.0)), "5.0 e recuperacao");
        verificar("Reprovado".equals(Calculadora.situacao(4.99)), "4.99 reprova");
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

        // Situacao final com recuperacao: so quem esta em recuperacao (5 <= media < 7) faz a prova
        verificar("Aprovado".equals(Calculadora.situacaoFinal(7.5, null)), "aprovado direto ignora rec");
        verificar("Aprovado".equals(Calculadora.situacaoFinal(7.0, 0.0)), "aprovado direto nao depende da rec");
        verificar("Reprovado".equals(Calculadora.situacaoFinal(3.0, 10.0)), "reprovado nao faz recuperacao");
        verificar("Reprovado".equals(Calculadora.situacaoFinal(4.99, 10.0)), "abaixo de 5 nao faz recuperacao");
        verificar("Recuperacao".equals(Calculadora.situacaoFinal(5.5, null)), "recuperacao sem nota continua");
        verificar("Aprovado apos recuperacao".equals(Calculadora.situacaoFinal(5.5, 7.0)),
                "(5.5+7)/2 = 6.25 aprova apos recuperacao");
        verificar("Aprovado apos recuperacao".equals(Calculadora.situacaoFinal(5.5, 5.0)),
                "max(5.5, (5.5+5)/2) = 5.5 aprova apos recuperacao (a prova nunca derruba a media)");
        verificarLanca(() -> Calculadora.situacaoFinal(5.0, 11.0), "nota de recuperacao invalida");

        // Media final com recuperacao: max(media, (media + rec) / 2), so na faixa de recuperacao
        verificarPerto(6.25, Calculadora.mediaFinal(5.5, 7.0), "media final sobe com recuperacao boa");
        verificarPerto(5.5, Calculadora.mediaFinal(5.5, 4.0), "media final nunca cai abaixo da media");
        verificarPerto(5.5, Calculadora.mediaFinal(5.5, null), "sem recuperacao, media final = media");
        verificarPerto(7.5, Calculadora.mediaFinal(7.5, 10.0), "aprovado direto: recuperacao ignorada");
        verificarPerto(3.0, Calculadora.mediaFinal(3.0, 10.0), "reprovado direto: recuperacao ignorada");
        verificarLanca(() -> Calculadora.mediaFinal(5.5, 11.0), "recuperacao maior que 10");
        verificarLanca(() -> Calculadora.mediaFinal(5.5, Double.NaN), "recuperacao NaN");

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
        verificar("disciplina;media;mediaFinal;situacao;conceito".equals(linhas[0]), "cabecalho do csv");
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

        // Agregados e ranking pela MEDIA FINAL (com recuperacao aplicada)
        Map<String, Double> recuperacoes = Map.of("Fisica", 8.0);
        verificarPerto((7.5 + 6.75 + 3.0) / 3, Calculadora.mediaGeralFinal(boletim, recuperacoes),
                "media geral final: Fisica 5.5 -> 6.75");
        verificar(Calculadora.aprovadasFinais(boletim, recuperacoes) == 2,
                "Fisica aprovada apos recuperacao conta no total");
        verificar(Calculadora.melhorDisciplinaFinal(boletim, recuperacoes) == matematica, "melhor pela media final");
        verificar(Calculadora.piorDisciplinaFinal(boletim, recuperacoes) == historia, "pior pela media final");
        verificarPerto((7.5 + 5.5 + 3.0) / 3, Calculadora.mediaGeralFinal(boletim, null),
                "recuperacoes null = nenhuma");
        verificar(Calculadora.rankingFinal(boletim, recuperacoes).get(1) == fisica,
                "ranking final mantem Fisica em 2o com 6.75");

        // Recuperacao pode inverter a ordem do ranking (media 6.0 + rec 10 -> 8.0 > 7.5)
        Disciplina virada = new Disciplina("Quimica", new double[]{6, 6, 6, 6});
        List<Disciplina> duas = List.of(matematica, virada);
        Map<String, Double> recQuimica = Map.of("Quimica", 10.0);
        verificar(Calculadora.ranking(duas).get(0) == matematica, "sem rec, Matematica lidera");
        verificar(Calculadora.rankingFinal(duas, recQuimica).get(0) == virada,
                "com rec, Quimica 8.0 lidera o ranking final");
        verificar(Calculadora.melhorDisciplinaFinal(duas, recQuimica) == virada,
                "melhor disciplina final vira com a recuperacao");
        verificarPerto(7.75, Calculadora.mediaGeralFinal(duas, recQuimica), "media geral final das duas");

        // Finais ponderadas: Fisica ponderada 5.7 + rec 8 -> max(5.7, 6.85) = 6.85
        verificarPerto(6.85, Calculadora.mediaFinal(Calculadora.mediaPonderada(fisica), 8.0),
                "media final ponderada de Fisica com rec 8");
        verificar(Calculadora.aprovadasFinaisPonderadas(boletim, recuperacoes) == 2,
                "aprovadas finais ponderadas contam a recuperacao");
        verificar(Calculadora.rankingFinalPonderado(boletim, recuperacoes).get(1) == fisica,
                "ranking final ponderado mantem Fisica em 2o");

        // CSV final: coluna mediaFinal e situacao/conceito da media final
        String[] linhasFinal = Calculadora.paraCsv(boletim, false, recuperacoes).split("\n");
        verificar(linhasFinal[2].startsWith("Fisica;5,5;6,8;"), "csv final: Fisica 5,5 -> 6,8");
        verificar(linhasFinal[2].endsWith(";Aprovado apos recuperacao;C"),
                "csv final: Fisica aprovada apos recuperacao, conceito C");
        verificar(linhasFinal[1].startsWith("Matematica;7,5;7,5;"), "csv final: sem rec, mediaFinal = media");

        System.out.println("TODOS OS TESTES PASSARAM (" + verificacoes + " verificacoes)");
    }
}
