package br.edu.ifpe.reservas.app;

import br.edu.ifpe.reservas.excecao.RegraDeReservaException;
import br.edu.ifpe.reservas.modelo.Ambiente;
import br.edu.ifpe.reservas.modelo.CabineIndividual;
import br.edu.ifpe.reservas.modelo.Reserva;
import br.edu.ifpe.reservas.modelo.SalaDeEstudo;
import br.edu.ifpe.reservas.modelo.SalaDeReuniao;
import br.edu.ifpe.reservas.modelo.Tempo;

import java.util.List;

/** main PROVISÓRIO: só testa o modelo e o conflitaCom. O menu real vem no próximo commit. */
public class App {

    public static void main(String[] args) throws RegraDeReservaException {
        List<Ambiente> ambientes = List.of(
                new SalaDeEstudo("SE01", "Sala de Estudo 1", 8),
                new CabineIndividual("CI01", "Cabine Individual 1", 1),
                new SalaDeReuniao("SR01", "Sala de Reunião 1", 12));

        // Polimorfismo: a lista é da superclasse, cada objeto responde com os seus limites.
        for (Ambiente a : ambientes) {
            System.out.printf("%s: máx %s, abre %s, fecha %s%n", a.tipo(),
                    Tempo.formatarDuracao(a.duracaoMaximaMinutos()),
                    Tempo.minutosParaTexto(a.aberturaMinutos()),
                    Tempo.minutosParaTexto(a.fechamentoMinutos()));
        }

        Ambiente sala = ambientes.get(0);
        Reserva base = nova(1, sala, "12/11/2026", "14:00", "16:00");
        Reserva sobrepoe = nova(2, sala, "12/11/2026", "15:00", "17:00");
        Reserva encosta = nova(3, sala, "12/11/2026", "16:00", "17:00");
        Reserva outroDia = nova(4, sala, "13/11/2026", "14:00", "16:00");
        Reserva outraSala = nova(5, ambientes.get(2), "12/11/2026", "14:00", "16:00");

        System.out.println("Sobrepõe (esperado true):   " + base.conflitaCom(sobrepoe));
        System.out.println("Encosta (esperado false):   " + base.conflitaCom(encosta));
        System.out.println("Outro dia (esperado false): " + base.conflitaCom(outroDia));
        System.out.println("Outro ambiente (false):     " + base.conflitaCom(outraSala));
        System.out.println(base.paraCsv());
    }

    private static Reserva nova(int numero, Ambiente ambiente, String data, String inicio, String fim)
            throws RegraDeReservaException {
        return new Reserva(numero, ambiente, "Teste", data, Tempo.textoParaMinutos(inicio),
                Tempo.textoParaMinutos(fim), "Teste do modelo");
    }
}
