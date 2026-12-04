package app;

import excecoes.ControleGastosException;
import java.util.Locale;
import modelo.Categoria;
import modelo.Despesa;
import modelo.Receita;
import servico.Conta;
import servico.Registravel;

public class Demonstracao {

    private static final double SALDO_ESPERADO = 2499.60;

    private final Registravel conta = new Conta("Maria Souza");

    public void executar() {
        parte1Insercoes();
        parte2AtualizacaoERemocao();
        parte3Excecoes();
        conferirSaldoFinal();
    }

    private void parte1Insercoes() {
        try {
            conta.inserir(new Receita("Empresa Alfa Ltda", "Salário mensal", 3500.00, Categoria.SALARIOS));
            conta.inserir(new Despesa ("Companhia de Energia", "Conta de luz", 180.50, Categoria.LUZ));
            conta.inserir(new Despesa("Supermercado Bom Preço", "Compras do mês", 650.00, Categoria.ALIMENTACAO));
            conta.inserir(new Receita("Joâo Silva (cliente", "Pagamento de serviço", 800.00, Categoria.HONORARIOS));
            conta.inserir(new Despesa("Operadora Conecta", "Telefone", 119.90, Categoria.COMUNICACOES));
        } catch (ControleGastosException e) {
            System.out.println("Erro ao inserir transação: " + e.getMessage());
            return;
        }
        System.out.println(conta.emitirExtrato());
        System.out.println("Saldo após as inserções: " + moeda(conta.consultarSaldo()));
    }

    private void parte2AtualizacaoERemocao() {
        try{
            conta.atualizar(3,700);
            System.out.println("Transação 3 atualizada. Saldo: " + moeda(conta.consultarSaldo()));

            conta.remover(4);
            System.out.println("Transação 4 removida. Saldo: " + moeda(conta.consultarSaldo()));
        }

        catch (ControleGastosException e) {
            System.out.println("Erro ao atualizar ou remover transação: " + e.getMessage());
            return;
        }

        System.out.println(conta.emitirExtrato());
    }

    private void parte3Excecoes() {
        try {
            conta.inserir(new Despesa("Concessionária Veloz", "Entrada do Carro", 5000.00, Categoria.TRANSPORTE));
        } catch (ControleGastosException e) {
            System.out.println("E1 -> " + e.getMessage());
        }

        try {
            conta.inserir(new Despesa("Padaria Pão Quente", "Pães e café", -50.00, Categoria.ALIMENTACAO));
        } catch (ControleGastosException e) {
            System.out.println("E2 -> " + e.getMessage());
        }

         try {
            conta.inserir(new Despesa("", "Compra", 20.00, Categoria.ALIMENTACAO));
         } catch (ControleGastosException e) {
            System.out.println("E3 -> " + e.getMessage());
         }

          try {
            conta.inserir(new Despesa("Farmácia Vida", "Medicamentos", 40.00, null));
        } catch (ControleGastosException e) {
            System.out.println("E4 -> " + e.getMessage());
        }  

         try {
            conta.inserir(new Receita("Empresa Alfa Ltda.", "Bônus", 100.00, Categoria.LUZ));
        } catch (ControleGastosException e) {
            System.out.println("E5 -> " + e.getMessage());
        }

        try {
            conta.remover(1);
        } catch (ControleGastosException e) {
            System.out.println("E6 -> " + e.getMessage());
        }

        try {
            conta.atualizar(2, 9000.00);
        } catch (ControleGastosException e) {
            System.out.println("E7 -> " + e.getMessage());
        }

        System.out.println(conta.emitirExtrato());
    }

        private void conferirSaldoFinal() {
            double saldo = conta.consultarSaldo();
            System.out.println("Saldo obtido:   " + moeda(saldo));
            System.out.println("Saldo esperado: " + moeda(SALDO_ESPERADO));
            
            if (Math.abs(saldo - SALDO_ESPERADO) < 0.005) {
                System.out.println("Resultado: CONFERE");
            } else {
                System.out.println("Resultado: DIVERGENTE");
            }
        }

        private String moeda(double valor) {
            return String.format("R$ %.2f", valor);
        }
}

