import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final String VERDE = "\033[92m";
    private static final String CIANO = "\033[96m";
    private static final String AMARELO = "\033[93m";
    private static final String CINZA = "\033[90m";
    private static final String RESET = "\033[0m";
    private static final String LINHA = "--------------------------------------------------------";
    private static boolean cores = System.console() != null && !"dumb".equals(System.getenv("TERM"));

    static String normalizar(String texto) {
        return texto.trim().toLowerCase(Locale.ROOT);
    }

    static boolean palavraValida(String palavra) {
        return palavra.matches("[a-z]+");
    }

    static TrieST<Boolean> carregar(Path arquivo) throws IOException {
        TrieST<Boolean> trie = new TrieST<>();
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String palavra = normalizar(linha);
                if (palavraValida(palavra)) trie.put(palavra, true);
            }
        }
        return trie;
    }

    // Metodos de apresentacao: nao alteram os algoritmos da Trie.
    private static String cor(String texto, String codigo) {
        return cores ? codigo + texto + RESET : texto;
    }

    private static void linha() {
        System.out.println(cor(LINHA, CIANO));
    }

    private static void menu(int total) {
        System.out.println();
        linha();
        System.out.println(cor("                  TRIE | AUTOCOMPLETE", VERDE));
        System.out.println("              TP3 - ACD | UNIPAMPA");
        linha();
        System.out.println("  Palavras carregadas: " + cor(Integer.toString(total), VERDE));
        System.out.println("  Estrutura: Trie de 256 vias");
        linha();
        System.out.println("  [01] Consultar palavra");
        System.out.println("  [02] Autocompletar por prefixo");
        System.out.println("  [03] Informacoes da base");
        System.out.println("  [00] Encerrar programa");
        linha();
        System.out.print("  Opcao: ");
    }

    private static void tempo(long nanos) {
        System.out.printf(Locale.ROOT, "  Tempo da consulta: %.3f ms%n", nanos / 1_000_000.0);
    }

    private static void consultar(TrieST<Boolean> trie, String palavra) {
        long inicio = System.nanoTime();
        boolean existe = trie.contains(palavra);
        long duracao = System.nanoTime() - inicio;
        linha();
        System.out.println("  CONSULTA | " + palavra);
        System.out.println(cor(existe ? "  [OK] Palavra cadastrada." : "  [--] Palavra nao cadastrada na base.",
                existe ? VERDE : AMARELO));
        tempo(duracao);
        linha();
    }

    private static void autocompletar(TrieST<Boolean> trie, String prefixo) {
        long inicio = System.nanoTime();
        Iterable<String> sugestoes = trie.keysWithPrefix(prefixo);
        long duracao = System.nanoTime() - inicio;
        linha();
        System.out.println("  AUTOCOMPLETAR | " + cor(prefixo, VERDE));
        linha();
        int total = 0;
        for (String palavra : sugestoes) {
            total++;
            System.out.printf("  %s  %s%s%n", cor(String.format("%02d.", total), CINZA),
                    cor(prefixo, VERDE), palavra.substring(prefixo.length()));
        }
        if (total == 0) System.out.println(cor("  Nenhuma sugestao encontrada.", AMARELO));
        linha();
        System.out.println("  Sugestoes encontradas: " + total);
        tempo(duracao);
        linha();
    }

    private static void informacoes(Path arquivo, int total) {
        linha();
        System.out.println(cor("  INFORMACOES DA BASE", CIANO));
        System.out.println("  Arquivo: " + arquivo);
        System.out.println("  Palavras distintas: " + total);
        System.out.println("  Estrutura: Trie de 256 vias");
        System.out.println("  Linguagem: Java");
        System.out.println("  Ordem das sugestoes: alfabetica");
        linha();
    }

    public static void main(String[] args) {
        Path arquivo = Path.of("palavras.txt");
        for (String arg : args) {
            if (arg.equals("--sem-cor")) cores = false;
            else if (arg.equals("--cor")) cores = true;
            else arquivo = Path.of(arg);
        }
        TrieST<Boolean> trie;
        try {
            trie = carregar(arquivo);
        } catch (IOException e) {
            System.out.println("Nao foi possivel carregar o arquivo: " + arquivo);
            return;
        }
        if (trie.isEmpty()) {
            System.out.println("O arquivo nao possui palavras validas.");
            return;
        }
        try (Scanner teclado = new Scanner(System.in)) {
            while (true) {
                menu(trie.size());
                if (!teclado.hasNextLine()) break;
                String opcao = teclado.nextLine().trim();
                if (opcao.equals("0") || opcao.equals("00")) break;
                if (opcao.equals("3") || opcao.equals("03")) {
                    informacoes(arquivo, trie.size());
                } else if (opcao.equals("1") || opcao.equals("01") || opcao.equals("2") || opcao.equals("02")) {
                    boolean consulta = opcao.equals("1") || opcao.equals("01");
                    System.out.print(consulta ? "  Palavra: " : "  Prefixo: ");
                    if (!teclado.hasNextLine()) break;
                    String texto = normalizar(teclado.nextLine());
                    if (!palavraValida(texto)) {
                        System.out.println(cor("  Digite apenas letras de A a Z.", AMARELO));
                    } else if (consulta) {
                        consultar(trie, texto);
                    } else {
                        autocompletar(trie, texto);
                    }
                } else {
                    System.out.println(cor("  Opcao invalida.", AMARELO));
                }
                System.out.print("  Pressione ENTER para voltar ao menu...");
                if (!teclado.hasNextLine()) break;
                teclado.nextLine();
            }
        }
        System.out.println(cor("\n  Programa encerrado.", VERDE));
    }
}
