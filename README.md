# Controle de Gastos

Trabalho prático de Orientação a Objetos (FGA0158). É uma aplicação de console em Java 17+ para controle financeiro pessoal: registra receitas e despesas, classifica cada movimentação em uma categoria, mantém o saldo atualizado (nunca negativo) e emite extratos.

## O que cada pasta guarda

Cada pasta dentro de `src/` é um pacote Java, e o nome da pasta corresponde à declaração `package` no topo de cada arquivo (por exemplo, `package modelo;`).

- **`modelo`**: guarda os dados das movimentações financeiras. Aqui ficam a classe abstrata `Transacao` (base de toda movimentação, com ID sequencial automático), as subclasses `Receita` e `Despesa` (que herdam de `Transacao`) e o enum `Categoria` (lista fixa de categorias de receita e despesa). Essa camada descreve apenas os dados e seu efeito no saldo, sem regras de validação.
- **`excecoes`**: guarda as exceções verificadas do sistema. Aqui ficam `ControleGastosException` (classe-mãe) e suas quatro subclasses: `ValorInvalidoException`, `NomeInvalidoOuNuloException`, `CategoriaNaoDefinidaException` e `SaldoInsuficienteException`.
- **`servico`**: guarda as regras de negócio e o armazenamento. Aqui ficam a interface `Registravel` (contrato das operações da conta), a classe `Conta` (controla o saldo, valida e executa as operações) e a classe genérica `Repositorio<T extends Transacao>`, responsável por guardar e buscar as transações.
- **`app`**: guarda a execução e a interação com o usuário. Aqui ficam a classe `Main` (ponto de entrada), a classe `Demonstracao` (roteiro automático com os casos de teste do enunciado) e a classe `Menu` (interface interativa no console).
- **`docs`**: guarda a documentação da entrega: o diagrama de classes UML, o relatório em PDF e o roteiro de testes.

## Como o projeto funciona

### 1. Inicialização e modos de uso
Ao executar o programa pela `Main`, o usuário escolhe entre duas opções:
- **Demonstração (`Demonstracao`)**: executa automaticamente o roteiro obrigatório de movimentações (inserções, atualização de valor, remoção e emissão de extratos) e provoca os cenários de erro esperados para comprovar que as exceções são capturadas sem alterar o saldo da conta.
- **Menu interativo (`Menu`)**: permite operar o sistema pelo teclado em tempo real — registrar receitas e despesas, atualizar o valor de uma transação pelo ID, remover transações, consultar o saldo atual e gerar extratos (completo, filtrado por categoria ou filtrado por período).

### 2. Criação e efeito das transações
Toda movimentação nasce como uma `Receita` ou `Despesa` (ambas filhas de `Transacao`), recebendo um ID único gerado automaticamente por um contador estático que nunca é reaproveitado. Cada subclasse define seu próprio impacto financeiro por meio do método `efeitoNoSaldo()`:
- `Receita` retorna o valor positivo (`+valor`), somando ao saldo.
- `Despesa` retorna o valor negativo (`-valor`), subtraindo do saldo.

### 3. Validação e consistência da conta
Toda operação passa pela `Conta` (que implementa `Registravel` e armazena os registros em um `Repositorio<Transacao>`). Antes de modificar o repositório ou o saldo, a `Conta` executa as verificações nesta ordem:
1. **Nome e descrição**: não podem ser nulos, vazios ou conter apenas espaços (`NomeInvalidoOuNuloException`).
2. **Categoria**: precisa estar definida e ser compatível com o tipo da transação — receitas aceitam apenas categorias de receita, e despesas apenas categorias de despesa (`CategoriaNaoDefinidaException`).
3. **Valor**: deve ser maior que zero (`ValorInvalidoException`).
4. **Saldo**: nenhuma operação (inserir despesa, atualizar valor ou remover receita) pode deixar o saldo negativo (`SaldoInsuficienteException`).

Se qualquer validação falhar — ou se um ID informado para atualização/remoção não existir (`ControleGastosException`) — a exceção é lançada para a camada `app` exibir a mensagem ao usuário, mantendo a conta exatamente no estado anterior.

### 4. Extratos
A emissão de extrato utiliza sobrecarga de métodos na `Conta` para atender diferentes consultas:
- `emitirExtrato()`: lista todas as transações registradas em ordem, o saldo acumulado e o saldo final.
- `extrato(Categoria)`: filtra e exibe apenas as movimentações da categoria informada.
- `extrato(LocalDate de, LocalDate ate)`: filtra e exibe as movimentações dentro do intervalo de datas informado.

### 5. Compilação e Execução

**Eclipse**
1. Abra *File > New > JavaProject*, desmarque *Use default location* e aponte para a pasta raiz do projeto
2. Confirme que a pasta *src* aparece como pasta de código-fonte e que o JRE é Java 17 ou superior.
3. Clique com o botão direito em *Main.java* (pacote app) e escolha *Run As > Java Application*.

**VSCode**
1. Instale a extensão *Extension Pack for Java*.
2. Vá em *File > Open Folder* e abra a pasta raiz do projeto.
3. Abra *src/app/Main.java* e clique em Run acima do método main.

**IntelliJ**
1. Vá em *File > Open* e selecione a pasta raiz do projeto (a que contém src/).
2. Clique com o botão direito na pasta src, escolha *Mark Directory as > Sources Root*.
3. Em *File > Project Structure > Project*, defina o SDK como Java 17 ou superior.
4. Abra *src/app/Main.java* e clique no ícone verde ao lado de *public static void main* (ou use Run > Run 'Main').
