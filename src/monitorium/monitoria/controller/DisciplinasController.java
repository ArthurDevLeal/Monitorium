package monitorium.monitoria.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.navegacao.Navegador;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.Mensagens;
import monitorium.monitoria.model.Disciplina;
import monitorium.monitoria.service.DisciplinaService;
import monitorium.usuario.model.Monitor;
import monitorium.usuario.service.AuthService;

public class DisciplinasController {

    private DisciplinaService disciplinaService = new DisciplinaService();
    private AuthService authService = new AuthService();

    @FXML private TableView<Disciplina> tabela;
    @FXML private TableColumn<Disciplina, String> colMonitor;
    @FXML private TextField txtNome;
    @FXML private ComboBox<Monitor> cbMonitor;

    @FXML
    private void initialize() {
        cbMonitor.setItems(FXCollections.observableArrayList(authService.listarMonitores()));
        colMonitor.setCellValueFactory(linha -> {
            Disciplina d = linha.getValue();
            String nome = nomeDoMonitor(d.getMonitorId());
            return new SimpleStringProperty(nome);
        });
        atualizarTabela();
    }

    @FXML
    private void aoClicarNaTabela() {
        Disciplina disciplina = tabela.getSelectionModel().getSelectedItem();
        if (disciplina == null) {
            return;
        }
        txtNome.setText(disciplina.getNome());
        for (Monitor monitor : cbMonitor.getItems()) {
            if (monitor.getId().equals(disciplina.getMonitorId())) {
                cbMonitor.setValue(monitor);
                break;
            }
        }
    }

    @FXML
    private void aoClicarCriar() {
        String nome = txtNome.getText();
        String monitorId = idDoMonitorEscolhido();
        try {
            disciplinaService.criar(nome, monitorId);
            Mensagens.sucesso("Disciplina criada.");
            limparFormulario();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarSalvar() {
        Disciplina disciplina = tabela.getSelectionModel().getSelectedItem();
        if (disciplina == null) {
            Mensagens.erro("Selecione uma disciplina na tabela.");
            return;
        }
        String nome = txtNome.getText();
        String monitorId = idDoMonitorEscolhido();
        try {
            disciplinaService.alterarNome(disciplina.getId(), nome);
            disciplinaService.alterarMonitor(disciplina.getId(), monitorId);
            Mensagens.sucesso("Disciplina atualizada.");
            limparFormulario();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarRemover() {
        Disciplina disciplina = tabela.getSelectionModel().getSelectedItem();
        if (disciplina == null) {
            Mensagens.erro("Selecione uma disciplina na tabela.");
            return;
        }
        try {
            disciplinaService.remover(disciplina.getId());
            limparFormulario();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarVoltar() {
        Navegador.irPara(tabela, UsuarioLogado.get().getTelaInicial());
    }

    private String idDoMonitorEscolhido() {
        Monitor monitor = cbMonitor.getValue();
        if (monitor == null) {
            return null;
        }
        return monitor.getId();
    }

    private String nomeDoMonitor(String monitorId) {
        for (Monitor monitor : cbMonitor.getItems()) {
            if (monitor.getId().equals(monitorId)) {
                return monitor.getNome();
            }
        }
        return "?";
    }

    private void limparFormulario() {
        txtNome.clear();
        cbMonitor.setValue(null);
        atualizarTabela();
    }

    private void atualizarTabela() {
        tabela.setItems(FXCollections.observableArrayList(disciplinaService.listar()));
    }
}
