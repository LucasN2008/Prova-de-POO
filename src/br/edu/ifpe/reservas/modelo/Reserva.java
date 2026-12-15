package br.edu.ifpe.reservas.modelo;

import br.edu.ifpe.reservas.excecao.RegraDeReservaException;

/** Uma reserva de um ambiente. Data como texto e horários em minutos desde a meia-noite. */
public class Reserva implements Exportavel {

    private final int numero;
    private final Ambiente ambiente;
    private final String solicitante;
    private final String data;
    private final int inicio;
    private final int fim;
    private final String finalidade;

    public Reserva(int numero, Ambiente ambiente, String solicitante, String data,
                   int inicio, int fim, String finalidade) throws RegraDeReservaException {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número da reserva deve ser positivo.");
        }
        if (ambiente == null) {
            throw new IllegalArgumentException("A reserva precisa de um ambiente.");
        }
        this.numero = numero;
        this.ambiente = ambiente;
        this.solicitante = Validacao.texto("Solicitante", solicitante);
        this.finalidade = Validacao.texto("Finalidade", finalidade);
        this.data = Tempo.normalizarData(data);
        if (fim <= inicio) {
            throw new RegraDeReservaException("O horário de fim deve ser depois do início.");
        }
        this.inicio = inicio;
        this.fim = fim;
    }

    public int getNumero() {
        return numero;
    }

    public Ambiente getAmbiente() {
        return ambiente;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public String getData() {
        return data;
    }

    public int getInicio() {
        return inicio;
    }

    public int getFim() {
        return fim;
    }

    public String getFinalidade() {
        return finalidade;
    }

    public int duracaoMinutos() {
        return fim - inicio;
    }

    /** Mesmo ambiente, mesmo dia e intervalos que se sobrepõem (encostar não é conflito). */
    public boolean conflitaCom(Reserva outra) {
        return ambiente.getCodigo().equals(outra.ambiente.getCodigo())
                && data.equals(outra.data)
                && inicio < outra.fim
                && outra.inicio < fim;
    }

    @Override
    public String paraCsv() {
        return String.join(";", String.valueOf(numero), ambiente.getCodigo(), solicitante, data,
                Tempo.minutosParaTexto(inicio), Tempo.minutosParaTexto(fim), finalidade);
    }

    @Override
    public String toString() {
        return String.format("#%d %s | %s %s-%s | %s | %s", numero, ambiente.getNome(), data,
                Tempo.minutosParaTexto(inicio), Tempo.minutosParaTexto(fim), solicitante, finalidade);
    }
}
