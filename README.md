# TP3 — Autocompletar palavras com Trie

Algoritmos e Classificação de Dados — Engenharia de Computação — UNIPAMPA.

**Autor:** Taylon Pinto de Oliveira.

## 1. Domínio do problema

O trabalho consiste em uma aplicação de consulta e autocompletar palavras em inglês. Quando o usuário conhece apenas o início de uma palavra, pode informar um prefixo e obter as palavras cadastradas que começam por ele. Também pode consultar se uma palavra completa pertence à base de vocabulário.

Por exemplo, ao informar `compu`, a aplicação sugere `computer`. A solução pode ser aplicada a sistemas de busca, editores de texto e ferramentas de consulta de vocabulário. Seu objetivo é demonstrar o emprego da estrutura Trie nessas operações, utilizando uma base local de palavras em inglês.

A Trie foi escolhida porque palavras com prefixos comuns compartilham os mesmos caminhos na árvore. Isso permite localizar o prefixo e explorar apenas a subárvore correspondente, sem pesquisar todas as palavras da base individualmente.

O programa não realiza tradução, correção ortográfica, classificação gramatical ou previsão de palavras por contexto. As sugestões são limitadas ao vocabulário carregado.

## 2. Requisitos

### Requisitos funcionais

| ID | Requisito implementado |
|---|---|
| RF01 | Carregar palavras em inglês de um arquivo TXT, uma por linha, inserindo-as na Trie. |
| RF02 | Consultar uma palavra completa e informar se está cadastrada na base (opção 01). |
| RF03 | Receber um prefixo e exibir todas as palavras cadastradas que começam por ele, numeradas e em ordem alfabética (opção 02). Informar quando não houver sugestões. |
| RF04 | Exibir informações da base: arquivo utilizado, quantidade de palavras distintas, estrutura, linguagem e ordem das sugestões (opção 03). |
| RF05 | Exibir o tempo de execução das operações de consulta exata e autocomplete, sem incluir a impressão dos resultados. |
| RF06 | Validar as entradas do usuário, retornar ao menu após cada operação e permitir encerrar o programa (opção 00). |

### Características e restrições da solução

- Implementação em Java puro, sem bibliotecas externas, com interface no terminal.
- Utilização da Trie de 256 vias, conforme o código de referência estudado na disciplina.
- Palavras e prefixos são convertidos para minúsculas; apenas sequências não vazias de letras a-z são aceitas após a normalização.
- Linhas vazias ou inválidas são ignoradas no carregamento. Duplicatas correspondem a uma única chave.
- A base é carregada em memória a partir do TXT; as consultas não modificam o arquivo.
- As cores ANSI podem ser desativadas para compatibilidade com outros terminais.

O valor Boolean `true` apenas marca uma palavra cadastrada. Uma palavra ausente da base não é necessariamente uma palavra incorreta em inglês.

## 3. Projeto da solução

### Organização da implementação

| Componente | Responsabilidade |
|---|---|
| `Main.java` | Carregamento do arquivo, normalização e validação das entradas, menu, chamadas à Trie e exibição dos resultados. |
| `TrieST.java` | Armazenamento das chaves, inserção, busca exata e busca por prefixo. |
| `Node` | Classe interna estática de `TrieST`, com um valor associado à chave e referências aos nós descendentes. |
| `palavras.txt` | Base de entrada, com uma palavra por linha. |

`Main` utiliza uma instância de `TrieST<Boolean>`; a Trie mantém a referência `root` para o nó raiz e cada `Node` possui um vetor `next` de 256 referências a possíveis filhos, inicialmente nulas. A classe `Main` não manipula diretamente os nós internos da Trie.

### Emprego da Trie

A Trie compartilha os prefixos das palavras. O método `keysWithPrefix` encontra o nó do prefixo com `get` e coleta as chaves descendentes com `collect`, na ordem dos caracteres. Não há varredura da lista original durante as consultas. A estrutura `Node` mantém `Object val` e `Node[] next` com 256 posições, conforme o código de aula.

### Diagrama de classes (UML)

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
        -int R$
        +put(String key, Value val) void
        +get(String key) Value
        +contains(String key) boolean
        +size() int
        +isEmpty() boolean
        +keys() Iterable
        +keysWithPrefix(String prefix) Iterable
        +delete(String key) void
        -get(Node x, String key, int d) Node
        -put(Node x, String key, Value val, int d) Node
        -delete(Node x, String key, int d) Node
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

### Fluxo de funcionamento

1. `Main.carregar()` lê o arquivo, normaliza cada linha, valida a palavra e chama `trie.put(palavra, true)`.
2. `put()` percorre os caracteres da chave recursivamente, criando nós apenas quando necessário. Ao final da palavra, armazena o valor e incrementa o contador se a chave ainda não existia.
3. Na consulta exata, `contains()` utiliza `get()` para localizar a chave. O resultado é verdadeiro somente quando existe um valor não nulo associado ao nó final.
4. No autocomplete, `keysWithPrefix()` localiza o nó do prefixo com a versão interna de `get()`. O método `collect()` visita a subárvore, acrescenta as chaves completas a uma fila e retorna as sugestões. A ordem crescente dos índices dos filhos produz a ordem alfabética para as letras a-z.
5. `Main` percorre as sugestões retornadas, numera e imprime os resultados. O menu permanece disponível até a escolha da saída.

As operações `delete()` e `keys()` permanecem na classe TrieST por fazerem parte da implementação de referência, mas não são opções do menu.

### Fluxograma da aplicação

```mermaid
flowchart TD
    A([Executar java Main]) --> B[Criar Trie vazia]
    B --> C[Ler arquivo TXT]
    C --> D{Carregamento válido?}
    D -->|Não| E[Exibir mensagem e encerrar]
    D -->|Sim| F[Trie preenchida em memória]
    F --> G[Exibir menu]
    G --> H{Opção}
    H -->|01| I[Normalizar e validar palavra]
    H -->|02| J[Normalizar e validar prefixo]
    H -->|03| K[Exibir informações]
    H -->|00 ou fim da entrada| L([Encerrar])
    H -->|Inválida| M[Exibir aviso]
    I -->|Válida| N[contains]
    J -->|Válido| O[keysWithPrefix]
    I -->|Inválida| M
    J -->|Inválido| M
    N --> P[Exibir resultado e tempo]
    O --> P
    P --> Q[Aguardar Enter]
    K --> Q
    M --> Q
    Q --> G
```

### Exemplo visual de compartilhamento de prefixos

```mermaid
flowchart TD
    R((raiz)) -->|c| C((c))
    C -->|a| A((a))
    A -->|r| CR((car))
    A -->|t| CT((cat))
    CR -->|d| CD((card))
    CR -->|e| CE((care))
    classDef terminal fill:#d6f0e2,stroke:#217346,color:#163d28
    class CR,CT,CD,CE terminal
```

Exemplo didático com quatro palavras. Os nós verdes têm valor associado (`true`); os demais têm `val = null`. As letras correspondem aos índices das referências no vetor `next` do nó pai, não a um atributo de caractere no próprio nó. O nó de `car` é terminal e possui filhos. A busca por `ca` localiza esse prefixo e coleta `car`, `card`, `care` e `cat` em profundidade, em ordem alfabética.

### Complexidade e limitações

Para uma chave de comprimento m, a busca exata e a inserção percorrem até m caracteres, com custo O(m) considerando o alfabeto fixo de 256 posições. A localização de um prefixo de comprimento p custa O(p); a coleta posterior depende do número de nós da subárvore visitada e do comprimento total das palavras retornadas. Cada nó possui 256 posições para referências, o que simplifica o acesso aos filhos, mas pode consumir memória mesmo quando poucos filhos existem.

## 4. Como executar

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

## 5. Exemplo

Escolha 2 e informe `compu`. O programa lista a palavra `computer`. Para mais sugestões, experimente `comp`. Na opção 1, `computer` está cadastrada, mas `compu` não está. A existência de um caminho na Trie não significa que o prefixo seja uma palavra cadastrada.

## 6. Base de palavras

`palavras.txt` contém **2662 palavras distintas**, extraídas do arquivo CambridgeWords.txt indicado no enunciado do TP3. A fonte pode ser consultada em https://drive.google.com/file/d/1tZSoUbVtjTV7ZdZAnnCvKy2TU3SSjg_n/view?usp=sharing.

O arquivo original contém palavras, classificações gramaticais, exemplos e expressões. Para manter o formato de uma palavra por linha, foram selecionadas entradas não indentadas cujo termo é formado apenas por letras A-Z, seguido imediatamente por uma classificação gramatical reconhecida. Variantes separadas por `/` foram separadas em palavras individuais. Os termos foram convertidos para minúsculas, ordenados e deduplicados. Expressões compostas, pontuação, exemplos e entradas de formato irregular ficaram de fora; portanto, a lista é um subconjunto da fonte, não uma transcrição integral nem um dicionário completo.

O preparo da base foi feito uma única vez, fora da aplicação. O carregamento utiliza o mesmo formato de entrada previsto inicialmente. A aplicação continua lendo o arquivo TXT diretamente em Java.

## 7. Referências

- Enunciado do TP3 de ACD e código `TrieST.java` disponibilizado pelo professor.
- SEDGEWICK, Robert; WAYNE, Kevin. Algorithms. 4th ed., 2011. Seção 5.2. https://algs4.cs.princeton.edu/52trie/TrieST.java.html

## 8. Demonstração individual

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

## 9. Validação da entrega

Em 10/12/2026, os arquivos `Main.java`, `TrieST.java` e `palavras.txt` foram conferidos com os respectivos hashes de conteúdo do GitHub e executados com OpenJDK 21, usando `java Main --sem-cor`. Resultados observados:

| Caso | Entrada | Resultado observado |
|---|---|---|
| Carregamento | `palavras.txt` | 2662 palavras distintas |
| Consulta positiva | `computer` | Palavra cadastrada |
| Consulta negativa | `compu` | Palavra não cadastrada |
| Autocomplete | `comp` | 11 sugestões em ordem alfabética |
| Prefixo inexistente | `xyz` | Nenhuma sugestão |
| Entrada inválida | `car123` | Rejeitada |
| Normalização | ` COMPUTER ` | Palavra cadastrada |
| Informações | Opção 03 | 2662 palavras, Trie de 256 vias |
| Saída | Opção 00 | Programa encerrado |

Os testes são verificações funcionais, não um benchmark comparativo. A medição pontual exibida pelo programa varia com a execução e o ambiente. O código Java foi mantido sem alterações nesta revisão de documentação.

## 10. Declaração de uso de IA

No TP3 — Autocompletar palavras com Trie, o ChatGPT foi utilizado como ferramenta de apoio à adaptação e revisão da implementação em Java, à organização da aplicação, à documentação e à preparação de verificações funcionais.

**Adaptações presentes na solução:** A solução adapta a Trie de referência ao domínio de autocomplete, mantém apenas as operações necessárias à aplicação e separa o menu, a validação das entradas e o carregamento do vocabulário da estrutura de dados.

**Fontes e evidências de verificação:** Enunciado do TP3, implementação de Trie fornecida pelo professor, referência de Sedgewick e Wayne indicada neste README, base CambridgeWords e casos de execução documentados na seção 9.

**Confirmação e responsabilidade:** declaração de uso de IA confirmada pelo autor em 11/12/2026. O autor assume a responsabilidade pela versão entregue, pela conferência do conteúdo e dos resultados e pela preparação para explicar e defender o trabalho, conforme o plano de ensino. As adaptações e evidências acima descrevem o projeto e as verificações registradas; não constituem afirmação de que todos os testes foram executados pessoalmente pelo autor.
