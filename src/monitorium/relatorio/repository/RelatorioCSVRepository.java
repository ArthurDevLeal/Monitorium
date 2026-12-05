package monitorium.relatorio.repository;

import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.repository.CsvRepository;
import monitorium.relatorio.model.RelatorioPresencaSessao;

public class RelatorioCSVRepository extends CsvRepository<RelatorioPresencaSessao> {

  public RelatorioCSVRepository() {
    super("relatorioPresenca.csv", "id;sessaoID;totalAlunos;totalAlunosPresentes;percentualPresenca");
  }

  @Override
  protected String[] paraCampos(RelatorioPresencaSessao objeto) {
    return new String[]{
      objeto.getId(),
      objeto.getSessaoID(),
      String.valueOf(objeto.getTotalAlunos()),
      String.valueOf(objeto.getTotalAlunosPresentes()),
      String.valueOf(objeto.getPercentualPresenca())
    };
  }

  @Override
  protected RelatorioPresencaSessao deCampos(String[] campos) {
    if (campos.length != 5) {
      throw new MonitoriumException("Linha inválida em relatorioPresenca.csv: esperava 5 campos e veio " + campos.length);
    }
    String id = campos[0];
    String sessaoID = campos[1];
    try {
      int totalAlunos = Integer.parseInt(campos[2]);
      int totalAlunosPresentes = Integer.parseInt(campos[3]);
      return new RelatorioPresencaSessao(id, sessaoID, totalAlunos, totalAlunosPresentes);
    } catch (NumberFormatException e) {
      throw new MonitoriumException("Totais inválidos em relatorioPresenca.csv.");
    }
  }

  @Override
  protected String getId(RelatorioPresencaSessao r) {
    return r.getId();
  }
}
