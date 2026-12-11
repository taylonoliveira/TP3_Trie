import java.util.Queue;
import java.util.LinkedList;
public class TrieST<Value> {
    // Cada caractere serve como índice no vetor de filhos (por exemplo, 'a' vale 97).
    private static final int R = 256;        // 256 possíveis índices de caracteres

    private Node root;      // Raiz da Trie
    private int n;          // Quantidade de chaves cadastradas

    // Um nó guarda o valor da chave e os caminhos para os próximos caracteres.
    // A letra não fica guardada no nó: ela é identificada pelo índice no next do pai.
    private static class Node {
        private Object val; // Valor associado à chave; null indica ausência de chave neste nó.
        private Node[] next = new Node[R]; // Referências aos possíveis filhos.
    }

    // A Trie começa vazia: root é null e n começa em zero.
    public TrieST() {
    }

    // Get público: pede a busca a partir da raiz e devolve o valor da palavra.
    public Value get(String key) {
        if (key == null) throw new IllegalArgumentException("argument to get() is null");
        Node x = get(root, key, 0);
        if (x == null) return null;
        // Se o caminho existe mas não termina em uma palavra cadastrada, val é null.
        return (Value) x.val;
    }

    // Basta conferir se a chave tem algum valor associado. Aqui cadastramos com true.
    public boolean contains(String key) {
        if (key == null) throw new IllegalArgumentException("argument to contains() is null");
        return get(key) != null;
    }

    // Get privado: percorre a árvore e devolve o nó, não o valor.
    // x é o nó atual e d é a posição do próximo caractere da palavra.
    private Node get(Node x, String key, int d) {
        // Se o caminho acabou antes da palavra, ela não existe na árvore.
        if (x == null) return null;
        // Se já percorremos todas as letras, encontramos o nó procurado.
        if (d == key.length()) return x;
        char c = key.charAt(d);
        // Avança pelo filho da letra atual e passa para a próxima posição da palavra.
        return get(x.next[c], key, d+1);
    }

    // Put público: começa a inserção pela raiz. Valor null significa remover a chave.
    public void put(String key, Value val) {
        if (key == null) throw new IllegalArgumentException("first argument to put() is null");
        if (val == null) delete(key);
        else root = put(root, key, val, 0);
    }

    // Put privado: vai montando o caminho da palavra, reaproveitando os nós existentes.
    private Node put(Node x, String key, Value val, int d) {
        // Só cria um nó se ainda não existir um para esse caminho.
        if (x == null) x = new Node();
        // Chegamos ao final da palavra. Marcamos esse nó como uma chave cadastrada.
        if (d == key.length()) {
            if (x.val == null) n++; // Conta apenas chaves novas.
            x.val = val;
            return x;
        }
        char c = key.charAt(d);
        // Guarda a referência devolvida pela recursão para conectar os nós criados.
        x.next[c] = put(x.next[c], key, val, d+1);
        return x;
    }

    // Retorna o número de palavras distintas, não o número de nós.
    public int size() {
        return n;
    }

    // Verifica se não há nenhuma chave cadastrada.
    public boolean isEmpty() {
        return size() == 0;
    }

    // Com prefixo vazio, a coleta começa na raiz e lista todas as chaves.
    // Esse método faz parte da Trie, mas não é chamado pelo menu.
    public Iterable<String> keys() {
        return keysWithPrefix("");
    }

    // Autocomplete: primeiro encontra o nó do prefixo, depois coleta as palavras abaixo dele.
    public Iterable<String> keysWithPrefix(String prefix) {
        // A fila guarda as sugestões na ordem em que forem encontradas.
        Queue<String> results = new LinkedList<String>();
        // Usa o get privado porque precisamos do nó, mesmo que val seja null.
        Node x = get(root, prefix, 0);
        // O StringBuilder permite acrescentar e retirar letras durante a busca.
        collect(x, new StringBuilder(prefix), results);
        return results;
    }

    // Coleta em profundidade: explora um ramo inteiro antes de passar para o próximo.
    private void collect(Node x, StringBuilder prefix, Queue<String> results) {
        // Se esse filho não existe, termina só esta chamada, não a busca toda.
        if (x == null) return;
        // Se o nó marca uma palavra, guarda uma cópia do texto atual na fila.
        if (x.val != null) results.add(prefix.toString());
        // Percorre os 256 índices em ordem crescente, gerando sugestões em ordem alfabética para a-z.
        for (char c = 0; c < R; c++) {
            // Acrescenta a letra e visita o filho correspondente.
            prefix.append(c);
            collect(x.next[c], prefix, results);
            // Ao voltar da recursão, retira a letra para restaurar o texto do nó anterior.
            // Sem isso, as letras de ramos diferentes ficariam misturadas (backtracking).
            prefix.deleteCharAt(prefix.length() - 1);
        }
    }

    // Delete público: inicia a remoção na raiz e guarda a raiz resultante.
    // Não é uma opção do menu atual, mas é usado pelo put quando val é null.
    public void delete(String key) {
        if (key == null) throw new IllegalArgumentException("argument to delete() is null");
        root = delete(root, key, 0);
    }

    // Delete privado: encontra a palavra e remove apenas os nós que não são mais necessários.
    private Node delete(Node x, String key, int d) {
        // Se o caminho não existe, não há nada para remover neste ramo.
        if (x == null) return null;
        // No final da palavra, retira a marca de chave e diminui n se ela existia.
        if (d == key.length()) {
            if (x.val != null) n--;
            x.val = null;
        }
        else {
            char c = key.charAt(d);
            // Atualiza a referência do filho: ela pode virar null após a remoção.
            x.next[c] = delete(x.next[c], key, d+1);
        }

        // Mantém o nó se ele representar outra palavra ou ainda tiver filhos.
        // Exemplo: ao excluir completar, completa continua cadastrada.
        if (x.val != null) return x;
        for (int c = 0; c < R; c++)
            if (x.next[c] != null)
                return x;
        // Sem valor e sem filhos, o nó pode ser desconectado da Trie.
        return null;
    }

}
