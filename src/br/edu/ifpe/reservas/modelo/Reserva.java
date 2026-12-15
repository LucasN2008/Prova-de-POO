package br.edu.ifpe.reservas.modelo;

import br.edu.ifpe.reservas.excecao.RegraDeReservaException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/** Uma reserva de um ambiente, com LocalDate e LocalTime. */
public class Reserva implements Exportavel {

    private final int numero;
    private final Ambiente ambiente;
    private final String solicitante;
    private final LocalDate data;
    private final LocalTime inicio;
    private final LocalTime fim;
    private final String finalidade;

    public Reserva(int numero, Ambiente ambiente, String solicitante, LocalDate data,
                   LocalTime inicio, LocalTime fim, String finalidade) throws RegraDeReservaException {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número da reserva deve ser positivo.");
        }
        if (ambiente == null || data == null || inicio == null || fim == null) {
            throw new IllegalArgumentException("Ambiente, data e horários são obrigatórios.");
        }
        this.numero = numero;
        this.ambiente = ambiente;
        this.solicitante = Validacao.texto("Solicitante", solicitante);
        this.finalidade = Validacao.texto("Finalidade", finalidade);
        this.data = data;
        if (!fim.isAfter(inicio)) {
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

    public LocalDate getData() {
        return data;
    }

    public LocalTime getInicio() {
        return inicio;
    }

    public LocalTime getFim() {
        return fim;
    }

    public String getFinalidade() {
        return finalidade;
    }

    public Duration duracao() {
        return Duration.between(inicio, fim);
    }

    /** Mesmo ambiente, mesmo dia e intervalos que se sobrepõem (encostar não é conflito). */
    public boolean conflitaCom(Reserva outra) {
        return ambiente.getCodigo().equals(outra.ambiente.getCodigo())
                && data.equals(outra.data)
                && inicio.isBefore(outra.fim)
                && outra.inicio.isBefore(fim);
    }

    /** CSV com datas e horas no padrão ISO (2026-11-12;14:00). */
    @Override
    public String paraCsv() {
        return String.join(";", String.valueOf(numero), ambiente.getCodigo(), solicitante,
                data.toString(), inicio.toString(), fim.toString(), finalidade);
    }

    @Override
    public String toString() {
        return String.format("#%d %s | %s %s-%s | %s | %s", numero, ambiente.getNome(),
                data.format(Formatos.DATA), inicio.format(Formatos.HORA), fim.format(Formatos.HORA),
                solicitante, finalidade);
    }
}
