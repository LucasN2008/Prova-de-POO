package br.edu.ifpe.reservas.modelo;

public class SalaDeReuniao extends Ambiente {

    public SalaDeReuniao(String codigo, String nome, int capacidade) {
        super(codigo, nome, capacidade);
    }

    @Override
    public String tipo() {
        return "SalaDeReuniao";
    }

    @Override
    public int duracaoMaximaMinutos() {
        return 240; // 4 horas
    }

    @Override
    public int aberturaMinutos() {
        return 540; // 09:00
    }

    @Override
    public int fechamentoMinutos() {
        return 1080; // 18:00
    }
}
