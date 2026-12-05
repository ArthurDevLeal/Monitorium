package monitorium.relatorio.model;

import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.util.Exigir;

public class RelatorioPresencaSessao {
  private String id;
  private String sessaoID;
  private int totalAlunos;
  private int totalAlunosPresentes;

  public RelatorioPresencaSessao(String id, String sessaoID, int totalAlunos, int totalAlunosPresentes) {
    this.id = Exigir.exigir(id, "id");
    this.sessaoID = Exigir.exigir(sessaoID, "sessão");
    if (totalAlunos < 0 || totalAlunosPresentes < 0 || totalAlunosPresentes > totalAlunos) {
      throw new MonitoriumException("Totais de alunos inválidos no relatório.");
    }
    this.totalAlunos = totalAlunos;
    this.totalAlunosPresentes = totalAlunosPresentes;
  }

  public void setTotalAlunos(int totalAlunos) {
    this.totalAlunos = totalAlunos;
  }

  public void setId(String id) {
    this.id = id;
  }

  public void setSessaoID(String sessaoID) {
    this.sessaoID = sessaoID;
  }

  public void setTotalAlunosPresentes(int totalAlunosPresentes) {
    this.totalAlunosPresentes = totalAlunosPresentes;
  }

  public String getId() {
    return id;
  }

  public String getSessaoID() {
    return sessaoID;
  }

  public int getTotalAlunos() {
    return totalAlunos;
  }

  public int getTotalAlunosPresentes() {
    return totalAlunosPresentes;
  }

  public double getPercentualPresenca() {
    if (totalAlunos == 0) {
      return 0.0;
    }
    return (double) totalAlunosPresentes / totalAlunos * 100;
  }
  
}
