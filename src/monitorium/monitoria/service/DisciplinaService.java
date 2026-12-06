package monitorium.monitoria.service;

import java.util.ArrayList;
import java.util.List;
import monitorium.comum.excecao.ArquivoException;
import monitorium.comum.excecao.RegraNegocioException;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.GerarId;
import monitorium.monitoria.model.Disciplina;
import monitorium.monitoria.model.SessaoMonitoria;
import monitorium.monitoria.repository.DisciplinaCSVRepository;
import monitorium.monitoria.repository.SessaoCSVRepository;
import monitorium.usuario.model.Administrador;
import monitorium.usuario.service.AuthService;

public class DisciplinaService {

    private final DisciplinaCSVRepository disciplinaRepository = new DisciplinaCSVRepository();
    private final SessaoCSVRepository sessaoRepository = new SessaoCSVRepository();
    private final AuthService authService = new AuthService();

    public Disciplina criar(String nome, String monitorId) {
        exigirAdministrador();
        validarNome(nome, null);
        validarMonitor(monitorId);

        Disciplina disciplina = new Disciplina(GerarId.gerarId(), nome, monitorId);
        disciplinaRepository.salvar(disciplina);
        return disciplina;
    }

    public List<Disciplina> listar() {
        List<Disciplina> disciplinas = new ArrayList<>();
        for (Disciplina d : disciplinaRepository.listarTodos()) {
            disciplinas.add(d);
        }
        return disciplinas;
    }

    public void remover(String id) {
        exigirAdministrador();
        try {
            disciplinaRepository.remover(id);
        } catch (ArquivoException e) {
            throw new ArquivoException("Erro ao remover disciplina", e);
        }
    }

    public void alterar(String id, String novoNome, String novoMonitorId) {
        exigirAdministrador();
        Disciplina disciplina = buscar(id);
        validarNome(novoNome, id);
        validarMonitor(novoMonitorId);
        List<SessaoMonitoria> sessoesFuturas = sessoesFuturasParaTransferir(id, novoMonitorId);

        disciplina.setNome(novoNome.trim());
        disciplina.setMonitorId(novoMonitorId);
        disciplinaRepository.salvar(disciplina);
        transferirMonitorDasSessoes(sessoesFuturas, novoMonitorId);
    }

    public void alterarNome(String id, String novoNome) {
        exigirAdministrador();
        Disciplina disciplina = buscar(id);
        validarNome(novoNome, id);

        disciplina.setNome(novoNome.trim());
        disciplinaRepository.salvar(disciplina);
    }

    public void alterarMonitor(String id, String novoMonitorId) {
        exigirAdministrador();
        Disciplina disciplina = buscar(id);
        validarMonitor(novoMonitorId);
        List<SessaoMonitoria> sessoesFuturas = sessoesFuturasParaTransferir(id, novoMonitorId);

        disciplina.setMonitorId(novoMonitorId);
        disciplinaRepository.salvar(disciplina);
        transferirMonitorDasSessoes(sessoesFuturas, novoMonitorId);
    }

    public Disciplina buscar(String id) {
        Disciplina disciplina = disciplinaRepository.buscarPorId(id);
        if (disciplina == null) {
            throw new RegraNegocioException("Disciplina não encontrada.");
        }
        return disciplina;
    }

    private void exigirAdministrador() {
        if (!(UsuarioLogado.get() instanceof Administrador)) {
            throw new RegraNegocioException("Somente o administrador pode alterar disciplinas.");
        }
    }

    private void validarNome(String nome, String idAtual) {
        if (vazio(nome)) {
            throw new RegraNegocioException("Informe o nome da disciplina.");
        }
        for (Disciplina d : disciplinaRepository.listarTodos()) {
            boolean outraDisciplina = !d.getId().equals(idAtual);
            if (outraDisciplina && d.getNome().equalsIgnoreCase(nome.trim())) {
                throw new RegraNegocioException("Já existe uma disciplina com esse nome.");
            }
        }
    }

    private void validarMonitor(String monitorId) {
        if (vazio(monitorId)) {
            throw new RegraNegocioException("Escolha o monitor responsável.");
        }
        if (authService.buscarMonitor(monitorId) == null) {
            throw new RegraNegocioException("Monitor não encontrado.");
        }
    }

    private List<SessaoMonitoria> sessoesFuturasParaTransferir(String disciplinaId, String novoMonitorId) {
        List<SessaoMonitoria> todas = sessaoRepository.listarTodos();
        List<SessaoMonitoria> futuras = new ArrayList<>();
        for (SessaoMonitoria s : todas) {
            if (s.getDisciplinaId().equals(disciplinaId) && !s.jaComecou() && !s.getMonitorId().equals(novoMonitorId)) {
                futuras.add(s);
            }
        }
        for (SessaoMonitoria futura : futuras) {
            for (SessaoMonitoria outra : todas) {
                if (!outra.getId().equals(futura.getId())
                        && outra.getMonitorId().equals(novoMonitorId)
                        && outra.getData().equals(futura.getData())
                        && outra.getHorario() == futura.getHorario()) {
                    throw new RegraNegocioException(
                            "O novo monitor já tem uma sessão agendada em " + futura.getData() + " às " + futura.getHorario() + "h.");
                }
            }
        }
        return futuras;
    }

    private void transferirMonitorDasSessoes(List<SessaoMonitoria> sessoes, String novoMonitorId) {
        for (SessaoMonitoria s : sessoes) {
            s.setMonitorId(novoMonitorId);
            sessaoRepository.salvar(s);
        }
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
