package br.edu.ifpe.reservas.modelo;

/** Contrato para objetos que sabem se transformar em uma linha de CSV. */
public interface Exportavel {
    String paraCsv();
}
