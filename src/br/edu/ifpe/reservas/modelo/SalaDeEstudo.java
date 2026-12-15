package br.edu.ifpe.reservas.modelo;

import java.time.Duration;
import java.time.LocalTime;

public class SalaDeEstudo extends Ambiente {

    public SalaDeEstudo(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }

    @Override
    public String tipo() {
        return "SalaDeEstudo";
    }

    @Override
    public Duration duracaoMaxima() {
        return Duration.ofHours(3);
    }

    @Override
    public LocalTime abertura() {
        return LocalTime.of(7, 0);
    }

    @Override
    public LocalTime fechamento() {
        return LocalTime.of(22, 0);
    }

    @Override
    public int antecedenciaMinimaDias() {
        return 0;
    }
}
