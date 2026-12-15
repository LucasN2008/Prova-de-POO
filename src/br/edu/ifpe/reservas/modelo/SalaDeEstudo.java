package br.edu.ifpe.reservas.modelo;

public class SalaDeEstudo extends Ambiente {

    public SalaDeEstudo(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }

    @Override
    public String tipo() {
        return "SalaDeEstudo";
    }

    @Override
    public int duracaoMaximaMinutos() {
        return 180; // 3 horas
    }

    @Override
    public int aberturaMinutos() {
        return 420; // 07:00
    }

    @Override
    public int fechamentoMinutos() {
        return 1320; // 22:00
    }
}
