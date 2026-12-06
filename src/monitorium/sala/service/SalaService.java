package monitorium.sala.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import monitorium.sala.model.*;
import monitorium.sala.repository.SalaCsvRepository;
import monitorium.monitoria.model.SessaoMonitoria;
import monitorium.monitoria.service.SessaoService;
import monitorium.comum.excecao.RegraNegocioException;
import monitorium.comum.excecao.ArquivoException;
import monitorium.usuario.model.Administrador;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.GerarId;

public class SalaService {

    private final SalaCsvRepository salaRepo = new SalaCsvRepository();
    private final JanelaDisponibilidadeService janelaService = new JanelaDisponibilidadeService();

    public Sala criar(String nome, String localizacao, int capacidade) {
        exigirAdministrador();
        validarNome(nome, null);
        validarLocalizacao(localizacao);
        validarCapacidade(capacidade);

        Sala novaSala = new Sala(GerarId.gerarId(), nome.trim(), localizacao.trim(), capacidade);
        salaRepo.salvar(novaSala);
        return novaSala;
    }

    public List<Sala> listar() {
        return salaRepo.listarTodos();
    }

    public List<Sala> listarDisponiveis(String data, int horario) {
        List<Sala> disponiveis = new ArrayList<>();

        for (Sala sala : salaRepo.listarTodos()) {
            try {
                exigirLivre(sala.getId(), data, horario);
                disponiveis.add(sala);
            } catch (RegraNegocioException e) {
            }
        }
        return disponiveis;
    }

    public void exigirLivre(String salaId, String data, int horario) {
        Sala sala = salaRepo.buscarPorId(salaId);

        if (sala == null) {
            throw new RegraNegocioException("Não existe uma sala com esse ID");
        }

        verDisponibilidadeComBaseAulas(salaId, data, horario);
        verDisponibilidadeComBaseSessoesMonitoria(salaId, data, horario);
    }

    public Sala buscar(String id) {
        Sala sala = salaRepo.buscarPorId(id);

        if (sala == null) {
            throw new RegraNegocioException("Sala não encontrada.");
        }
        return sala;
    }

    public void alterar(String idSala, String novaLocalizacao, int novaCapacidade) {
        exigirAdministrador();
        Sala salaAtt = buscar(idSala);
        validarLocalizacao(novaLocalizacao);
        validarCapacidade(novaCapacidade);

        salaAtt.setLocalizacao(novaLocalizacao.trim());
        salaAtt.setCapacidade(novaCapacidade);
        salaRepo.salvar(salaAtt);
    }

    public void alterarLocalizacao(String idSala, String novaLocalizacao) {
        exigirAdministrador();
        validarLocalizacao(novaLocalizacao);

        Sala salaAtt = buscar(idSala);
        salaAtt.setLocalizacao(novaLocalizacao.trim());
        salaRepo.salvar(salaAtt);
    }

    public void alterarCapacidade(String idSala, int novaCapacidade) {
        exigirAdministrador();
        validarCapacidade(novaCapacidade);

        Sala salaAtt = buscar(idSala);
        salaAtt.setCapacidade(novaCapacidade);
        salaRepo.salvar(salaAtt);
    }

    public void remover(String salaId) {
        exigirAdministrador();

        try {
            salaRepo.remover(salaId);
        } catch (ArquivoException e) {
            throw new ArquivoException("Erro ao remover sala", e);
        }
    }

    // Devolve todas as janelas de disponibilidade de uma sala em especificio
    public List<JanelaDisponibilidade> disponibilidadePorIdSala(String idSala) {
        return janelaService.listarPorSala(idSala);
    }

    // Métodos auxiliares

    private void verDisponibilidadeComBaseAulas(String salaId, String data, int horario) {
        DayOfWeek diaSemana = converterDataEmDiaSemana(data);

        for (JanelaDisponibilidade j : disponibilidadePorIdSala(salaId)) {
            if (j.getDiaSemana() == diaSemana && horario >= j.getHoraInicio() && horario + 1 <= j.getHoraFinal()) {
                return;
            }
        }

        throw new RegraNegocioException(
                "Não há uma janela de disponibilidade para essa sala nessa data e horário.");
    }

    private void verDisponibilidadeComBaseSessoesMonitoria(String salaId, String data, int horario) {
        SessaoService sessaoService = new SessaoService();

        for (SessaoMonitoria s : sessaoService.sessoesPorIdSala(salaId)) {
            if (s.getData().equals(data) && horario == s.getHorario()) {
                throw new RegraNegocioException(
                        "Existe uma sessão de monitoria agendada para essa sala nessa data e horário.");
            }
        }
    }

    private DayOfWeek converterDataEmDiaSemana(String data) {
        LocalDate dataAux = LocalDate.parse(data);
        DayOfWeek diaSemana = dataAux.getDayOfWeek();

        return diaSemana;
    }

    private void exigirAdministrador() {
        if (!(UsuarioLogado.get() instanceof Administrador)) {
            throw new RegraNegocioException("Somente o administrador pode alterar salas.");
        }
    }

    private void validarNome(String nome, String idAtual) {
        if (vazio(nome)) {
            throw new RegraNegocioException("Informe o nome da sala.");
        }
        for (Sala s : salaRepo.listarTodos()) {
            boolean outraSala = !s.getId().equals(idAtual);
            if (outraSala && s.getNome().equalsIgnoreCase(nome.trim())) {
                throw new RegraNegocioException("Já existe uma sala com esse nome.");
            }
        }
    }

    private void validarLocalizacao(String localizacao) {
        if (vazio(localizacao)) {
            throw new RegraNegocioException("Informe a localização da sala.");
        }
    }

    private void validarCapacidade(int capacidade) {
        if (capacidade <= 0) {
            throw new RegraNegocioException("A capacidade da sala deve ser maior que zero.");
        }
    }

    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }

}