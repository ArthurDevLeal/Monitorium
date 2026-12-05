package monitorium.sala.service;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

import monitorium.comum.excecao.ArquivoException;
import monitorium.comum.excecao.RegraNegocioException;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.GerarId;
import monitorium.sala.model.JanelaDisponibilidade;
import monitorium.sala.repository.JanelaDisponibilidadeCsvRepository;
import monitorium.sala.repository.SalaCsvRepository;
import monitorium.usuario.model.Administrador;

public class JanelaDisponibilidadeService {

    // Horário de funcionamento da instituição
    public static final int HORA_ABERTURA = 6;
    public static final int HORA_FECHAMENTO = 23;

    private final JanelaDisponibilidadeCsvRepository janelaRepository = new JanelaDisponibilidadeCsvRepository();
    private final SalaCsvRepository salaRepository = new SalaCsvRepository();

    public JanelaDisponibilidade criar(String idSala, DayOfWeek diaSemana, int horaInicio, int horaFinal) {
        exigirAdministrador();
        validarSala(idSala);
        validarDiaSemana(diaSemana);
        validarHorario(horaInicio, horaFinal);
        validarSobreposicao(null, idSala, diaSemana, horaInicio, horaFinal);

        JanelaDisponibilidade janela = new JanelaDisponibilidade(GerarId.gerarId(), idSala, diaSemana, horaInicio, horaFinal);
        janelaRepository.salvar(janela);
        return janela;
    }

    public List<JanelaDisponibilidade> listar() {
        return new ArrayList<>(janelaRepository.listarTodos());
    }

    public List<JanelaDisponibilidade> listarPorSala(String idSala) {
        List<JanelaDisponibilidade> janelas = new ArrayList<>();
        for (JanelaDisponibilidade j : janelaRepository.listarTodos()) {
            if (j.getIdSala().equals(idSala)) {
                janelas.add(j);
            }
        }
        return janelas;
    }

    public JanelaDisponibilidade buscar(String id) {
        JanelaDisponibilidade janela = janelaRepository.buscarPorId(id);
        if (janela == null) {
            throw new RegraNegocioException("Janela de disponibilidade não encontrada.");
        }
        return janela;
    }

    public void alterar(String id, DayOfWeek novoDiaSemana, int novaHoraInicio, int novaHoraFinal) {
        exigirAdministrador();
        JanelaDisponibilidade janela = buscar(id);
        validarDiaSemana(novoDiaSemana);
        validarHorario(novaHoraInicio, novaHoraFinal);
        validarSobreposicao(id, janela.getIdSala(), novoDiaSemana, novaHoraInicio, novaHoraFinal);

        janela.setDiaSemana(novoDiaSemana);
        janela.setHoraInicio(novaHoraInicio);
        janela.setHoraFinal(novaHoraFinal);
        janelaRepository.salvar(janela);
    }

    public void remover(String id) {
        exigirAdministrador();
        try {
            janelaRepository.remover(id);
        } catch (ArquivoException e) {
            throw new ArquivoException("Erro ao remover janela de disponibilidade", e);
        }
    }

    // Métodos auxiliares

    private void exigirAdministrador() {
        if (!(UsuarioLogado.get() instanceof Administrador)) {
            throw new RegraNegocioException("Somente o administrador pode alterar janelas de disponibilidade.");
        }
    }

    private void validarSala(String idSala) {
        if (idSala == null || salaRepository.buscarPorId(idSala) == null) {
            throw new RegraNegocioException("Não existe uma sala com esse ID");
        }
    }

    private void validarDiaSemana(DayOfWeek diaSemana) {
        if (diaSemana == null) {
            throw new RegraNegocioException("Informe o dia da semana.");
        }
    }

    private void validarHorario(int horaInicio, int horaFinal) {
        if (horaInicio < HORA_ABERTURA || horaFinal > HORA_FECHAMENTO || horaInicio >= horaFinal) {
            throw new RegraNegocioException("Horário inválido: o início deve ser menor que o fim, entre "
                    + HORA_ABERTURA + "h e " + HORA_FECHAMENTO + "h.");
        }
    }

    // idAtual permite que a própria janela seja ignorada ao alterar
    private void validarSobreposicao(String idAtual, String idSala, DayOfWeek diaSemana, int horaInicio, int horaFinal) {
        for (JanelaDisponibilidade j : listarPorSala(idSala)) {
            boolean outraJanela = !j.getId().equals(idAtual);
            boolean sobrepoe = horaInicio < j.getHoraFinal() && horaFinal > j.getHoraInicio();
            if (outraJanela && j.getDiaSemana() == diaSemana && sobrepoe) {
                throw new RegraNegocioException("Já existe uma janela nesse dia que sobrepõe esse horário.");
            }
        }
    }
}
