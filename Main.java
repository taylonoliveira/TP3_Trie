import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    // Códigos de cores ANSI usados apenas para melhorar a aparência do terminal.
    private static final String VERDE = "\033[92m";
    private static final String CIANO = "\033[96m";
    private static final String AMARELO = "\033[93m";
    private static final String CINZA = "\033[90m";
    private static final String RESET = "\033[0m";
    private static final String LINHA = "--------------------------------------------------------";
    // Tenta usar cores quando há um console e o terminal não está marcado como dumb.
    private static boolean cores = System.console() != null && !"dumb".equals(System.getenv("TERM"));

    // Remove espaços das pontas e deixa tudo em minúsculas para padronizar a busca.
    static String normalizar(String texto) {
        return texto.trim().toLowerCase(Locale.ROOT);
    }

    // Aceita uma ou mais letras de a até z, sem números, espaços ou acentos.
    static boolean palavraValida(String palavra) {
        return palavra.matches("[a-z]+");
    }

    // Lê a base de palavras e monta a Trie na memória antes de abrir o menu.
    static TrieST<Boolean> carregar(Path arquivo) throws IOException {
        // Usamos Boolean porque só precisamos marcar quais palavras estão cadastradas.
        TrieST<Boolean> trie = new TrieST<>();
        // Abre o TXT em UTF-8; o try fecha o leitor automaticamente ao terminar.
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            // Lê uma linha por vez até readLine retornar null (fim do arquivo).
            while ((linha = leitor.readLine()) != null) {
                String palavra = normalizar(linha);
                // Só insere palavras no formato aceito. true marca a existência da chave.
                if (palavraValida(palavra)) trie.put(palavra, true);
            }
        }
        // Devolve a Trie já preenchida, pronta para as consultas.
        return trie;
    }

    // Daqui em diante, os métodos de apresentação cuidam do que aparece no terminal.
    // A função cor aplica a cor ao texto e depois restaura a cor padrão.
    private static String cor(String texto, String codigo) {
        return cores ? codigo + texto + RESET : texto;
    }

    // Imprime uma linha separadora para organizar a tela.
    private static void linha() {
        System.out.println(cor(LINHA, CIANO));
    }

    // Mostra as opções e a quantidade de palavras cadastradas na Trie.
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

    // Converte nanossegundos em milissegundos para mostrar o tempo da consulta.
    private static void tempo(long nanos) {
        System.out.printf(Locale.ROOT, "  Tempo da consulta: %.3f ms%n", nanos / 1_000_000.0);
    }

    // Opção 01: consulta uma palavra completa, sem procurar sugestões.
    private static void consultar(TrieST<Boolean> trie, String palavra) {
        // Marca o tempo antes e depois do contains, sem contar a impressão no terminal.
        long inicio = System.nanoTime();
        boolean existe = trie.contains(palavra);
        long duracao = System.nanoTime() - inicio;
        linha();
        // Mostra se a palavra está ou não na base carregada.
        System.out.println("  CONSULTA | " + palavra);
        System.out.println(cor(existe ? "  [OK] Palavra cadastrada." : "  [--] Palavra nao cadastrada na base.",
                existe ? VERDE : AMARELO));
        tempo(duracao);
        linha();
    }

    // Opção 02: procura todas as palavras que começam com o prefixo informado.
    private static void autocompletar(TrieST<Boolean> trie, String prefixo) {
        long inicio = System.nanoTime();
        // A Trie localiza o prefixo e coleta as sugestões antes de devolver o resultado.
        Iterable<String> sugestoes = trie.keysWithPrefix(prefixo);
        long duracao = System.nanoTime() - inicio;
        linha();
        System.out.println("  AUTOCOMPLETAR | " + cor(prefixo, VERDE));
        linha();
        // Este laço apenas percorre as sugestões prontas, numera e imprime cada uma.
        int total = 0;
        for (String palavra : sugestoes) {
            total++;
            // substring separa o restante da palavra para destacar o prefixo em verde.
            System.out.printf("  %s  %s%s%n", cor(String.format("%02d.", total), CINZA),
                    cor(prefixo, VERDE), palavra.substring(prefixo.length()));
        }
        // Se a fila estiver vazia, avisa que não encontrou sugestões.
        if (total == 0) System.out.println(cor("  Nenhuma sugestao encontrada.", AMARELO));
        linha();
        System.out.println("  Sugestoes encontradas: " + total);
        tempo(duracao);
        linha();
    }

    // Opção 03: mostra os dados da base e da estrutura usada.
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

    // Ponto de entrada do programa, executado ao usar java Main.
    public static void main(String[] args) {
        // Define o arquivo padrão e permite trocar a base ou configurar as cores por argumento.
        Path arquivo = Path.of("palavras.txt");
        for (String arg : args) {
            if (arg.equals("--sem-cor")) cores = false;
            else if (arg.equals("--cor")) cores = true;
            else arquivo = Path.of(arg);
        }
        // Carrega a Trie uma única vez por execução, antes do menu.
        TrieST<Boolean> trie;
        try {
            trie = carregar(arquivo);
        } catch (IOException e) {
            // Se não conseguir ler o arquivo, avisa e encerra sem abrir o menu.
            System.out.println("Nao foi possivel carregar o arquivo: " + arquivo);
            return;
        }
        // Não faz sentido abrir o menu se nenhuma palavra válida foi carregada.
        if (trie.isEmpty()) {
            System.out.println("O arquivo nao possui palavras validas.");
            return;
        }
        // Scanner recebe o que o usuário digita; o while mantém o menu rodando.
        try (Scanner teclado = new Scanner(System.in)) {
            while (true) {
                menu(trie.size());
                // Encerra se a entrada acabar ou se o usuário selecionar 0/00.
                if (!teclado.hasNextLine()) break;
                String opcao = teclado.nextLine().trim();
                if (opcao.equals("0") || opcao.equals("00")) break;
                // Decide qual operação executar de acordo com a opção escolhida.
                if (opcao.equals("3") || opcao.equals("03")) {
                    informacoes(arquivo, trie.size());
                } else if (opcao.equals("1") || opcao.equals("01") || opcao.equals("2") || opcao.equals("02")) {
                    // As opções 01 e 02 pedem texto; muda apenas o tipo de consulta.
                    boolean consulta = opcao.equals("1") || opcao.equals("01");
                    System.out.print(consulta ? "  Palavra: " : "  Prefixo: ");
                    if (!teclado.hasNextLine()) break;
                    // Padroniza e valida o texto antes de acessar a Trie.
                    String texto = normalizar(teclado.nextLine());
                    if (!palavraValida(texto)) {
                        System.out.println(cor("  Digite apenas letras de A a Z.", AMARELO));
                    } else if (consulta) {
                        // Palavra completa: chama contains por meio de consultar.
                        consultar(trie, texto);
                    } else {
                        // Prefixo: chama keysWithPrefix por meio de autocompletar.
                        autocompletar(trie, texto);
                    }
                } else {
                    System.out.println(cor("  Opcao invalida.", AMARELO));
                }
                // Aguarda o Enter antes de voltar ao menu para dar tempo de ler o resultado.
                System.out.print("  Pressione ENTER para voltar ao menu...");
                if (!teclado.hasNextLine()) break;
                teclado.nextLine();
            }
        }
        System.out.println(cor("\n  Programa encerrado.", VERDE));
    }
}
