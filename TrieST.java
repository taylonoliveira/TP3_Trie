/*
 * Adaptado do TrieST.java fornecido pelo professor de ACD.
 * Referência: Robert Sedgewick e Kevin Wayne, Algorithms, 4th ed., seção 5.2.
 * https://algs4.cs.princeton.edu/52trie/TrieST.java.html
 * Métodos centrais preservados; demonstração original e operações de
 * padrão e maior prefixo omitidas por não serem necessárias à aplicação.
 */
import java.util.Queue;
import java.util.LinkedList;
public class TrieST<Value> {
    private static final int R = 256;        // 256 possíveis índices de caracteres

    private Node root;      // Raiz da Trie
    private int n;          // Quantidade de chaves cadastradas

    private static class Node {
        private Object val; // Valor associado à chave; null indica ausência de chave neste nó.
        private Node[] next = new Node[R]; // Referências aos possíveis filhos.
    }

    public TrieST() {
    }

    public Value get(String key) {
        if (key == null) throw new IllegalArgumentException("argument to get() is null");
        Node x = get(root, key, 0);
        if (x == null) return null;
        return (Value) x.val;
    }

    public boolean contains(String key) {
        if (key == null) throw new IllegalArgumentException("argument to contains() is null");
        return get(key) != null;
    }

    // Busca recursiva: d indica o próximo caractere da chave.
    private Node get(Node x, String key, int d) {
        if (x == null) return null;
        if (d == key.length()) return x;
        char c = key.charAt(d);
        return get(x.next[c], key, d+1);
    }

    public void put(String key, Value val) {
        if (key == null) throw new IllegalArgumentException("first argument to put() is null");
        if (val == null) delete(key);
        else root = put(root, key, val, 0);
    }

    // Cria os nós ausentes e associa o valor ao final da chave.
    private Node put(Node x, String key, Value val, int d) {
        if (x == null) x = new Node();
        if (d == key.length()) {
            if (x.val == null) n++; // Conta apenas chaves novas.
            x.val = val;
            return x;
        }
        char c = key.charAt(d);
        x.next[c] = put(x.next[c], key, val, d+1);
        return x;
    }

    public int size() {
        return n;
    }

    public boolean isEmpty() {
        return size() == 0;
    }

    public Iterable<String> keys() {
        return keysWithPrefix("");
    }

    // Localiza o prefixo e coleta as chaves de sua subárvore.
    public Iterable<String> keysWithPrefix(String prefix) {
        Queue<String> results = new LinkedList<String>();
        Node x = get(root, prefix, 0);
        collect(x, new StringBuilder(prefix), results);
        return results;
    }

    // Percorre os filhos em ordem crescente e desfaz cada extensão do prefixo.
    private void collect(Node x, StringBuilder prefix, Queue<String> results) {
        if (x == null) return;
        if (x.val != null) results.add(prefix.toString());
        for (char c = 0; c < R; c++) {
            prefix.append(c);
            collect(x.next[c], prefix, results);
            prefix.deleteCharAt(prefix.length() - 1);
        }
    }

    public void delete(String key) {
        if (key == null) throw new IllegalArgumentException("argument to delete() is null");
        root = delete(root, key, 0);
    }

    private Node delete(Node x, String key, int d) {
        if (x == null) return null;
        if (d == key.length()) {
            if (x.val != null) n--;
            x.val = null;
        }
        else {
            char c = key.charAt(d);
            x.next[c] = delete(x.next[c], key, d+1);
        }

        // Remove o nó somente se não tiver valor nem filhos.
        if (x.val != null) return x;
        for (int c = 0; c < R; c++)
            if (x.next[c] != null)
                return x;
        return null;
    }

}
