package br.edu.ifpe.reservas.modelo;

import java.time.Duration;
import java.time.LocalTime;

public class SalaDeReuniao extends Ambiente {

    public SalaDeReuniao(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }

    @Override
    public String tipo() {
        return "SalaDeReuniao";
    }

    @Override
    public Duration duracaoMaxima() {
        return Duration.ofHours(4);
    }

    @Override
    public LocalTime abertura() {
        return LocalTime.of(9, 0);
    }

    @Override
    public LocalTime fechamento() {
        return LocalTime.of(18, 0);
    }

    @Override
    public int antecedenciaMinimaDias() {
        return 2;
    }
}
