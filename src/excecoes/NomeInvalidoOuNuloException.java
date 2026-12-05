package excecoes;

public class NomeInvalidoOuNuloException extends ControleGastosException {

    public NomeInvalidoOuNuloException() {
        super("O nome ou descrição não pode ser nulo nem vazio.");
    }

    public NomeInvalidoOuNuloException(String mensagem) {
        super(mensagem);
    }
}
