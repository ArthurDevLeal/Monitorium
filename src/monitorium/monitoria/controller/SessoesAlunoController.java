package monitorium.monitoria.controller;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.navegacao.Navegador;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.Mensagens;
import monitorium.monitoria.model.Inscricao;
import monitorium.monitoria.model.SessaoMonitoria;
import monitorium.monitoria.service.DisciplinaService;
import monitorium.monitoria.service.InscricaoService;
import monitorium.monitoria.service.SessaoService;
import monitorium.sala.service.SalaService;

public class SessoesAlunoController {

    private SessaoService sessaoService = new SessaoService();
    private DisciplinaService disciplinaService = new DisciplinaService();
    private InscricaoService inscricaoService = new InscricaoService();
    private SalaService salaService = new SalaService();

    @FXML private TableView<SessaoMonitoria> tabelaSessoes;
    @FXML private TableColumn<SessaoMonitoria, String> colDisciplina;
    @FXML private TableColumn<SessaoMonitoria, String> colSala;
    @FXML private TableColumn<SessaoMonitoria, String> colVagas;

    @FXML private TableView<Inscricao> tabelaInscricoes;
    @FXML private TableColumn<Inscricao, String> colInsDisciplina;
    @FXML private TableColumn<Inscricao, String> colInsData;
    @FXML private TableColumn<Inscricao, String> colInsHorario;

    @FXML
    private void initialize() {
        colDisciplina.setCellValueFactory(linha -> {
            SessaoMonitoria sessao = linha.getValue();
            String nome = nomeDaDisciplina(sessao);
            return new SimpleStringProperty(nome);
        });
        colSala.setCellValueFactory(linha -> {
            SessaoMonitoria sessao = linha.getValue();
            return new SimpleStringProperty(nomeDaSala(sessao.getSalaId()));
        });
        colVagas.setCellValueFactory(linha -> {
            SessaoMonitoria sessao = linha.getValue();
            int livres = vagasLivres(sessao);
            return new SimpleStringProperty(livres + " livres");
        });

        colInsDisciplina.setCellValueFactory(linha -> {
            Inscricao inscricao = linha.getValue();
            SessaoMonitoria sessao = sessaoDa(inscricao);
            String nome = nomeDaDisciplina(sessao);
            return new SimpleStringProperty(nome);
        });
        colInsData.setCellValueFactory(linha -> {
            Inscricao inscricao = linha.getValue();
            SessaoMonitoria sessao = sessaoDa(inscricao);
            return new SimpleStringProperty(sessao.getData());
        });
        colInsHorario.setCellValueFactory(linha -> {
            Inscricao inscricao = linha.getValue();
            SessaoMonitoria sessao = sessaoDa(inscricao);
            return new SimpleStringProperty(sessao.getHorario() + "h");
        });

        atualizarTabelas();
    }

    @FXML
    private void aoClicarInscrever() {
        SessaoMonitoria sessao = tabelaSessoes.getSelectionModel().getSelectedItem();
        if (sessao == null) {
            Mensagens.erro("Selecione uma sessão.");
            return;
        }
        try {
            inscricaoService.inscrever(sessao.getId());
            Mensagens.sucesso("Inscrição feita!");
            atualizarTabelas();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarCancelar() {
        Inscricao inscricao = tabelaInscricoes.getSelectionModel().getSelectedItem();
        if (inscricao == null) {
            Mensagens.erro("Selecione uma inscrição.");
            return;
        }
        try {
            inscricaoService.cancelar(inscricao.getId());
            atualizarTabelas();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarVoltar() {
        Navegador.irPara(tabelaSessoes, UsuarioLogado.get().getTelaInicial());
    }

    private SessaoMonitoria sessaoDa(Inscricao inscricao) {
        return sessaoService.buscarSessao(inscricao.getSessaoId());
    }

    private int vagasLivres(SessaoMonitoria sessao) {
        int inscritos = inscricaoService.listarPorSessao(sessao.getId()).size();
        return sessao.getVagas() - inscritos;
    }

    private String nomeDaDisciplina(SessaoMonitoria sessao) {
        try {
            return disciplinaService.buscar(sessao.getDisciplinaId()).getNome();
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

    private List<SessaoMonitoria> sessoesAbertas() {
        List<SessaoMonitoria> abertas = new ArrayList<>();
        for (SessaoMonitoria sessao : sessaoService.listar()) {
            if (!sessao.jaComecou()) {
                abertas.add(sessao);
            }
        }
        return abertas;
    }

    private void atualizarTabelas() {
        tabelaSessoes.setItems(FXCollections.observableArrayList(sessoesAbertas()));
        String meuId = UsuarioLogado.get().getId();
        tabelaInscricoes.setItems(FXCollections.observableArrayList(inscricaoService.listarPorAluno(meuId)));
    }
}
