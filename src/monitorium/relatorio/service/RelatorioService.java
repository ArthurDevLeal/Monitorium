package monitorium.relatorio.service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.excecao.RegraNegocioException;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.GerarId;
import monitorium.monitoria.model.Disciplina;
import monitorium.monitoria.model.SessaoMonitoria;
import monitorium.monitoria.service.DisciplinaService;
import monitorium.monitoria.service.InscricaoService;
import monitorium.monitoria.service.SessaoService;
import monitorium.relatorio.model.RelatorioPresencaSessao;
import monitorium.relatorio.repository.RelatorioCSVRepository;
import monitorium.relatorio.repository.RelatorioExportacaoRepository;
import monitorium.sala.model.Sala;
import monitorium.sala.service.SalaService;
import monitorium.usuario.model.Administrador;
import monitorium.usuario.model.Monitor;
import monitorium.usuario.service.AuthService;

public class RelatorioService {
  private final RelatorioCSVRepository relatorioRepository = new RelatorioCSVRepository();
  private final RelatorioExportacaoRepository exportacaoRepository = new RelatorioExportacaoRepository();
  private final SessaoService sessaoService = new SessaoService();
  private final DisciplinaService disciplinaService = new DisciplinaService();
  private final InscricaoService inscricaoService = new InscricaoService();
  private final SalaService salaService = new SalaService();
  private final AuthService authService = new AuthService();

  public RelatorioPresencaSessao criar(String sessaoId, String monitorId) {
    exigirAdministrador();
    SessaoMonitoria sessao = validarSessao(sessaoId);
    validarMonitor(monitorId);
    validarTotais(sessao.getVagas(), sessao.getTotalAlunosPresentes());

    RelatorioPresencaSessao relatorio = new RelatorioPresencaSessao(
        GerarId.gerarId(), sessaoId, sessao.getVagas(), sessao.getTotalAlunosPresentes());
    relatorioRepository.salvar(relatorio);
    return relatorio;
  }

  public List<RelatorioPresencaSessao> listar() {
    return new ArrayList<>(relatorioRepository.listarTodos());
  }

  public Path exportarMetricas(Path destino) {
    exigirAdministrador();
    if (destino == null || destino.toString().isBlank()) {
      throw new RegraNegocioException("Escolha o local para salvar o arquivo CSV.");
    }
    String nome = destino.getFileName().toString();
    Path caminho = nome.toLowerCase().endsWith(".csv") ? destino : destino.resolveSibling(nome + ".csv");

    List<SessaoMonitoria> sessoes = sessaoService.listar();
    List<String[]> linhas = new ArrayList<>();

    linhas.add(new String[] { "PRESENCA POR SESSAO" });
    linhas.add(new String[] { "Disciplina", "Sala", "Data", "Horario", "Vagas", "Inscritos", "Presentes" });
    for (SessaoMonitoria s : sessoes) {
      int inscritos = inscricaoService.listarPorSessao(s.getId()).size();
      linhas.add(new String[] {
          nomeDisciplina(s.getDisciplinaId()), nomeSala(s.getSalaId()),
          s.getData(), s.getHorario() + "h",
          String.valueOf(s.getVagas()), String.valueOf(inscritos), String.valueOf(s.getTotalAlunosPresentes())
      });
    }

    linhas.add(new String[] {});
    linhas.add(new String[] { "RANKING DE DEMANDA POR DISCIPLINA" });
    linhas.add(new String[] { "Disciplina", "Inscricoes" });
    List<Disciplina> disciplinas = disciplinaService.listar();
    disciplinas.sort(Comparator.comparingInt((Disciplina d) -> totalInscricoesDisciplina(d.getId(), sessoes)).reversed());
    for (Disciplina d : disciplinas) {
      linhas.add(new String[] { d.getNome(), String.valueOf(totalInscricoesDisciplina(d.getId(), sessoes)) });
    }

    linhas.add(new String[] {});
    linhas.add(new String[] { "OCUPACAO DAS SALAS" });
    linhas.add(new String[] { "Sala", "Capacidade", "Sessoes", "Inscritos" });
    for (Sala sala : salaService.listar()) {
      int qtdSessoes = 0;
      int inscritos = 0;
      for (SessaoMonitoria s : sessoes) {
        if (s.getSalaId().equals(sala.getId())) {
          qtdSessoes++;
          inscritos += inscricaoService.listarPorSessao(s.getId()).size();
        }
      }
      linhas.add(new String[] {
          sala.getNome(), String.valueOf(sala.getCapacidade()),
          String.valueOf(qtdSessoes), String.valueOf(inscritos)
      });
    }

    return exportacaoRepository.exportar(caminho, linhas);
  }

  private int totalInscricoesDisciplina(String disciplinaId, List<SessaoMonitoria> sessoes) {
    int total = 0;
    for (SessaoMonitoria s : sessoes) {
      if (s.getDisciplinaId().equals(disciplinaId)) {
        total += inscricaoService.listarPorSessao(s.getId()).size();
      }
    }
    return total;
  }

  private String nomeDisciplina(String id) {
    try {
      return disciplinaService.buscar(id).getNome();
    } catch (MonitoriumException e) {
      return "(removida)";
    }
  }

  private String nomeSala(String id) {
    try {
      return salaService.buscar(id).getNome();
    } catch (MonitoriumException e) {
      return "(removida)";
    }
  }

  private void exigirAdministrador() {
    if (!(UsuarioLogado.get() instanceof Administrador)) {
      throw new RegraNegocioException("Somente o administrador pode gerar relatórios.");
    }
  }

  private SessaoMonitoria validarSessao(String sessaoId) {
    if (vazio(sessaoId)) {
      throw new RegraNegocioException("Escolha a sessão.");
    }
    return sessaoService.buscarSessao(sessaoId);
  }

  private void validarTotais(int totalAlunos, int totalAlunosPresentes) {
    if (totalAlunos < 0 || totalAlunosPresentes < 0 || totalAlunosPresentes > totalAlunos) {
      throw new RegraNegocioException("Totais de alunos inválidos para gerar o relatório.");
    }
  }

  private void validarMonitor(String monitorId) {
    if (vazio(monitorId)) {
      throw new RegraNegocioException("Escolha o monitor responsável.");
    }
    Monitor monitor = authService.buscarMonitor(monitorId);
    if (monitor == null) {
      throw new RegraNegocioException("Monitor não encontrado.");
    }
  }

  private boolean vazio(String texto) {
    return texto == null || texto.isBlank();
  }
}
