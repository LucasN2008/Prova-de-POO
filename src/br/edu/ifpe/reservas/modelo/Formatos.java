package br.edu.ifpe.reservas.modelo;

import br.edu.ifpe.reservas.excecao.RegraDeReservaException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Formatadores e leitura de datas/horas digitadas pelo usuário (java.time). */
public final class Formatos {

    // STRICT exige "uuuu" (e não "yyyy") para o ano e recusa datas como 31/02/2026.
    public static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private Formatos() {
    }

    public static LocalDate lerData(String texto) throws RegraDeReservaException {
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new RegraDeReservaException("Data inválida ou inexistente (use dd/MM/yyyy): " + texto.trim());
        }
    }

    public static LocalTime lerHora(String texto) throws RegraDeReservaException {
        try {
            return LocalTime.parse(texto.trim(), HORA);
        } catch (DateTimeParseException e) {
            throw new RegraDeReservaException("Horário inválido (use HH:mm): " + texto.trim());
        }
    }

    public static String formatarDuracao(Duration duracao) {
        return String.format("%dh%02dmin", duracao.toHours(), duracao.toMinutesPart());
    }
}
