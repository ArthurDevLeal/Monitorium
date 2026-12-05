package monitorium.sala.repository;

import java.time.DayOfWeek;

import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.repository.CsvRepository;
import monitorium.sala.model.JanelaDisponibilidade;


public class JanelaDisponibilidadeCsvRepository extends CsvRepository<JanelaDisponibilidade> {

    public JanelaDisponibilidadeCsvRepository() {
        super("janelaDisponibilidade.csv", "id;idSala;diaSemana;horaInicial;horaFinal");
    }

    @Override
    protected String[] paraCampos(JanelaDisponibilidade j) {
        return new String[]{
            j.getId(),
            j.getIdSala(),
            String.valueOf(j.getDiaSemana()),
            String.valueOf(j.getHoraInicio()),
            String.valueOf(j.getHoraFinal()),
        };
    }

    @Override
    protected JanelaDisponibilidade deCampos(String[] s) {
       if (s.length != 5) {
            throw new MonitoriumException("Linha inválida em janelaDisponibilidade.csv: esperava 5 campos e veio " + s.length);
        }

        String id = s[0];
        String idSala = s[1];
        String diaSemana = s[2];
        String horaInicio = s[3];
        String horaFinal = s[4];


        return new JanelaDisponibilidade(id, idSala, DayOfWeek.valueOf(diaSemana), Integer.parseInt(horaInicio), Integer.parseInt(horaFinal));
    }

    @Override
    protected String getId(JanelaDisponibilidade j) {
        return j.getId();
    }
}
