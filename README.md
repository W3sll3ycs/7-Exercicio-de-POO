# Exceções, try-with-resources e multi-catch em Java

## 1. Hierarquia das exceções

Todas as exceções e erros em Java descendem de `Throwable`:

```
Object
 └── Throwable
       ├── Error                      (problemas graves da JVM)
       │     ├── OutOfMemoryError
       │     ├── StackOverflowError
       │     └── ...
       └── Exception                  (problemas que o programa pode tratar)
             ├── IOException          ← verificada (checked)
             ├── SQLException         ← verificada (checked)
             ├── ... outras verificadas
             └── RuntimeException     ← não verificada (unchecked)
                   ├── NullPointerException
                   ├── IllegalArgumentException
                   │     └── NumberFormatException
                   ├── ArithmeticException
                   ├── ArrayIndexOutOfBoundsException
                   └── ClassCastException
```

### Diferença entre `Throwable`, `Exception`, `RuntimeException` e `Error`

| Classe | O que representa | Verificada pelo compilador? | Deve ser tratada? |
|---|---|---|---|
| **`Throwable`** | Raiz da hierarquia. Só objetos `Throwable` podem ser lançados com `throw` ou capturados com `catch`. | Sim (ela e suas subclasses, exceto as duas abaixo) | Raramente se captura diretamente |
| **`Exception`** | Condições anormais que uma aplicação razoável pode querer tratar (arquivo inexistente, falha de rede, dados inválidos). | **Sim** (*checked*), exceto `RuntimeException` e subclasses | Sim: com `try/catch` ou declarando `throws` |
| **`RuntimeException`** | Subclasse de `Exception` para erros de **lógica de programação** (referência nula, índice inválido, argumento ilegal). | **Não** (*unchecked*) | Opcional; o ideal é corrigir o código ou validar antes |
| **`Error`** | Falhas graves da JVM ou do ambiente, fora do controle do programa (falta de memória, estouro de pilha). | **Não** (*unchecked*) | Em geral **não**: não há o que o programa faça para se recuperar |

### Exceções verificadas × não verificadas

- **Verificadas (*checked*):** `Exception` e suas subclasses, **exceto** `RuntimeException`. O compilador **obriga** a tratar ou declarar com `throws`.
- **Não verificadas (*unchecked*):** `RuntimeException`, `Error` e suas subclasses. O compilador **não obriga** a tratar.

```java
// Verificada: o compilador exige tratamento
public void ler() throws IOException {
    new FileReader("arquivo.txt");
}

// Não verificada: compila sem declarar nada
public int dividir(int a, int b) {
    return a / b;   // pode lançar ArithmeticException
}
```

---

## 2. try-with-resources

É uma forma do `try` (Java 7) em que os **recursos** são declarados entre parênteses e **fechados automaticamente** ao final do bloco, mesmo se ocorrer uma exceção. Ele substitui o padrão `try/finally` com `close()` manual.

```java
// Antes: try/finally, verboso e propenso a erros
BufferedReader br = null;
try {
    br = new BufferedReader(new FileReader("dados.txt"));
    System.out.println(br.readLine());
} finally {
    if (br != null) {
        br.close();   // ainda pode lançar exceção e mascarar a original
    }
}

// Agora: try-with-resources
try (BufferedReader br = new BufferedReader(new FileReader("dados.txt"))) {
    System.out.println(br.readLine());
} catch (IOException e) {
    System.out.println("Erro: " + e.getMessage());
}   // br.close() é chamado automaticamente aqui
```

### Quando usar

Sempre que trabalhar com um recurso que **precisa ser fechado** para liberar memória, arquivos, conexões ou outros recursos do sistema:

- leitura e escrita de arquivos (`FileReader`, `BufferedWriter`, `InputStream`...);
- conexões, `Statement` e `ResultSet` de banco de dados (JDBC);
- sockets e conexões de rede;
- `Scanner` sobre um arquivo.

### Como funciona

- **Fechamento em ordem inversa:** com vários recursos (separados por `;`), o último declarado é o primeiro a ser fechado.
- **Fecha sempre:** o `close()` é chamado mesmo com exceção no bloco.
- **Exceções suprimidas:** se o bloco lançar uma exceção e o `close()` também, a do bloco é a principal. A do `close()` fica anexada e pode ser lida com `getSuppressed()`. Com `finally`, a exceção do `close()` poderia **sobrescrever** a original.
- **Java 9 ou superior:** é possível usar uma variável já declarada, desde que seja *final* ou *efetivamente final*: `try (reader) { ... }`.

```java
try (FileReader fr = new FileReader("a.txt");
     BufferedReader br = new BufferedReader(fr)) {
    // usa br
}   // fecha primeiro o br, depois o fr
```

### Interfaces compatíveis

O recurso exige que o tipo declarado implemente **`AutoCloseable`**:

| Interface | Pacote | Observação |
|---|---|---|
| **`AutoCloseable`** | `java.lang` | Interface base, com `void close() throws Exception` |
| **`Closeable`** | `java.io` | Estende `AutoCloseable`, com `void close() throws IOException` (usada em I/O) |

Exemplos de classes compatíveis: `InputStream`, `OutputStream`, `Reader`, `Writer`, `BufferedReader`, `Scanner`, `Socket`, `Connection`, `Statement` e `ResultSet` (JDBC) e os `Stream`s do Java 8.

Você também pode criar o seu próprio recurso:

```java
class Conexao implements AutoCloseable {
    @Override
    public void close() {
        System.out.println("Conexão fechada.");
    }
}

try (Conexao c = new Conexao()) {
    System.out.println("Usando a conexão...");
}   // imprime "Conexão fechada." automaticamente
```

**Cuidado com o `Scanner(System.in)`:** fechá-lo também fecha `System.in`, e depois não é mais possível ler do teclado no mesmo programa.

---

## 3. Multi-catch (Java 7)

O **multi-catch** permite capturar **vários tipos de exceção em um único `catch`**, separados pelo operador `|`, quando o tratamento é o mesmo. Isso evita código repetido.

```java
// Antes: três catches com o mesmo corpo
try {
    processar();
} catch (NumberFormatException e) {
    System.out.println("Erro: " + e.getMessage());
} catch (ArithmeticException e) {
    System.out.println("Erro: " + e.getMessage());
} catch (NullPointerException e) {
    System.out.println("Erro: " + e.getMessage());
}

// Agora: multi-catch
try {
    processar();
} catch (NumberFormatException | ArithmeticException | NullPointerException e) {
    System.out.println("Erro: " + e.getMessage());
}
```

### Principais cuidados

**1. Os tipos não podem ter relação de herança entre si (o principal cuidado).**
Se um tipo for subclasse de outro na mesma lista, o código **não compila**, porque a subclasse já está coberta pela superclasse:

```java
// ERRO DE COMPILAÇÃO: FileNotFoundException é subclasse de IOException
try {
    ler();
} catch (FileNotFoundException | IOException e) {
    ...
}
// Alternatives in a multi-catch statement cannot be related by subclassing
```

A correção é manter só a superclasse (`catch (IOException e)`) ou usar `catch` separados, com a subclasse **primeiro**.

**2. A variável do `catch` é implicitamente `final`.**
Não dá para reatribuir `e` dentro do bloco.

**3. O tipo de `e` é o supertipo comum das alternativas.**
Só é possível chamar métodos disponíveis nesse tipo comum. Para acessar algo específico de uma das exceções, é preciso usar `instanceof`.

```java
catch (NumberFormatException | ArithmeticException e) {
    // e só "enxerga" os métodos de RuntimeException/Throwable
    if (e instanceof ArithmeticException) {
        // tratamento específico
    }
}
```

**4. Use só quando o tratamento for realmente igual.**
Se cada exceção pede uma resposta diferente, mantenha `catch` separados.

---
