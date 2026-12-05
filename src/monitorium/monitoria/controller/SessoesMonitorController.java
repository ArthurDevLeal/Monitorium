package monitorium.monitoria.controller;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.navegacao.Navegador;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.Mensagens;
import monitorium.monitoria.model.Disciplina;
import monitorium.monitoria.model.SessaoMonitoria;
import monitorium.monitoria.service.DisciplinaService;
import monitorium.monitoria.service.InscricaoService;
import monitorium.monitoria.service.SessaoService;
import monitorium.sala.model.Sala;
import monitorium.sala.service.SalaService;

public class SessoesMonitorController {

    private SessaoService sessaoService = new SessaoService();
    private DisciplinaService disciplinaService = new DisciplinaService();
    private InscricaoService inscricaoService = new InscricaoService();
    private SalaService salaService = new SalaService();

    @FXML private ComboBox<Disciplina> cbDisciplina;
    @FXML private ComboBox<Sala> cbSala;
    @FXML private DatePicker dpData;
    @FXML private Spinner<Integer> spHorario;
    @FXML private Spinner<Integer> spVagas;
    @FXML private Spinner<Integer> spPresentes;

    @FXML private TableView<SessaoMonitoria> tabela;
    @FXML private TableColumn<SessaoMonitoria, String> colDisciplina;
    @FXML private TableColumn<SessaoMonitoria, String> colSala;
    @FXML private TableColumn<SessaoMonitoria, String> colInscritos;

    @FXML
    private void initialize() {
        cbDisciplina.setItems(FXCollections.observableArrayList(minhasDisciplinas()));
        configurarComboSalas();

        colDisciplina.setCellValueFactory(linha -> {
            SessaoMonitoria sessao = linha.getValue();
            String nome = nomeDaDisciplina(sessao.getDisciplinaId());
            return new SimpleStringProperty(nome);
        });
        colSala.setCellValueFactory(linha -> {
            SessaoMonitoria sessao = linha.getValue();
            return new SimpleStringProperty(nomeDaSala(sessao.getSalaId()));
        });
        colInscritos.setCellValueFactory(linha -> {
            SessaoMonitoria sessao = linha.getValue();
            int inscritos = totalDeInscritos(sessao);
            return new SimpleStringProperty(inscritos + "/" + sessao.getVagas());
        });

        atualizarTabela();
    }

    private void configurarComboSalas() {
        cbSala.setItems(FXCollections.observableArrayList(salaService.listar()));
        cbSala.setConverter(new StringConverter<>() {
            @Override
            public String toString(Sala sala) {
                return sala == null ? "" : sala.getNome() + " (cap. " + sala.getCapacidade() + ")";
            }

            @Override
            public Sala fromString(String texto) {
                return null;
            }
        });
        cbSala.valueProperty().addListener((obs, antiga, nova) -> {
            if (nova != null && spVagas.getValueFactory() instanceof SpinnerValueFactory.IntegerSpinnerValueFactory fabrica) {
                fabrica.setMax(nova.getCapacidade());
                if (fabrica.getValue() > nova.getCapacidade()) {
                    fabrica.setValue(nova.getCapacidade());
                }
            }
        });
    }

    @FXML
    private void aoClicarCriar() {
        if (cbDisciplina.getValue() == null || cbSala.getValue() == null || dpData.getValue() == null) {
            Mensagens.erro("Escolha a disciplina, a sala e a data.");
            return;
        }
        int vagas;
        try {
            vagas = Integer.parseInt(spVagas.getEditor().getText().trim());
        } catch (NumberFormatException e) {
            Mensagens.erro("Informe um número válido de vagas.");
            return;
        }
        String disciplinaId = cbDisciplina.getValue().getId();
        String salaId = cbSala.getValue().getId();
        String data = dpData.getValue().toString();
        int horario = spHorario.getValue();

        try {
            sessaoService.criar(disciplinaId, salaId, data, horario, vagas);
            Mensagens.sucesso("Sessão criada.");
            atualizarTabela();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarNaTabela() {
        SessaoMonitoria sessao = tabela.getSelectionModel().getSelectedItem();
        if (sessao == null) {
            return;
        }
        spPresentes.getValueFactory().setValue(sessao.getTotalAlunosPresentes());
    }

    @FXML
    private void aoClicarSalvarPresentes() {
        SessaoMonitoria sessao = tabela.getSelectionModel().getSelectedItem();
        if (sessao == null) {
            Mensagens.erro("Selecione uma sessão na tabela.");
            return;
        }
        int presentes = spPresentes.getValue();
        try {
            sessaoService.atualizarTotalAlunosPresentes(sessao.getId(), presentes);
            Mensagens.sucesso("Total de alunos presentes atualizado.");
            atualizarTabela();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarVoltar() {
        Navegador.irPara(tabela, UsuarioLogado.get().getTelaInicial());
    }

    private List<Disciplina> minhasDisciplinas() {
        String meuId = UsuarioLogado.get().getId();
        List<Disciplina> minhas = new ArrayList<>();
        for (Disciplina disciplina : disciplinaService.listar()) {
            if (disciplina.getMonitorId().equals(meuId)) {
                minhas.add(disciplina);
            }
        }
        return minhas;
    }

    private List<SessaoMonitoria> minhasSessoes() {
        String meuId = UsuarioLogado.get().getId();
        List<SessaoMonitoria> minhas = new ArrayList<>();
        for (SessaoMonitoria sessao : sessaoService.listar()) {
            if (sessao.getMonitorId().equals(meuId)) {
                minhas.add(sessao);
            }
        }
        return minhas;
    }

    private int totalDeInscritos(SessaoMonitoria sessao) {
        return inscricaoService.listarPorSessao(sessao.getId()).size();
    }

    private String nomeDaDisciplina(String disciplinaId) {
        try {
            return disciplinaService.buscar(disciplinaId).getNome();
        } catch (MonitoriumException e) {
            return "(removida)";
        }
    }

    private String nomeDaSala(String salaId) {
        try {
            return salaService.buscar(salaId).getNome();
        } catch (MonitoriumException e) {
            return "(removida)";
        }
    }

    private void atualizarTabela() {
        tabela.setItems(FXCollections.observableArrayList(minhasSessoes()));
    }
}
