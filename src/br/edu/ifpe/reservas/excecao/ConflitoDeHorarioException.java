package br.edu.ifpe.reservas.excecao;

/** Lançada quando a nova reserva se sobrepõe a outra do mesmo ambiente. */
public class ConflitoDeHorarioException extends Exception {
    public ConflitoDeHorarioException(String mensagem) {
        super(mensagem);
    }
}
