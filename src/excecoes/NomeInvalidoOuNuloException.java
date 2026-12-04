package excecoes;

public class NomeInvalidoOuNuloException extends ControleGastosException {
    public NomeInvalidoOuNuloException() {
        super("O nome não pode ser nulo e nem vazio.");
    }
    
}
