package modelo;

/**
 * Representa o titular de uma conta financeira.
 */
public class Titular {

    private final String nome;

    public Titular(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do titular não pode ser nulo nem vazio.");
        }
        this.nome = nome.trim();
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}
