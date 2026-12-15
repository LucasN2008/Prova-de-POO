package br.edu.ifpe.reservas.modelo;

import br.edu.ifpe.reservas.excecao.RegraDeReservaException;

/** Conversões de data (texto dd/MM/yyyy) e horário (minutos desde a meia-noite). */
public final class Tempo {

    private Tempo() {
    }

    /** Converte "HH:mm" em minutos desde a meia-noite. */
    public static int textoParaMinutos(String texto) throws RegraDeReservaException {
        String[] partes = texto.trim().split(":");
        if (partes.length != 2) {
            throw new RegraDeReservaException("Horário inválido: use o formato HH:mm.");
        }
        int horas;
        int minutos;
        try {
            horas = Integer.parseInt(partes[0]);
            minutos = Integer.parseInt(partes[1]);
        } catch (NumberFormatException e) {
            throw new RegraDeReservaException("Horário inválido: use o formato HH:mm.");
        }
        if (horas < 0 || horas > 23 || minutos < 0 || minutos > 59) {
            throw new RegraDeReservaException("Horário fora do intervalo 00:00 a 23:59.");
        }
        return horas * 60 + minutos;
    }

    public static String minutosParaTexto(int minutos) {
        return String.format("%02d:%02d", minutos / 60, minutos % 60);
    }

    /** Confere dd/MM/yyyy com split e parseInt e devolve a data sempre com zeros à esquerda. */
    public static String normalizarData(String texto) throws RegraDeReservaException {
        String[] partes = texto.trim().split("/");
        if (partes.length != 3) {
            throw new RegraDeReservaException("Data inválida: use o formato dd/MM/yyyy.");
        }
        int dia;
        int mes;
        int ano;
        try {
            dia = Integer.parseInt(partes[0]);
            mes = Integer.parseInt(partes[1]);
            ano = Integer.parseInt(partes[2]);
        } catch (NumberFormatException e) {
            throw new RegraDeReservaException("Data inválida: use apenas números no formato dd/MM/yyyy.");
        }
        if (dia < 1 || dia > 31) {
            throw new RegraDeReservaException("Dia deve estar entre 1 e 31.");
        }
        if (mes < 1 || mes > 12) {
            throw new RegraDeReservaException("Mês deve estar entre 1 e 12.");
        }
        if (ano < 1) {
            throw new RegraDeReservaException("Ano inválido.");
        }
        return String.format("%02d/%02d/%04d", dia, mes, ano);
    }

    public static String formatarDuracao(int minutos) {
        return String.format("%dh%02dmin", minutos / 60, minutos % 60);
    }
}
