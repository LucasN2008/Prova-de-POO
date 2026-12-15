package br.edu.ifpe.reservas.servico;

import br.edu.ifpe.reservas.modelo.Formatos;

import java.time.Duration;

/** Resumo de ocupação de um ambiente (record: dados imutáveis). */
public record ResumoOcupacao(String codigo, String nome, Duration total, int quantidadeReservas) {

    public String horasTexto() {
        return Formatos.formatarDuracao(total);
    }
}
