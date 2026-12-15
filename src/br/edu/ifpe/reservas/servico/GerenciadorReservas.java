package br.edu.ifpe.reservas.servico;

import br.edu.ifpe.reservas.excecao.ConflitoDeHorarioException;
import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.Ambiente;
import br.edu.ifpe.reservas.modelo.Formatos;
import br.edu.ifpe.reservas.modelo.Reserva;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Regras de negócio: cadastro, reserva, cancelamento, consultas e restauração dos dados. */
public class GerenciadorReservas {

    private final Map<String, Ambiente> ambientes = new HashMap<>();
    private final List<Reserva> reservas = new ArrayList<>();
    private int proximoNumero = 1;

    public void cadastrar(Ambiente ambiente) throws RegraDeReservaException {
        if (ambientes.containsKey(ambiente.getCodigo())) {
            throw new RegraDeReservaException("Já existe um ambiente com o código " + ambiente.getCodigo() + ".");
        }
        ambientes.put(ambiente.getCodigo(), ambiente);
    }

    public Ambiente buscar(String codigo) throws RegraDeReservaException {
        Ambiente ambiente = ambientes.get(codigo.trim().toUpperCase());
        if (ambiente == null) {
            throw new RegraDeReservaException("Ambiente não encontrado: " + codigo.trim() + ".");
        }
        return ambiente;
    }

    /** "hoje" entra como parâmetro: o método fica testável e não depende do relógio. */
    public Reserva reservar(String codigo, String solicitante, LocalDate data,
                            LocalTime inicio, LocalTime fim, String finalidade, LocalDate hoje)
            throws RegraDeReservaException, ConflitoDeHorarioException {
        Ambiente ambiente = buscar(codigo);
        Reserva nova = new Reserva(proximoNumero, ambiente, solicitante, data, inicio, fim, finalidade);

        validarData(ambiente, data, hoje);
        validarLimites(ambiente, nova);
        for (Reserva existente : reservas) {
            if (nova.conflitaCom(existente)) {
                throw new ConflitoDeHorarioException("Conflito com a reserva " + existente);
            }
        }
        reservas.add(nova);
        proximoNumero++;
        return nova;
    }

    private void validarData(Ambiente ambiente, LocalDate data, LocalDate hoje) throws RegraDeReservaException {
        if (data.isBefore(hoje)) {
            throw new RegraDeReservaException("Essa data já passou.");
        }
        long diasDeAntecedencia = ChronoUnit.DAYS.between(hoje, data);
        if (diasDeAntecedencia < ambiente.antecedenciaMinimaDias()) {
            throw new RegraDeReservaException(ambiente.tipo() + " exige antecedência mínima de "
                    + ambiente.antecedenciaMinimaDias() + " dia(s).");
        }
    }

    // O gerenciador só enxerga Ambiente: quem decide os limites é a subclasse (polimorfismo).
    private void validarLimites(Ambiente ambiente, Reserva reserva) throws RegraDeReservaException {
        if (reserva.duracao().compareTo(ambiente.duracaoMaxima()) > 0) {
            throw new RegraDeReservaException("Duração máxima de " + ambiente.tipo() + ": "
                    + Formatos.formatarDuracao(ambiente.duracaoMaxima()) + ".");
        }
        if (reserva.getInicio().isBefore(ambiente.abertura())
                || reserva.getFim().isAfter(ambiente.fechamento())) {
            throw new RegraDeReservaException("Funcionamento de " + ambiente.tipo() + ": "
                    + ambiente.abertura().format(Formatos.HORA) + " às "
                    + ambiente.fechamento().format(Formatos.HORA) + ".");
        }
    }

    public Reserva cancelar(int numero) throws RegraDeReservaException {
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).getNumero() == numero) {
                return reservas.remove(i);
            }
        }
        throw new RegraDeReservaException("Não existe reserva com o número " + numero + ".");
    }

    /** Agenda de um dia, ordenada por horário de início. */
    public List<Reserva> listarPorData(LocalDate data) {
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva r : reservas) {
            if (r.getData().equals(data)) {
                resultado.add(r);
            }
        }
        resultado.sort(Comparator.comparing(Reserva::getInicio));
        return resultado;
    }

    /** Sobrecarga: agenda de um dia apenas de um ambiente. */
    public List<Reserva> listarPorData(LocalDate data, String codigo) throws RegraDeReservaException {
        Ambiente ambiente = buscar(codigo);
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva r : listarPorData(data)) {
            if (r.getAmbiente().getCodigo().equals(ambiente.getCodigo())) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    /** Total reservado por código de ambiente. */
    public Map<String, Duration> totalPorAmbiente() {
        Map<String, Duration> totais = new HashMap<>();
        for (Reserva r : reservas) {
            totais.merge(r.getAmbiente().getCodigo(), r.duracao(), Duration::plus);
        }
        return totais;
    }

    public List<ResumoOcupacao> resumoOcupacao() {
        Map<String, Duration> totais = totalPorAmbiente();
        List<ResumoOcupacao> resumos = new ArrayList<>();
        for (Ambiente a : ambientes.values()) {
            int quantidade = 0;
            for (Reserva r : reservas) {
                if (r.getAmbiente().getCodigo().equals(a.getCodigo())) {
                    quantidade++;
                }
            }
            resumos.add(new ResumoOcupacao(a.getCodigo(), a.getNome(),
                    totais.getOrDefault(a.getCodigo(), Duration.ZERO), quantidade));
        }
        resumos.sort(Comparator.comparing(ResumoOcupacao::codigo));
        return resumos;
    }

    public Set<String> solicitantesDistintos() {
        Set<String> solicitantes = new HashSet<>();
        for (Reserva r : reservas) {
            solicitantes.add(r.getSolicitante());
        }
        return solicitantes;
    }

    /** Recebe os dados lidos dos arquivos; o próximo número será o maior existente + 1 (RN7). */
    public void restaurar(Collection<Ambiente> ambientesLidos, Collection<Reserva> reservasLidas) {
        for (Ambiente a : ambientesLidos) {
            ambientes.putIfAbsent(a.getCodigo(), a);
        }
        for (Reserva r : reservasLidas) {
            reservas.add(r);
            proximoNumero = Math.max(proximoNumero, r.getNumero() + 1);
        }
    }

    public int quantidadeAmbientes() {
        return ambientes.size();
    }

    public int quantidadeReservas() {
        return reservas.size();
    }

    public List<Ambiente> listarAmbientes() {
        List<Ambiente> lista = new ArrayList<>(ambientes.values());
        lista.sort(Comparator.comparing(Ambiente::getCodigo));
        return lista;
    }

    public List<Reserva> listarReservas() {
        return new ArrayList<>(reservas);
    }
}
