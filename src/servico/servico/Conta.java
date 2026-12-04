package servico;

import excecoes.CategoriaNaoDefinidaException;
import excecoes.ControleGastosException;
import excecoes.NomeInvalidoOuNuloException;
import excecoes.SaldoInsuficienteException;
import excecoes.ValorInvalidoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Categoria;
import modelo.Despesa;
import modelo.Receita;
import modelo.Transacao;

/**
 * Gerencia o saldo e as transações financeiras registradas na conta.
 */
public class Conta implements Registravel {

    private final Repositorio<Transacao> transacoes;
    private double saldo;

    public Conta() {
        this.transacoes = new Repositorio<>();
        this.saldo = 0.0;
    }

    @Override
    public void inserir(Transacao transacao) throws ControleGastosException {
        validar(transacao);
        verificarSaldoDisponivel(saldo, transacao.efeitoNoSaldo(), transacao.getValor());

        transacoes.guardar(transacao);
        saldo += transacao.efeitoNoSaldo();
    }

    @Override
    public void atualizar(int id, double novoValor) throws ControleGastosException {
        validarValor(novoValor);
        Transacao atual = buscarTransacaoOuFalhar(id);

        double valorAnterior = atual.getValor();
        double efeitoAnterior = atual.efeitoNoSaldo();
        double saldoSemAtual = saldo - efeitoAnterior;

        atual.setValor(novoValor);
        double novoEfeito = atual.efeitoNoSaldo();
        double novoSaldo = saldoSemAtual + novoEfeito;

        if (novoSaldo < 0) {
            atual.setValor(valorAnterior);
            double valorNecessario = (atual instanceof Despesa) ? novoValor : Math.max(0.0, -saldoSemAtual);
            throw new SaldoInsuficienteException(saldo, valorNecessario);
        }

        saldo = novoSaldo;
    }

    /**
     * Substitui uma transação existente por uma nova instância validada.
     */
    public void atualizar(int id, Transacao nova) throws ControleGastosException {
        validar(nova);
        Transacao atual = buscarTransacaoOuFalhar(id);

        double saldoSemAtual = saldo - atual.efeitoNoSaldo();
        verificarSaldoDisponivel(saldoSemAtual, nova.efeitoNoSaldo(), nova.getValor());

        nova.setId(id);
        transacoes.substituir(id, nova);
        saldo = saldoSemAtual + nova.efeitoNoSaldo();
    }

    @Override
    public void remover(int id) throws ControleGastosException {
        Transacao atual = buscarTransacaoOuFalhar(id);
        double novoSaldo = saldo - atual.efeitoNoSaldo();

        if (novoSaldo < 0) {
            throw new SaldoInsuficienteException(saldo, Math.abs(novoSaldo));
        }

        transacoes.remover(id);
        saldo = novoSaldo;
    }

    @Override
    public double consultarSaldo() {
        return saldo;
    }

    @Override
    public String emitirExtrato() {
        return formatarExtrato(transacoes.listar(), "Extrato completo");
    }

    /**
     * Emite o extrato filtrado por uma categoria específica.
     */
    public String emitirExtrato(Categoria categoria) throws CategoriaNaoDefinidaException {
        if (categoria == null) {
            throw new CategoriaNaoDefinidaException("A categoria do filtro não foi definida.");
        }

        List<Transacao> filtradas = new ArrayList<>();
        for (Transacao t : transacoes.listar()) {
            if (t.getCategoria() == categoria) {
                filtradas.add(t);
            }
        }
        return formatarExtrato(filtradas, "Extrato - Categoria: " + categoria);
    }

    /**
     * Emite o extrato filtrado pelo período inclusivo entre {@code inicio} e {@code fim}.
     */
    public String emitirExtrato(LocalDate inicio, LocalDate fim) throws ControleGastosException {
        if (inicio == null || fim == null) {
            throw new ControleGastosException("As datas inicial e final devem ser informadas.");
        }
        if (fim.isBefore(inicio)) {
            throw new ControleGastosException("A data final não pode ser anterior à data inicial.");
        }

        List<Transacao> filtradas = new ArrayList<>();
        for (Transacao t : transacoes.listar()) {
            LocalDate data = t.getData();
            if (data != null && !data.isBefore(inicio) && !data.isAfter(fim)) {
                filtradas.add(t);
            }
        }
        return formatarExtrato(filtradas, "Extrato - Período: " + inicio + " a " + fim);
    }

    private void validar(Transacao t) throws ControleGastosException {
        if (t == null) {
            throw new ControleGastosException("A transação não pode ser nula.");
        }
        if (t.getNome() == null || t.getNome().trim().isEmpty()) {
            throw new NomeInvalidoOuNuloException("O nome não pode ser nulo nem vazio.");
        }
        if (t.getDescricao() == null || t.getDescricao().trim().isEmpty()) {
            throw new NomeInvalidoOuNuloException("A descrição não pode ser nula nem vazia.");
        }

        validarValor(t.getValor());

        Categoria categoria = t.getCategoria();
        if (categoria == null) {
            throw new CategoriaNaoDefinidaException();
        }
        if (t instanceof Receita && !categoria.ehReceita()) {
            throw new CategoriaNaoDefinidaException(
                "Categoria '" + categoria + "' é incompatível com uma receita."
            );
        }
        if (t instanceof Despesa && !categoria.ehDespesa()) {
            throw new CategoriaNaoDefinidaException(
                "Categoria '" + categoria + "' é incompatível com uma despesa."
            );
        }
    }

    private void validarValor(double valor) throws ValorInvalidoException {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0) {
            throw new ValorInvalidoException(valor);
        }
    }

    private void verificarSaldoDisponivel(double saldoBase, double efeito, double valorTransacao)
            throws SaldoInsuficienteException {
        if (saldoBase + efeito < 0) {
            throw new SaldoInsuficienteException(saldoBase, valorTransacao);
        }
    }

    private Transacao buscarTransacaoOuFalhar(int id) throws ControleGastosException {
        return transacoes.buscarPorId(id)
            .orElseThrow(() -> new ControleGastosException("Transação com ID " + id + " não encontrada."));
    }

    private String formatarExtrato(List<Transacao> lista, String titulo) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(titulo).append(" ===\n");
        if (lista.isEmpty()) {
            sb.append("Nenhuma transação registrada.\n");
        } else {
            for (Transacao t : lista) {
                sb.append(t.linhaExtrato()).append('\n');
            }
        }
        sb.append(String.format("Saldo atual: R$ %.2f", saldo));
        return sb.toString();
    }
}
