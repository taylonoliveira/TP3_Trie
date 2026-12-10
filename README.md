# TP3 — Autocompletar palavras com Trie

Algoritmos e Classificação de Dados — Engenharia de Computação — UNIPAMPA.

## 1. Requisitos

- Carregar uma lista de palavras em inglês, uma por linha, de um arquivo TXT.
- Verificar se uma palavra está cadastrada na base (não é um corretor ortográfico completo).
- Sugerir todas as palavras cadastradas que começam pelo prefixo informado.
- Exibir um menu no terminal, incluindo a opção de sair.

Java puro, sem dependências externas. Palavras são convertidas para minúsculas e apenas letras a-z são aceitas; linhas vazias, pontuação e outros caracteres são ignorados. Duplicatas correspondem a uma única chave. O valor Boolean `true` apenas marca uma palavra cadastrada.

## 2. Projeto da solução

A Trie compartilha os prefixos das palavras. O método `keysWithPrefix` encontra o nó do prefixo com `get` e coleta as chaves descendentes com `collect`, na ordem dos caracteres. Não há varredura da lista original durante as consultas. A estrutura `Node` mantém `Object val` e `Node[] next` com 256 posições, conforme o código de aula.

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
        ~carregar(Path arquivo) TrieST
        ~normalizar(String texto) String
        ~palavraValida(String palavra) boolean
        -menu(int total) void
        -consultar(TrieST trie, String palavra) void
        -autocompletar(TrieST trie, String prefixo) void
        -informacoes(Path arquivo, int total) void
    }
    class TrieST~Value~ {
        -Node root
        -int n
        -int R
        +put(String key, Value val) void
        +get(String key) Value
        +contains(String key) boolean
        +size() int
        +isEmpty() boolean
        +keys() Iterable
        +keysWithPrefix(String prefix) Iterable
        +delete(String key) void
        -collect(Node x, StringBuilder prefix, Queue results) void
    }
    class Node {
        -Object val
        -Node[] next
    }
    Main ..> TrieST : utiliza
    TrieST *-- Node : raiz
    Node --> Node : next
```

`TrieST.java`: adaptado do arquivo fornecido pelo professor, baseado em Sedgewick e Wayne. Os métodos de inserção, busca, coleta e remoção foram preservados; foram retirados o menu demonstrativo original, a busca por padrão e a operação de maior prefixo (não necessárias ao TP3). `Main.java` contém somente a lógica da aplicação.

## 3. Como executar

Abra o terminal na pasta do projeto. JDK 21 recomendado (versão utilizada nos testes).

```bash
javac -encoding UTF-8 TrieST.java Main.java
java Main
```

O menu apresenta consulta exata (01), autocomplete por prefixo (02), informações da base (03) e saída (00). As sugestões são numeradas e o tempo da operação na Trie é exibido em milissegundos, sem incluir a impressão dos resultados. Pressione Enter após cada operação para retornar ao menu.

Em terminais sem suporte a cores ANSI, execute:

```bash
java Main --sem-cor
```

Para ativar cores explicitamente em um terminal compatível, use `java Main --cor`.

Para usar outro arquivo, com uma palavra por linha:

```bash
java Main outra_base.txt
```

## 4. Exemplo

Escolha 2 e informe `compu`. O programa lista a palavra `computer`. Para mais sugestões, experimente `comp`. Na opção 1, `computer` está cadastrada, mas `compu` não está. A existência de um caminho na Trie não significa que o prefixo seja uma palavra cadastrada.

## 5. Base de palavras

`palavras.txt` contém **2662 palavras distintas**, extraídas do arquivo CambridgeWords.txt indicado no enunciado do TP3. A fonte pode ser consultada em https://drive.google.com/file/d/1tZSoUbVtjTV7ZdZAnnCvKy2TU3SSjg_n/view?usp=sharing.

O arquivo original contém palavras, classificações gramaticais, exemplos e expressões. Para manter o formato de uma palavra por linha, foram selecionadas entradas não indentadas cujo termo é formado apenas por letras A-Z, seguido imediatamente por uma classificação gramatical reconhecida. Variantes separadas por `/` foram separadas em palavras individuais. Os termos foram convertidos para minúsculas, ordenados e deduplicados. Expressões compostas, pontuação, exemplos e entradas de formato irregular ficaram de fora; portanto, a lista é um subconjunto da fonte, não uma transcrição integral nem um dicionário completo.

O preparo da base foi feito uma única vez, fora da aplicação. Nenhum método da Trie ou do menu precisou ser alterado. A aplicação continua lendo o arquivo TXT diretamente em Java.

## 6. Referências

- Enunciado do TP3 de ACD e código `TrieST.java` disponibilizado pelo professor.
- SEDGEWICK, Robert; WAYNE, Kevin. Algorithms. 4th ed., 2011. Seção 5.2. https://algs4.cs.princeton.edu/52trie/TrieST.java.html

## 7. Demonstração individual

Execute `java Main` e confira o total de 2662 palavras carregadas.

| Opção | Entrada | Resultado esperado |
|---|---|---|
| 1 | `computer` | Palavra cadastrada |
| 1 | `compu` | Palavra não cadastrada |
| 2 | `comp` | 11 sugestões, em ordem alfabética |
| 2 | `xyz` | Nenhuma sugestão |
| 3 | — | Informações da base |
| 0 | — | Encerra o programa |

A demonstração permite observar que uma chave completa é marcada pelo valor armazenado no nó final, enquanto um prefixo pode existir sem ser uma palavra cadastrada. A busca exata percorre os caracteres; o autocomplete localiza o prefixo e percorre sua subárvore. O custo da coleta depende também do tamanho dessa subárvore e da saída produzida.

Na compilação, pode aparecer o aviso de conversão genérica não verificada de `Object` para `Value`, presente no modelo de Trie estudado. Use versões compatíveis de `java` e `javac`.
