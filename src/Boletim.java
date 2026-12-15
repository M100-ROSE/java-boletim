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
 *      ficar entre 4 e 6), ate voce deixar o nome vazio.
 *  - Argumentos:  java -cp out Boletim "Matematica:8,7,9,6" "Fisica:5,6,4,7@8"
 *      cada argumento e "Nome:n1,n2,n3,n4" e o sufixo opcional "@nota" e a
 *      nota de recuperacao daquela disciplina.
 *  - CSV:         java -cp out Boletim --csv "Matematica:8,7,9,6"
 *      imprime o boletim em CSV (separador ';') em vez do resumo formatado.
 */
public class Boletim {

    private record Leitura(List<Disciplina> disciplinas, Map<String, Double> recuperacoes) {
    }

    public static void main(String[] args) {
        boolean comoCsv = false;
        List<String> argumentos = new ArrayList<>();
        for (String arg : args) {
            if ("--csv".equals(arg)) {
                comoCsv = true;
            } else {
                argumentos.add(arg);
            }
        }

        Leitura leitura;
        try {
            leitura = (!argumentos.isEmpty())
                    ? lerDosArgumentos(argumentos)
                    : lerDoConsole();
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

        if (comoCsv) {
            System.out.println(Calculadora.paraCsv(disciplinas));
            return;
        }

        Locale ptBr = Locale.forLanguageTag("pt-BR");
        System.out.println();
        System.out.println("===== BOLETIM =====");
        for (Disciplina d : disciplinas) {
            Double rec = leitura.recuperacoes().get(d.nome());
            String situacao = Calculadora.situacaoFinal(d.media(), rec);
            System.out.printf(ptBr, "%-22s media %.1f  conceito %s  (%s)%n",
                    d.nome(), d.media(), Calculadora.conceito(d.media()), situacao);
        }

        double geral = Calculadora.mediaGeral(disciplinas);
        System.out.println("---------------------");
        System.out.printf(ptBr, "Media geral:        %.1f  conceito %s  (%s)%n",
                geral, Calculadora.conceito(geral), Calculadora.situacao(geral));
        System.out.printf(ptBr, "Melhor disciplina:  %s (%.1f)%n",
                Calculadora.melhorDisciplina(disciplinas).nome(),
                Calculadora.melhorDisciplina(disciplinas).media());
        System.out.printf(ptBr, "Pior disciplina:    %s (%.1f)%n",
                Calculadora.piorDisciplina(disciplinas).nome(),
                Calculadora.piorDisciplina(disciplinas).media());
        System.out.printf(ptBr, "Disciplinas aprovadas: %d de %d%n",
                Calculadora.aprovadas(disciplinas), disciplinas.size());

        System.out.println();
        System.out.println("Ranking (maior para menor media):");
        List<Disciplina> ranking = Calculadora.ranking(disciplinas);
        for (int i = 0; i < ranking.size(); i++) {
            Disciplina d = ranking.get(i);
            System.out.printf(ptBr, "  %do. %-20s %.1f%n", i + 1, d.nome(), d.media());
        }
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

    private static Leitura lerDoConsole() {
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

            if ("Recuperacao".equals(Calculadora.situacao(disciplina.media()))) {
                System.out.print("  Nota de recuperacao (Enter para nenhuma): ");
                String texto = entrada.nextLine().trim().replace(',', '.');
                if (!texto.isEmpty()) {
                    recuperacoes.put(disciplina.nome(), Double.parseDouble(texto));
                }
            }
        }
        entrada.close();
        return new Leitura(disciplinas, recuperacoes);
    }
}
