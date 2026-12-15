import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Boletim do M-1000 (CLI, Java puro com javac).
 *
 * Dois modos:
 *  - Interativo:  java -cp out Boletim
 *      pede disciplina e as 4 notas bimestrais, ate voce deixar o nome vazio.
 *  - Argumentos:  java -cp out Boletim "Matematica:8,7,9,6" "Fisica:5,6,4,7"
 *      cada argumento e "Nome:nota1,nota2,nota3,nota4".
 */
public class Boletim {

    public static void main(String[] args) {
        List<Disciplina> disciplinas;
        try {
            disciplinas = (args.length > 0) ? lerDosArgumentos(args) : lerDoConsole();
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
            System.exit(1);
            return;
        }

        if (disciplinas.isEmpty()) {
            System.out.println("Nenhuma disciplina informada.");
            return;
        }

        System.out.println();
        System.out.println("===== BOLETIM =====");
        for (Disciplina d : disciplinas) {
            System.out.printf(Locale.forLanguageTag("pt-BR"), "%-22s media %.1f  (%s)%n",
                    d.nome(), d.media(), Calculadora.situacao(d.media()));
        }

        double geral = Calculadora.mediaGeral(disciplinas);
        System.out.println("---------------------");
        System.out.printf(Locale.forLanguageTag("pt-BR"), "Media geral:        %.1f  (%s)%n",
                geral, Calculadora.situacao(geral));
        System.out.printf(Locale.forLanguageTag("pt-BR"), "Melhor disciplina:  %s (%.1f)%n",
                Calculadora.melhorDisciplina(disciplinas).nome(),
                Calculadora.melhorDisciplina(disciplinas).media());
        System.out.printf(Locale.forLanguageTag("pt-BR"), "Pior disciplina:    %s (%.1f)%n",
                Calculadora.piorDisciplina(disciplinas).nome(),
                Calculadora.piorDisciplina(disciplinas).media());
        System.out.printf(Locale.forLanguageTag("pt-BR"), "Disciplinas aprovadas: %d de %d%n",
                Calculadora.aprovadas(disciplinas), disciplinas.size());
    }

    private static List<Disciplina> lerDosArgumentos(String[] args) {
        List<Disciplina> disciplinas = new ArrayList<>();
        for (String arg : args) {
            String[] partes = arg.split(":", 2);
            if (partes.length != 2) {
                throw new IllegalArgumentException(
                        "Argumento invalido: '" + arg + "'. Use \"Nome:nota1,nota2,nota3,nota4\".");
            }
            String[] textos = partes[1].split(",");
            double[] notas = new double[textos.length];
            for (int i = 0; i < textos.length; i++) {
                notas[i] = Double.parseDouble(textos[i].trim());
            }
            disciplinas.add(new Disciplina(partes[0], notas));
        }
        return disciplinas;
    }

    private static List<Disciplina> lerDoConsole() {
        Scanner entrada = new Scanner(System.in);
        List<Disciplina> disciplinas = new ArrayList<>();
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
            disciplinas.add(new Disciplina(nome, notas));
        }
        entrada.close();
        return disciplinas;
    }
}
