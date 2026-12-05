package monitorium.sala.controller;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.navegacao.Navegador;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.Mensagens;
import monitorium.sala.model.JanelaDisponibilidade;
import monitorium.sala.model.Sala;
import monitorium.sala.service.JanelaDisponibilidadeService;
import monitorium.sala.service.SalaService;

public class SalasController {

    private final SalaService salaService = new SalaService();
    private final JanelaDisponibilidadeService janelaService = new JanelaDisponibilidadeService();

    @FXML private TableView<Sala> tabela;
    @FXML private DatePicker dpData;
    @FXML private Spinner<Integer> spHorario;
    @FXML private TableView<JanelaDisponibilidade> tabelaJanelas;
    @FXML private TableColumn<JanelaDisponibilidade, String> colDia;
    @FXML private ComboBox<DayOfWeek> cbDia;
    @FXML private Spinner<Integer> spInicio;
    @FXML private Spinner<Integer> spFim;
    @FXML private TextField txtNome;
    @FXML private TextField txtLocalizacao;
    @FXML private TextField txtCapacidade;

    @FXML
    private void initialize() {
        colDia.setCellValueFactory(linha -> new SimpleStringProperty(nomeDoDia(linha.getValue().getDiaSemana())));
        cbDia.setItems(FXCollections.observableArrayList(DayOfWeek.values()));
        cbDia.setConverter(new StringConverter<>() {
            @Override
            public String toString(DayOfWeek dia) {
                return dia == null ? "" : nomeDoDia(dia);
            }

            @Override
            public DayOfWeek fromString(String texto) {
                return null;
            }
        });
        atualizarTabela();
    }

    @FXML
    private void aoClicarNaTabela() {
        Sala sala = tabela.getSelectionModel().getSelectedItem();
        if (sala == null) {
            return;
        }
        txtNome.setText(sala.getNome());
        txtLocalizacao.setText(sala.getLocalizacao());
        txtCapacidade.setText(String.valueOf(sala.getCapacidade()));
        atualizarJanelas();
    }

    @FXML
    private void aoClicarCriar() {
        try {
            salaService.criar(txtNome.getText(), txtLocalizacao.getText(), capacidadeInformada());
            Mensagens.sucesso("Sala criada.");
            limparFormulario();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarSalvar() {
        Sala sala = tabela.getSelectionModel().getSelectedItem();
        if (sala == null) {
            Mensagens.erro("Selecione uma sala na tabela.");
            return;
        }
        try {
            salaService.alterarLocalizacao(sala.getId(), txtLocalizacao.getText());
            salaService.alterarCapacidade(sala.getId(), capacidadeInformada());
            Mensagens.sucesso("Sala atualizada.");
            limparFormulario();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarRemover() {
        Sala sala = tabela.getSelectionModel().getSelectedItem();
        if (sala == null) {
            Mensagens.erro("Selecione uma sala na tabela.");
            return;
        }
        try {
            salaService.remover(sala.getId());
            limparFormulario();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarVerLivres() {
        if (dpData.getValue() == null) {
            Mensagens.erro("Escolha a data.");
            return;
        }
        try {
            tabela.setItems(FXCollections.observableArrayList(
                    salaService.listarDisponiveis(dpData.getValue().toString(), spHorario.getValue())));
            tabelaJanelas.getItems().clear();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarMostrarTodas() {
        dpData.setValue(null);
        atualizarTabela();
    }

    @FXML
    private void aoClicarNaTabelaJanelas() {
        JanelaDisponibilidade janela = tabelaJanelas.getSelectionModel().getSelectedItem();
        if (janela == null) {
            return;
        }
        cbDia.setValue(janela.getDiaSemana());
        spInicio.getValueFactory().setValue(janela.getHoraInicio());
        spFim.getValueFactory().setValue(janela.getHoraFinal());
    }

    @FXML
    private void aoClicarAdicionarJanela() {
        Sala sala = tabela.getSelectionModel().getSelectedItem();
        if (sala == null) {
            Mensagens.erro("Selecione uma sala na tabela.");
            return;
        }
        try {
            janelaService.criar(sala.getId(), cbDia.getValue(), spInicio.getValue(), spFim.getValue());
            atualizarJanelas();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarSalvarJanela() {
        JanelaDisponibilidade janela = tabelaJanelas.getSelectionModel().getSelectedItem();
        if (janela == null) {
            Mensagens.erro("Selecione uma janela na tabela.");
            return;
        }
        try {
            janelaService.alterar(janela.getId(), cbDia.getValue(), spInicio.getValue(), spFim.getValue());
            atualizarJanelas();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarRemoverJanela() {
        JanelaDisponibilidade janela = tabelaJanelas.getSelectionModel().getSelectedItem();
        if (janela == null) {
            Mensagens.erro("Selecione uma janela na tabela.");
            return;
        }
        try {
            janelaService.remover(janela.getId());
            atualizarJanelas();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarVoltar() {
        Navegador.irPara(tabela, UsuarioLogado.get().getTelaInicial());
    }

    // 0 cai na validação de capacidade do SalaService
    private int capacidadeInformada() {
        try {
            return Integer.parseInt(txtCapacidade.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String nomeDoDia(DayOfWeek dia) {
        return dia.getDisplayName(TextStyle.FULL, Locale.of("pt", "BR"));
    }

    private void limparFormulario() {
        txtNome.clear();
        txtLocalizacao.clear();
        txtCapacidade.clear();
        tabelaJanelas.getItems().clear();
        atualizarTabela();
    }

    private void atualizarJanelas() {
        Sala sala = tabela.getSelectionModel().getSelectedItem();
        if (sala != null) {
            tabelaJanelas.setItems(FXCollections.observableArrayList(salaService.disponibilidadePorIdSala(sala.getId())));
        }
    }

    private void atualizarTabela() {
        tabela.setItems(FXCollections.observableArrayList(salaService.listar()));
    }
}
