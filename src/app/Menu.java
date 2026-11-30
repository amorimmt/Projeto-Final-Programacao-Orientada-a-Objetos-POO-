package app;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import modelo.Categoria;
import modelo.Despesa;
import modelo.Receita;

public class Menu {

    private static final boolean USAR_CORES = true;

    private static final String RESET = "\u001B[0m";
    private static final String NEGRITO = "\u001B[1m";
    private static final String VERMELHO = "\u001B[31m";
    private static final String VERDE = "\u001B[32m";
    private static final String AMARELO = "\u001B[33m";

    private static final int LARGURA = 34; // largura interna da moldura

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Scanner teclado = new Scanner(System.in);

    // private final Conta conta;
    // public Menu(Conta conta) { this.conta = conta; }

    public void executar() {
        int opcao;
        do {
            limparTela();
            exibirMenu();
            opcao = lerInteiro("Escolha uma opção: ");
            limparTela();
            tratarOpcao(opcao);
            if (opcao != 0) {
                aguardarEnter();
            }
        } while (opcao != 0);
        System.out.println(cor(VERDE, "Até logo!"));
    }

    private void exibirMenu() {
        System.out.println(borda('╔', '═', '╗'));
        System.out.println(caixa(centralizar("CONTROLE DE GASTOS"), NEGRITO));
        System.out.println(borda('╠', '═', '╣'));
        System.out.println(caixa(" 1 - Registrar receita", VERDE));
        System.out.println(caixa(" 2 - Registrar despesa", VERMELHO));
        System.out.println(caixa(" 3 - Atualizar valor", ""));
        System.out.println(caixa(" 4 - Remover", ""));
        System.out.println(caixa(" 5 - Extrato completo", ""));
        System.out.println(caixa(" 6 - Extrato por categoria", ""));
        System.out.println(caixa(" 7 - Extrato por período", ""));
        System.out.println(caixa(" 8 - Saldo", ""));
        System.out.println(borda('╟', '─', '╢'));
        System.out.println(caixa(" 0 - Sair", AMARELO));
        System.out.println(borda('╚', '═', '╝'));
    }

    private void tratarOpcao(int opcao) {
        switch (opcao) {
            case 1:
                registrarReceita();
                break;
            case 2:
                registrarDespesa();
                break;
            case 3:
                atualizarValor();
                break;
            case 4:
                remover();
                break;
            case 5:
                extratoCompleto();
                break;
            case 6:
                extratoPorCategoria();
                break;
            case 7:
                extratoPorPeriodo();
                break;
            case 8:
                mostrarSaldo();
                break;
            case 0:
                break;
            default:
                erro("Opção inválida. Tente novamente.");
        }
    }

    private void registrarReceita() {
        titulo("Registrar receita");
        String nome = lerTexto("Nome: ");
        String descricao = lerTexto("Descrição: ");
        double valor = lerValor("Valor (R$): ");
        Categoria categoria = escolherCategoria(Categoria.listarReceitas());

        Receita receita = new Receita(nome, descricao, valor, categoria);

        // TODO (Conta): conta.inserir(receita);
        pendente("Receita criada: " + receita);
    }

    private void registrarDespesa() {
        titulo("Registrar despesa");
        String nome = lerTexto("Nome: ");
        String descricao = lerTexto("Descrição: ");
        double valor = lerValor("Valor (R$): ");
        Categoria categoria = escolherCategoria(Categoria.listarDespesas());

        Despesa despesa = new Despesa(nome, descricao, valor, categoria);

        // TODO (Conta): conta.inserir(despesa);
        pendente("Despesa criada: " + despesa);
    }

    private void atualizarValor() {
        titulo("Atualizar valor");
        int id = lerInteiro("ID da transação: ");
        double novoValor = lerValor("Novo valor (R$): ");

        // TODO (Conta): conta.atualizar(id, novoValor);
        pendente("Atualizar ID " + id + " para R$ " + novoValor);
    }

    private void remover() {
        titulo("Remover");
        int id = lerInteiro("ID da transação: ");

        // TODO (Conta): conta.remover(id);
        pendente("Remover ID " + id);
    }

    private void extratoCompleto() {
        titulo("Extrato completo");

        // TODO (Conta): System.out.println(conta.emitirExtrato());
        pendente("Extrato completo");
    }

    private void extratoPorCategoria() {
        titulo("Extrato por categoria");
        Categoria categoria = escolherCategoria(escolherTipo());

        // TODO (Conta): System.out.println(conta.emitirExtrato(categoria));
        pendente("Extrato da categoria " + categoria);
    }

    private void extratoPorPeriodo() {
        titulo("Extrato por período");
        LocalDate inicio = lerData("Data inicial (dd/MM/aaaa): ");
        LocalDate fim = lerData("Data final (dd/MM/aaaa): ");

        while (fim.isBefore(inicio)) {
            erro("A data final não pode ser anterior à inicial.");
            fim = lerData("Data final (dd/MM/aaaa): ");
        }

        // TODO (Conta): System.out.println(conta.emitirExtrato(inicio, fim));
        pendente("Extrato de " + inicio.format(FORMATO_DATA) + " a " + fim.format(FORMATO_DATA));
    }

    private void mostrarSaldo() {
        titulo("Saldo");

        // TODO (Conta): System.out.println("Saldo atual: R$ " + conta.consultarSaldo());
        pendente("Saldo");
    }

    private List<Categoria> escolherTipo() {
        while (true) {
            System.out.println(cor(VERDE, "1 - Receitas"));
            System.out.println(cor(VERMELHO, "2 - Despesas"));
            int tipo = lerInteiro("Tipo: ");
            if (tipo == 1) {
                return Categoria.listarReceitas();
            }
            if (tipo == 2) {
                return Categoria.listarDespesas();
            }
            erro("Tipo inválido.");
        }
    }

    private Categoria escolherCategoria(List<Categoria> categorias) {
        while (true) {
            System.out.println(cor(NEGRITO, "Categorias:"));
            for (int i = 0; i < categorias.size(); i++) {
                System.out.println("  " + String.valueOf(i + 1) + " - " + categorias.get(i));
            }
            int escolha = lerInteiro("Categoria: ");
            if (escolha >= 1 && escolha <= categorias.size()) {
                return categorias.get(escolha - 1);
            }
            erro("Categoria inválida.");
        }
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return teclado.nextLine().trim();
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            String entrada = lerTexto(mensagem);
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                erro("Número inteiro inválido. Tente novamente.");
            }
        }
    }

    private double lerValor(String mensagem) {
        while (true) {
            String entrada = lerTexto(mensagem).replace(',', '.');
            try {
                double valor = Double.parseDouble(entrada);
                if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                    throw new NumberFormatException();
                }
                return valor;
            } catch (NumberFormatException e) {
                erro("Valor inválido. Exemplo: 1500,75");
            }
        }
    }

    private LocalDate lerData(String mensagem) {
        while (true) {
            String entrada = lerTexto(mensagem);
            try {
                return LocalDate.parse(entrada, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                erro("Data inválida. Use o formato dd/MM/aaaa.");
            }
        }
    }

    // Dar uma olhada depois (instável)
    private void limparTela() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

    private void aguardarEnter() {
        System.out.print("\nPressione ENTER para voltar ao menu...");
        teclado.nextLine();
    }

    private void titulo(String texto) {
        System.out.println(cor(NEGRITO, "══ " + texto + " ══"));
        System.out.println();
    }

    private void erro(String mensagem) {
        System.out.println(cor(VERMELHO, "✖ " + mensagem));
    }

    private void pendente(String detalhe) {
        System.out.println(cor(AMARELO, "⚠ [pendente: integrar com Conta] " + detalhe));
    }

    private String cor(String codigo, String texto) {
        if (!USAR_CORES || codigo.isEmpty()) {
            return texto;
        }
        return codigo + texto + RESET;
    }

    private String repetir(char c, int vezes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vezes; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    private String borda(char esquerda, char meio, char direita) {
        return esquerda + repetir(meio, LARGURA) + direita;
    }

    private String caixa(String texto, String codigoCor) {
        String preenchido = String.format("%-" + LARGURA + "s", texto);
        return "║" + cor(codigoCor, preenchido) + "║";
    }

    private String centralizar(String texto) {
        int espacos = (LARGURA - texto.length()) / 2;
        return repetir(' ', Math.max(espacos, 0)) + texto;
    }

    public static void main(String[] args) {
        new Menu().executar();
    }
}
