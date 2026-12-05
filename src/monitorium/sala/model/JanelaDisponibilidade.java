package monitorium.sala.model;

import java.time.DayOfWeek;

import monitorium.comum.util.Exigir;

public class JanelaDisponibilidade {
    private String id;
    private String idSala;
    private DayOfWeek diaSemana;
    private int horaInicio;
    private int horaFinal;

    public JanelaDisponibilidade(String id, String idSala, DayOfWeek diaSemana, int horaInicio, int horaFinal) {
        this.id = Exigir.exigir(id, "id");
        this.idSala = Exigir.exigir(idSala, "sala");
        this.diaSemana = Exigir.exigir(diaSemana, "dia da semana");
        this.horaInicio = Exigir.exigir(horaInicio, "horário inicial");
        this.horaFinal = Exigir.exigir(horaFinal, "horário final");
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdSala() {
        return idSala;
    }

    public void setIdSala(String idSala) {
        this.idSala = idSala;
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(DayOfWeek diaSemana) {
        this.diaSemana = diaSemana;
    }

    public int getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(int horaInicio) {
        this.horaInicio = horaInicio;
    }

    public int getHoraFinal() {
        return horaFinal;
    }

    public void setHoraFinal(int horaFinal) {
        this.horaFinal = horaFinal;
    }

}
