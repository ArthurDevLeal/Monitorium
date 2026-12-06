package monitorium.monitoria.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import monitorium.comum.excecao.RegraNegocioException;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.GerarId;
import monitorium.monitoria.model.Disciplina;
import monitorium.monitoria.model.SessaoMonitoria;
import monitorium.monitoria.repository.SessaoCSVRepository;
import monitorium.sala.model.Sala;
import monitorium.sala.service.JanelaDisponibilidadeService;
import monitorium.sala.service.SalaService;
import monitorium.usuario.model.Monitor;

public class SessaoService {

    private static final int PRIMEIRO_HORARIO = JanelaDisponibilidadeService.HORA_ABERTURA;
    private static final int ULTIMO_HORARIO = JanelaDisponibilidadeService.HORA_FECHAMENTO - 1;

    private final SessaoCSVRepository sessaoRepository = new SessaoCSVRepository();
    private final DisciplinaService disciplinaService = new DisciplinaService();
    private final SalaService salaService = new SalaService();

    public SessaoMonitoria criar(String disciplinaId, String salaId, String data, int horario, int vagas) {
        Monitor monitor = exigirMonitor();
        validarDisciplina(disciplinaId, monitor);
        Sala sala = validarSala(salaId);
        validarData(data);
        validarHorario(horario);
        validarVagas(vagas, sala);
        validarConflitoMonitor(monitor.getId(), data.trim(), horario);
        salaService.exigirLivre(sala.getId(), data.trim(), horario);

        SessaoMonitoria sessao = new SessaoMonitoria(
                GerarId.gerarId(), disciplinaId, monitor.getId(), sala.getId(), data.trim(), horario, vagas);
        sessaoRepository.salvar(sessao);
        return sessao;
    }
    
    public SessaoMonitoria buscarSessao(String sessaoId){
        if (vazio(sessaoId)) {
            throw new RegraNegocioException("Digite corretamente o id da sessão");
        }
       SessaoMonitoria sessaoMonitoria = sessaoRepository.buscarPorId(sessaoId);
       if (sessaoMonitoria == null) {
           throw new RegraNegocioException("Sessão não encontrada.");
       }

       return sessaoMonitoria;
    }
    
    public SessaoMonitoria atualizarTotalAlunosPresentes(String sessaoId, int totalAlunosPresentes) {
        Monitor monitor = exigirMonitor();
        SessaoMonitoria sessao = buscarSessao(sessaoId);
        if (!sessao.getMonitorId().equals(monitor.getId())) {
            throw new RegraNegocioException("Você só pode atualizar sessões que criou.");
        }
        if (!sessao.jaComecou()) {
            throw new RegraNegocioException("Só é possível registrar presença após o início da sessão.");
        }
        if (totalAlunosPresentes < 0 || totalAlunosPresentes > sessao.getVagas()) {
            throw new RegraNegocioException("O total de alunos presentes deve estar entre 0 e " + sessao.getVagas() + ".");
        }
        sessao.setTotalAlunosPresentes(totalAlunosPresentes);
        sessaoRepository.salvar(sessao);
        return sessao;
    }

    public List<SessaoMonitoria> listar() {
        return new ArrayList<>(sessaoRepository.listarTodos());
    }

    public List<SessaoMonitoria> sessoesPorIdSala (String idSala) {
        List<SessaoMonitoria> sessoesSala = new ArrayList<>();

        for (SessaoMonitoria s : sessaoRepository.listarTodos()) {
            if (s.getSalaId().equals(idSala)) sessoesSala.add(s); 
        }

        return sessoesSala;
    }

    private Monitor exigirMonitor() {
        if (!(UsuarioLogado.get() instanceof Monitor)) {
            throw new RegraNegocioException("Somente o monitor pode gerenciar sessões.");
        }
        return (Monitor) UsuarioLogado.get();
    }

    private void validarDisciplina(String disciplinaId, Monitor monitor) {
        if (vazio(disciplinaId)) {
            throw new RegraNegocioException("Escolha a disciplina.");
        }
        Disciplina disciplina = disciplinaService.buscar(disciplinaId);
        if (!disciplina.getMonitorId().equals(monitor.getId())) {
            throw new RegraNegocioException("Você não é o monitor responsável por esta disciplina.");
        }
    }

    private Sala validarSala(String salaId) {
        if (vazio(salaId)) {
            throw new RegraNegocioException("Escolha a sala.");
        }
        return salaService.buscar(salaId);
    }

    private void validarData(String data) {
        if (vazio(data)) {
            throw new RegraNegocioException("Informe a data.");
        }
        try {
            LocalDate.parse(data.trim());
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Data inválida. Use o formato 2026-12-08.");
        }
    }

    private void validarHorario(int horario) {
        if (horario < PRIMEIRO_HORARIO || horario > ULTIMO_HORARIO) {
            throw new RegraNegocioException(
                    "O horário deve ser entre " + PRIMEIRO_HORARIO + "h e " + ULTIMO_HORARIO + "h.");
        }
    }

    private void validarConflitoMonitor(String monitorId, String data, int horario) {
        for (SessaoMonitoria s : sessaoRepository.listarTodos()) {
            if (s.getMonitorId().equals(monitorId) && s.getData().equals(data) && s.getHorario() == horario) {
                throw new RegraNegocioException("Você já tem outra sessão agendada nessa data e horário.");
            }
        }
    }

    private void validarVagas(int vagas, Sala sala) {
        if (vagas <= 0) {
            throw new RegraNegocioException("O número de vagas deve ser maior que zero.");
        }
        if (vagas > sala.getCapacidade()) {
            throw new RegraNegocioException(
                    "O número de vagas (" + vagas + ") não pode exceder a capacidade da sala (" + sala.getCapacidade() + ").");
        }
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
