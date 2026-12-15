package br.edu.ifpe.reservas.excecao;

/** Lançada quando uma regra de negócio (horário, duração, data, código...) é violada. */
public class RegraDeReservaException extends Exception {
    public RegraDeReservaException(String mensagem) {
        super(mensagem);
    }
}
