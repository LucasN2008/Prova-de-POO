package br.edu.ifpe.reservas.servico;

import br.edu.ifpe.reservas.excecao.ConflitoDeHorarioException;
import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.Ambiente;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.Tempo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Regras de negócio: cadastro, reserva, cancelamento e consultas. */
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

    public Reserva reservar(String codigo, String solicitante, String data,
                            String inicioTexto, String fimTexto, String finalidade)
            throws RegraDeReservaException, ConflitoDeHorarioException {
        Ambiente ambiente = buscar(codigo);
        int inicio = Tempo.textoParaMinutos(inicioTexto);
        int fim = Tempo.textoParaMinutos(fimTexto);
        Reserva nova = new Reserva(proximoNumero, ambiente, solicitante, data, inicio, fim, finalidade);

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

    // O gerenciador só enxerga Ambiente: quem decide os limites é a subclasse (polimorfismo).
    private void validarLimites(Ambiente ambiente, Reserva reserva) throws RegraDeReservaException {
        if (reserva.duracaoMinutos() > ambiente.duracaoMaximaMinutos()) {
            throw new RegraDeReservaException("Duração máxima de " + ambiente.tipo() + ": "
                    + Tempo.formatarDuracao(ambiente.duracaoMaximaMinutos()) + ".");
        }
        if (reserva.getInicio() < ambiente.aberturaMinutos()
                || reserva.getFim() > ambiente.fechamentoMinutos()) {
            throw new RegraDeReservaException("Funcionamento de " + ambiente.tipo() + ": "
                    + Tempo.minutosParaTexto(ambiente.aberturaMinutos()) + " às "
                    + Tempo.minutosParaTexto(ambiente.fechamentoMinutos()) + ".");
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
    public List<Reserva> listarPorData(String data) throws RegraDeReservaException {
        String dia = Tempo.normalizarData(data);
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva r : reservas) {
            if (r.getData().equals(dia)) {
                resultado.add(r);
            }
        }
        resultado.sort(Comparator.comparingInt(Reserva::getInicio));
        return resultado;
    }

    /** Sobrecarga: agenda de um dia apenas de um ambiente. */
    public List<Reserva> listarPorData(String data, String codigo) throws RegraDeReservaException {
        Ambiente ambiente = buscar(codigo);
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva r : listarPorData(data)) {
            if (r.getAmbiente().getCodigo().equals(ambiente.getCodigo())) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    /** Total de minutos reservados por código de ambiente. */
    public Map<String, Integer> totalMinutosPorAmbiente() {
        Map<String, Integer> totais = new HashMap<>();
        for (Reserva r : reservas) {
            totais.merge(r.getAmbiente().getCodigo(), r.duracaoMinutos(), Integer::sum);
        }
        return totais;
    }

    public List<ResumoOcupacao> resumoOcupacao() {
        Map<String, Integer> totais = totalMinutosPorAmbiente();
        List<ResumoOcupacao> resumos = new ArrayList<>();
        for (Ambiente a : ambientes.values()) {
            int quantidade = 0;
            for (Reserva r : reservas) {
                if (r.getAmbiente().getCodigo().equals(a.getCodigo())) {
                    quantidade++;
                }
            }
            resumos.add(new ResumoOcupacao(a.getCodigo(), a.getNome(),
                    totais.getOrDefault(a.getCodigo(), 0), quantidade));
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

    public int quantidadeAmbientes() {
        return ambientes.size();
    }

    public int quantidadeReservas() {
        return reservas.size();
    }

    public Collection<Ambiente> listarAmbientes() {
        List<Ambiente> lista = new ArrayList<>(ambientes.values());
        lista.sort(Comparator.comparing(Ambiente::getCodigo));
        return lista;
    }
}
