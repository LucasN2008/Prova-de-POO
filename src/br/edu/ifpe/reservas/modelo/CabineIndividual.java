package br.edu.ifpe.reservas.modelo;

public class CabineIndividual extends Ambiente {

    public CabineIndividual(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }

    @Override
    public String tipo() {
        return "CabineIndividual";
    }

    @Override
    public int duracaoMaximaMinutos() {
        return 120; // 2 horas
    }

    @Override
    public int aberturaMinutos() {
        return 480; // 08:00
    }

    @Override
    public int fechamentoMinutos() {
        return 1200; // 20:00
    }
}
