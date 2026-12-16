import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

/**
 * Boletim do M-1000 (CLI, Java puro com javac).
 *
 * Modos:
 *  - Interativo:  java -cp out Boletim
 *      pede disciplina e as 4 notas bimestrais (e a recuperacao, se a media
 *      ficar entre 5 e 7), ate voce deixar o nome vazio.
 *  - Argumentos:  java -cp out Boletim "Matematica:8,7,9,6" "Fisica:5,6,4,7@8"
 *      cada argumento e "Nome:n1,n2,n3,n4" e o sufixo opcional "@nota" lanca a
 *      nota de recuperacao daquela disciplina (so vale para quem ficou em
 *      recuperacao: media final = max(media, (media+rec)/2), aprova com >= 5).
 *      Tudo fica em memoria nesta execucao — nao ha persistencia em arquivo.
 *  - CSV:         java -cp out Boletim --csv "Matematica:8,7,9,6"
 *      imprime o boletim em CSV (separador ';') em vez do resumo formatado.
 *  - Ponderada:   adicione --ponderada para usar a media ponderada com pesos
 *      1-2-3-4 por bimestre (o ultimo bimestre vale mais) em tudo: situacao,
 *      conceito, ranking, melhor/pior disciplina e CSV.
 *  A recuperacao aplicada entra na media final do boletim inteiro: media geral,
 *  aprovadas, melhor/pior disciplina, ranking e CSV usam a media final.
 */
public class Boletim {

    private record Leitura(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
    }

    public static void main(String[] args) {
        boolean comoCsv = false;
        boolean ponderada = false;
        List<String> argumentos = new ArrayList<>();
        for (String arg : args) {
            if ("--csv".equals(arg)) {
                comoCsv = true;
            } else if ("--ponderada".equals(arg)) {
                ponderada = true;
            } else {
                argumentos.add(arg);
            }
        }

        Leitura leitura;
        try {
            leitura = (!argumentos.isEmpty())
                    ? lerDosArgumentos(argumentos)
                    : lerDoConsole(ponderada);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
            System.exit(1);
            return;
        }

        List<Disciplina> disciplinas = leitura.disciplinas();
        if (disciplinas.isEmpty()) {
            System.out.println("Nenhuma disciplina informada.");
            return;
        }

        Map<String, Double> recuperacoes = leitura.recuperacoes();

        if (comoCsv) {
            System.out.println(Calculadora.paraCsv(disciplinas, ponderada, recuperacoes));
            return;
        }

        Locale ptBr = Locale.forLanguageTag("pt-BR");
        System.out.println();
        System.out.println(ponderada ? "===== BOLETIM (media ponderada 1-2-3-4) =====" : "===== BOLETIM =====");
        for (Disciplina d : disciplinas) {
            double media = mediaDe(d, ponderada);
            Double rec = recuperacoes.get(d.nome());
            String situacao = Calculadora.situacaoFinal(media, rec);
            double mediaFinal = Calculadora.mediaFinal(media, rec);
            if (rec != null && "Recuperacao".equals(Calculadora.situacao(media))) {
                System.out.printf(ptBr, "%-22s media %.1f -> final %.1f  conceito %s  (%s)%n",
                        d.nome(), media, mediaFinal, Calculadora.conceito(mediaFinal), situacao);
            } else {
                System.out.printf(ptBr, "%-22s media %.1f  conceito %s  (%s)%n",
                        d.nome(), media, Calculadora.conceito(media), situacao);
            }
        }

        double geral = ponderada
                ? Calculadora.mediaGeralFinalPonderada(disciplinas, recuperacoes)
                : Calculadora.mediaGeralFinal(disciplinas, recuperacoes);
        Disciplina melhor = ponderada
                ? Calculadora.melhorDisciplinaFinalPonderada(disciplinas, recuperacoes)
                : Calculadora.melhorDisciplinaFinal(disciplinas, recuperacoes);
        Disciplina pior = ponderada
                ? Calculadora.piorDisciplinaFinalPonderada(disciplinas, recuperacoes)
                : Calculadora.piorDisciplinaFinal(disciplinas, recuperacoes);
        long aprovadas = ponderada
                ? Calculadora.aprovadasFinaisPonderadas(disciplinas, recuperacoes)
                : Calculadora.aprovadasFinais(disciplinas, recuperacoes);
        System.out.println("---------------------");
        System.out.printf(ptBr, "Media geral:        %.1f  conceito %s  (%s)%n",
                geral, Calculadora.conceito(geral), Calculadora.situacao(geral));
        System.out.printf(ptBr, "Melhor disciplina:  %s (%.1f)%n",
                melhor.nome(), mediaFinalDe(melhor, ponderada, recuperacoes));
        System.out.printf(ptBr, "Pior disciplina:    %s (%.1f)%n",
                pior.nome(), mediaFinalDe(pior, ponderada, recuperacoes));
        System.out.printf(ptBr, "Disciplinas aprovadas: %d de %d%n",
                aprovadas, disciplinas.size());

        System.out.println();
        System.out.println("Ranking (maior para menor media final):");
        List<Disciplina> ranking = ponderada
                ? Calculadora.rankingFinalPonderado(disciplinas, recuperacoes)
                : Calculadora.rankingFinal(disciplinas, recuperacoes);
        for (int i = 0; i < ranking.size(); i++) {
            Disciplina d = ranking.get(i);
            System.out.printf(ptBr, "  %do. %-20s %.1f%n", i + 1, d.nome(), mediaFinalDe(d, ponderada, recuperacoes));
        }
    }

    private static double mediaDe(Disciplina disciplina, boolean ponderada) {
        return ponderada ? Calculadora.mediaPonderada(disciplina) : disciplina.media();
    }

    private static double mediaFinalDe(Disciplina disciplina, boolean ponderada,
                                       Map<String, Double> recuperacoes) {
        return Calculadora.mediaFinal(mediaDe(disciplina, ponderada), recuperacoes.get(disciplina.nome()));
    }

    private static Leitura lerDosArgumentos(List<String> args) {
        List<Disciplina> disciplinas = new ArrayList<>();
        Map<String, Double> recuperacoes = new HashMap<>();
        for (String arg : args) {
            String[] partes = arg.split(":", 2);
            if (partes.length != 2) {
                throw new IllegalArgumentException(
                        "Argumento invalido: '" + arg + "'. Use \"Nome:nota1,nota2,nota3,nota4[@recuperacao]\".");
            }
            String nome = partes[0].trim();
            String resto = partes[1].trim();

            Double recuperacao = null;
            int arroba = resto.indexOf('@');
            if (arroba >= 0) {
                recuperacao = Double.parseDouble(resto.substring(arroba + 1).trim());
                Calculadora.validarNota(recuperacao);
                resto = resto.substring(0, arroba);
            }

            String[] textos = resto.split(",");
            double[] notas = new double[textos.length];
            for (int i = 0; i < textos.length; i++) {
                notas[i] = Double.parseDouble(textos[i].trim());
            }
            Disciplina disciplina = new Disciplina(nome, notas);
            disciplinas.add(disciplina);
            if (recuperacao != null) {
                recuperacoes.put(disciplina.nome(), recuperacao);
            }
        }
        return new Leitura(disciplinas, recuperacoes);
    }

    private static Leitura lerDoConsole(boolean ponderada) {
        Scanner entrada = new Scanner(System.in);
        List<Disciplina> disciplinas = new ArrayList<>();
        Map<String, Double> recuperacoes = new HashMap<>();
        System.out.println("Digite as disciplinas (nome vazio encerra).");
        while (true) {
            System.out.print("Disciplina: ");
            String nome = entrada.nextLine().trim();
            if (nome.isEmpty()) {
                break;
            }
            double[] notas = new double[4];
            for (int i = 0; i < 4; i++) {
                System.out.print("  Nota do " + (i + 1) + "o bimestre: ");
                notas[i] = Double.parseDouble(entrada.nextLine().trim().replace(',', '.'));
            }
            Disciplina disciplina = new Disciplina(nome, notas);
            disciplinas.add(disciplina);

            if ("Recuperacao".equals(Calculadora.situacao(mediaDe(disciplina, ponderada)))) {
                System.out.print("  Nota de recuperacao (Enter para nenhuma): ");
                String texto = entrada.nextLine().trim().replace(',', '.');
                if (!texto.isEmpty()) {
                    double notaRecuperacao = Double.parseDouble(texto);
                    Calculadora.validarNota(notaRecuperacao);
                    recuperacoes.put(disciplina.nome(), notaRecuperacao);
                }
            }
        }
        entrada.close();
        return new Leitura(disciplinas, recuperacoes);
    }
}
