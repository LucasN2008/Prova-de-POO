package br.edu.ifpe.reservas.modelo;

/** Validações de texto compartilhadas pelas classes do modelo. */
final class Validacao {

    private Validacao() {
    }

    /** Devolve o texto sem espaços nas pontas; recusa vazio e o caractere ';' (usado no CSV). */
    static String texto(String rotulo, String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(rotulo + " é obrigatório(a).");
        }
        if (valor.contains(";")) {
            throw new IllegalArgumentException(rotulo + " não pode conter o caractere ';'.");
        }
        return valor.trim();
    }
}
