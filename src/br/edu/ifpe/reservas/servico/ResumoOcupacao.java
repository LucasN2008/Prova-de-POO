package br.edu.ifpe.reservas.servico;

import br.edu.ifpe.reservas.modelo.Tempo;

/** Resumo de ocupação de um ambiente (record: dados imutáveis). */
public record ResumoOcupacao(String codigo, String nome, int totalMinutos, int quantidadeReservas) {

    public String horasTexto() {
        return Tempo.formatarDuracao(totalMinutos);
    }
}
