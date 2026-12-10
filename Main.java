import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    // A aplicação aceita apenas palavras inglesas formadas por letras a-z.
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

    public static void main(String[] args) {
        Path arquivo = Path.of(args.length == 0 ? "palavras.txt" : args[0]);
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
        System.out.println("Palavras cadastradas: " + trie.size());
        try (Scanner teclado = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== TP3 - Autocompletar em ingles ===");
                System.out.println("1 - Verificar palavra");
                System.out.println("2 - Autocompletar por prefixo");
                System.out.println("0 - Sair");
                System.out.print("Opcao: ");
                if (!teclado.hasNextLine()) break;
                String opcao = teclado.nextLine().trim();
                if (opcao.equals("0")) break;
                if (!opcao.equals("1") && !opcao.equals("2")) {
                    System.out.println("Opcao invalida.");
                    continue;
                }
                System.out.print(opcao.equals("1") ? "Palavra: " : "Prefixo: ");
                if (!teclado.hasNextLine()) break;
                String texto = normalizar(teclado.nextLine());
                if (!palavraValida(texto)) {
                    System.out.println("Digite apenas letras de A a Z.");
                    continue;
                }
                if (opcao.equals("1")) {
                    System.out.println(trie.contains(texto) ? "Palavra cadastrada." : "Palavra nao cadastrada na base.");
                } else {
                    int total = 0;
                    for (String palavra : trie.keysWithPrefix(texto)) {
                        System.out.println(palavra);
                        total++;
                    }
                    System.out.println("Sugestoes encontradas: " + total);
                }
            }
        }
    }
}
