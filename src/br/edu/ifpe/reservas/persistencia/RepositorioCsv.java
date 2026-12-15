package br.edu.ifpe.reservas.persistencia;

import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.Ambiente;
import br.edu.ifpe.reservas.modelo.CabineIndividual;
import br.edu.ifpe.reservas.modelo.Exportavel;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.SalaDeEstudo;
import br.edu.ifpe.reservas.modelo.SalaDeReuniao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Salva e carrega ambientes e reservas em dois CSV (UTF-8, separados por ponto e vírgula). */
public class RepositorioCsv {

    private final Path arquivoAmbientes;
    private final Path arquivoReservas;

    public RepositorioCsv(Path pasta) {
        this.arquivoAmbientes = pasta.resolve("ambientes.csv");
        this.arquivoReservas = pasta.resolve("reservas.csv");
    }

    public void salvar(Collection<? extends Exportavel> ambientes,
                       Collection<? extends Exportavel> reservas) throws IOException {
        Files.createDirectories(arquivoAmbientes.getParent());
        gravar(arquivoAmbientes, ambientes);
        gravar(arquivoReservas, reservas);
    }

    private void gravar(Path arquivo, Collection<? extends Exportavel> itens) throws IOException {
        List<String> linhas = new ArrayList<>();
        for (Exportavel item : itens) {
            linhas.add(item.paraCsv());
        }
        Files.write(arquivo, linhas, StandardCharsets.UTF_8);
    }

    /** Primeira execução (arquivo inexistente) devolve lista vazia, sem erro. */
    public List<Ambiente> carregarAmbientes() throws IOException {
        List<Ambiente> lista = new ArrayList<>();
        if (!Files.exists(arquivoAmbientes)) {
            return lista;
        }
        for (String linha : Files.readAllLines(arquivoAmbientes, StandardCharsets.UTF_8)) {
            if (linha.isBlank()) {
                continue;
            }
            try {
                lista.add(criarAmbiente(linha.split(";", -1)));
            } catch (IllegalArgumentException e) {
                // linha inválida é ignorada para não impedir a abertura do programa
            }
        }
        return lista;
    }

    public List<Reserva> carregarReservas(Map<String, Ambiente> ambientes) throws IOException {
        List<Reserva> lista = new ArrayList<>();
        if (!Files.exists(arquivoReservas)) {
            return lista;
        }
        for (String linha : Files.readAllLines(arquivoReservas, StandardCharsets.UTF_8)) {
            if (linha.isBlank()) {
                continue;
            }
            try {
                lista.add(criarReserva(linha.split(";", -1), ambientes));
            } catch (IllegalArgumentException | DateTimeParseException | RegraDeReservaException e) {
                // linha inválida é ignorada
            }
        }
        return lista;
    }

    // O primeiro campo decide qual subclasse criar.
    private Ambiente criarAmbiente(String[] campos) {
        if (campos.length != 4) {
            throw new IllegalArgumentException("Linha de ambiente inválida.");
        }
        int capacidade = Integer.parseInt(campos[3].trim());
        return switch (campos[0]) {
            case "SalaDeEstudo" -> new SalaDeEstudo(campos[1], campos[2], capacidade);
            case "CabineIndividual" -> new CabineIndividual(campos[1], campos[2], capacidade);
            case "SalaDeReuniao" -> new SalaDeReuniao(campos[1], campos[2], capacidade);
            default -> throw new IllegalArgumentException("Tipo desconhecido: " + campos[0]);
        };
    }

    private Reserva criarReserva(String[] campos, Map<String, Ambiente> ambientes)
            throws RegraDeReservaException {
        if (campos.length != 7) {
            throw new IllegalArgumentException("Linha de reserva inválida.");
        }
        Ambiente ambiente = ambientes.get(campos[1]);
        if (ambiente == null) {
            throw new IllegalArgumentException("Ambiente inexistente: " + campos[1]);
        }
        return new Reserva(Integer.parseInt(campos[0].trim()), ambiente, campos[2],
                LocalDate.parse(campos[3]), LocalTime.parse(campos[4]), LocalTime.parse(campos[5]),
                campos[6]);
    }
}
