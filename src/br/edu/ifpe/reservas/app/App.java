package br.edu.ifpe.reservas.app;

import br.edu.ifpe.reservas.excecao.ConflitoDeHorarioException;
import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.Ambiente;
import br.edu.ifpe.reservas.modelo.CabineIndividual;
import br.edu.ifpe.reservas.modelo.Formatos;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.SalaDeEstudo;
import br.edu.ifpe.reservas.modelo.SalaDeReuniao;
import br.edu.ifpe.reservas.persistencia.RepositorioCsv;
import br.edu.ifpe.reservas.servico.GerenciadorReservas;
import br.edu.ifpe.reservas.servico.ResumoOcupacao;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Interface de linha de comando: só lê, mostra e trata erros. Regras ficam no serviço. */
public class App {

    private static final Scanner TECLADO = new Scanner(System.in);
    private static final GerenciadorReservas GERENCIADOR = new GerenciadorReservas();
    private static final RepositorioCsv REPOSITORIO = new RepositorioCsv(Path.of("dados"));
    private static final LocalDate HOJE = LocalDate.now();

    public static void main(String[] args) {
        carregarDados();
        System.out.println("Hoje: " + HOJE.format(Formatos.DATA));
        int opcao;
        do {
            mostrarMenu();
            opcao = lerInteiro("Opção: ");
            try {
                executar(opcao);
            } catch (RegraDeReservaException | ConflitoDeHorarioException e) {
                System.out.println("Não foi possível: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Dado inválido: " + e.getMessage());
            }
        } while (opcao != 0);
        salvarDados();
        System.out.println("Até logo!");
    }

    private static void carregarDados() {
        try {
            List<Ambiente> ambientes = REPOSITORIO.carregarAmbientes();
            Map<String, Ambiente> porCodigo = new HashMap<>();
            for (Ambiente a : ambientes) {
                porCodigo.put(a.getCodigo(), a);
            }
            GERENCIADOR.restaurar(ambientes, REPOSITORIO.carregarReservas(porCodigo));
        } catch (IOException e) {
            System.out.println("Não foi possível ler os arquivos: " + e.getMessage());
        }
        if (GERENCIADOR.quantidadeAmbientes() == 0) {
            preCadastrar();
        }
    }

    private static void salvarDados() {
        try {
            REPOSITORIO.salvar(GERENCIADOR.listarAmbientes(), GERENCIADOR.listarReservas());
            System.out.println("Dados salvos na pasta dados/.");
        } catch (IOException e) {
            System.out.println("Erro ao salvar os dados: " + e.getMessage());
        }
    }

    private static void preCadastrar() {
        try {
            GERENCIADOR.cadastrar(new SalaDeEstudo("SE01", "Sala de Estudo 1", 8));
            GERENCIADOR.cadastrar(new CabineIndividual("CI01", "Cabine Individual 1", 1));
            GERENCIADOR.cadastrar(new SalaDeReuniao("SR01", "Sala de Reunião 1", 12));
        } catch (RegraDeReservaException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void mostrarMenu() {
        System.out.printf("%nAmbientes: %d | Reservas: %d%n", GERENCIADOR.quantidadeAmbientes(),
                GERENCIADOR.quantidadeReservas());
        System.out.println("1. Cadastrar ambiente  2. Reservar  3. Cancelar  4. Agenda do dia");
        System.out.println("5. Horas por ambiente  6. Solicitantes distintos  7. Listar ambientes  0. Sair");
    }

    private static void executar(int opcao) throws RegraDeReservaException, ConflitoDeHorarioException {
        switch (opcao) {
            case 1 -> cadastrarAmbiente();
            case 2 -> reservar();
            case 3 -> cancelar();
            case 4 -> agendaDoDia();
            case 5 -> horasPorAmbiente();
            case 6 -> solicitantes();
            case 7 -> GERENCIADOR.listarAmbientes().forEach(a -> System.out.println("  " + a));
            case 0 -> { }
            default -> System.out.println("Opção inexistente.");
        }
    }

    private static void cadastrarAmbiente() throws RegraDeReservaException {
        int tipo = lerInteiro("Tipo (1-SalaDeEstudo 2-CabineIndividual 3-SalaDeReuniao): ");
        String codigo = lerTexto("Código: ");
        String nome = lerTexto("Nome: ");
        int capacidade = lerInteiro("Capacidade: ");
        Ambiente ambiente = switch (tipo) {
            case 1 -> new SalaDeEstudo(codigo, nome, capacidade);
            case 2 -> new CabineIndividual(codigo, nome, capacidade);
            case 3 -> new SalaDeReuniao(codigo, nome, capacidade);
            default -> throw new IllegalArgumentException("Tipo de ambiente inexistente.");
        };
        GERENCIADOR.cadastrar(ambiente);
        System.out.println("Ambiente cadastrado: " + ambiente);
    }

    private static void reservar() throws RegraDeReservaException, ConflitoDeHorarioException {
        String codigo = lerTexto("Ambiente (código): ");
        String solicitante = lerTexto("Solicitante: ");
        var data = Formatos.lerData(lerTexto("Data (dd/MM/yyyy): "));
        var inicio = Formatos.lerHora(lerTexto("Início (HH:mm): "));
        var fim = Formatos.lerHora(lerTexto("Fim (HH:mm): "));
        String finalidade = lerTexto("Finalidade: ");
        Reserva reserva = GERENCIADOR.reservar(codigo, solicitante, data, inicio, fim, finalidade, HOJE);
        System.out.println("Reserva confirmada: " + reserva);
    }

    private static void cancelar() throws RegraDeReservaException {
        int numero = lerInteiro("Número da reserva: ");
        System.out.println("Cancelada: " + GERENCIADOR.cancelar(numero));
    }

    private static void agendaDoDia() throws RegraDeReservaException {
        LocalDate data = Formatos.lerData(lerTexto("Data (dd/MM/yyyy): "));
        List<Reserva> agenda = GERENCIADOR.listarPorData(data);
        if (agenda.isEmpty()) {
            System.out.println("Nenhuma reserva nesse dia.");
        }
        agenda.forEach(r -> System.out.println("  " + r));
    }

    private static void horasPorAmbiente() {
        for (ResumoOcupacao r : GERENCIADOR.resumoOcupacao()) {
            System.out.printf("  %s - %s: %s em %d reserva(s)%n", r.codigo(), r.nome(),
                    r.horasTexto(), r.quantidadeReservas());
        }
    }

    private static void solicitantes() {
        System.out.println("Solicitantes distintos: " + GERENCIADOR.solicitantesDistintos().size());
        GERENCIADOR.solicitantesDistintos().forEach(s -> System.out.println("  " + s));
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return TECLADO.nextLine();
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem).trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }
}
