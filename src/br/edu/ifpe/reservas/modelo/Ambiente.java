package br.edu.ifpe.reservas.modelo;

import java.time.Duration;
import java.time.LocalTime;

/** Superclasse abstrata de todo ambiente reservável da biblioteca. */
public abstract class Ambiente implements Exportavel {

    private final String codigo;
    private final String nome;
    private final int capacidade;

    protected Ambiente(String codigo, String nome, int capacidade) {
        this.codigo = Validacao.texto("Código", codigo).toUpperCase();
        this.nome = Validacao.texto("Nome", nome);
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser maior que zero.");
        }
        this.capacidade = capacidade;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public int getCapacidade() {
        return capacidade;
    }

    // Métodos abstratos: cada subclasse define os seus limites (polimorfismo).
    public abstract String tipo();

    public abstract Duration duracaoMaxima();

    public abstract LocalTime abertura();

    public abstract LocalTime fechamento();

    public abstract int antecedenciaMinimaDias();

    @Override
    public String paraCsv() {
        return String.join(";", tipo(), codigo, nome, String.valueOf(capacidade));
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s - capacidade %d", nome, codigo, tipo(), capacidade);
    }
}
