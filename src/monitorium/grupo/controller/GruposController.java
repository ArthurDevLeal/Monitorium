package monitorium.grupo.controller;

import java.awt.Desktop;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.navegacao.Navegador;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.Mensagens;
import monitorium.grupo.model.Material;
import monitorium.grupo.model.Mensagem;
import monitorium.grupo.service.GrupoEstudoService;
import monitorium.monitoria.model.Disciplina;
import monitorium.usuario.model.Monitor;

public class GruposController {

    private GrupoEstudoService grupoService = new GrupoEstudoService();
    private DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private ListView<Disciplina> listaDisciplinas;
    @FXML private Label lblCanal;
    @FXML private Label lblStatus;
    @FXML private ListView<Mensagem> listaMensagens;
    @FXML private TextArea txtMensagem;
    @FXML private Button btnEnviarMensagem;
    @FXML private ListView<Material> listaMateriais;
    @FXML private Button btnEnviarMaterial;
    @FXML private Button btnAbrirMaterial;
    @FXML private Button btnVoltar;

    private Timeline atualizacao;
    private Disciplina disciplinaSelecionada;

    @FXML
    private void initialize() {
        configurarListaDeMensagens();

        if (UsuarioLogado.get() instanceof Monitor) {
            btnEnviarMaterial.setVisible(true);
            btnEnviarMaterial.setManaged(true);
        } else {
            btnEnviarMaterial.setVisible(false);
            btnEnviarMaterial.setManaged(false);
        }

        btnEnviarMensagem.setDisable(true);
        btnAbrirMaterial.setDisable(true);

        txtMensagem.textProperty().addListener((obs, anterior, atual) -> atualizarBotaoEnviar());

        listaDisciplinas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, selecionada) -> {
            selecionarDisciplina(selecionada);
        });

        listaMateriais.getSelectionModel().selectedItemProperty().addListener((obs, anterior, selecionado) -> {
            if (selecionado == null) {
                btnAbrirMaterial.setDisable(true);
            } else {
                btnAbrirMaterial.setDisable(false);
            }
        });

        atualizacao = new Timeline(new KeyFrame(Duration.seconds(3), evento -> atualizarCanal(false)));
        atualizacao.setCycleCount(Timeline.INDEFINITE);

        carregarDisciplinas();
        atualizacao.play();
    }

    private void atualizarBotaoEnviar() {
        String texto = txtMensagem.getText();
        if (disciplinaSelecionada == null || texto == null || texto.isBlank()) {
            btnEnviarMensagem.setDisable(true);
        } else {
            btnEnviarMensagem.setDisable(false);
        }
    }

    private void configurarListaDeMensagens() {
        listaMensagens.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Mensagem mensagem, boolean vazio) {
                super.updateItem(mensagem, vazio);

                if (vazio || mensagem == null) {
                    setText(null);
                } else {
                    String nomeAutor = grupoService.nomeDoUsuario(mensagem.getUsuarioId());
                    String data = mensagem.getDataHora().format(formatoData);
                    setWrapText(true);
                    setText(nomeAutor + " (" + data + ")\n" + mensagem.getConteudo());
                }
            }
        });
    }

    private void carregarDisciplinas() {
        try {
            listaDisciplinas.setItems(FXCollections.observableArrayList(grupoService.listarDisciplinas()));

            if (listaDisciplinas.getItems().isEmpty()) {
                lblStatus.setText("Nenhuma disciplina cadastrada.");
            } else {
                listaDisciplinas.getSelectionModel().selectFirst();
            }
        } catch (MonitoriumException e) {
            lblStatus.setText(e.getMessage());
            Mensagens.erro(e.getMessage());
        }
    }

    private void selecionarDisciplina(Disciplina disciplina) {
        disciplinaSelecionada = disciplina;
        atualizarBotaoEnviar();

        if (disciplina == null) {
            btnEnviarMaterial.setDisable(true);
            lblCanal.setText("Selecione uma disciplina");
            listaMensagens.getItems().clear();
            listaMateriais.getItems().clear();
            return;
        }

        btnEnviarMaterial.setDisable(false);
        lblCanal.setText(disciplina.getNome());
        atualizarCanal(true);
    }

    private void atualizarCanal(boolean rolarParaUltimaMensagem) {
        if (disciplinaSelecionada == null) {
            return;
        }

        try {
            listaMensagens.getItems().setAll(grupoService.listarMensagens(disciplinaSelecionada.getId()));
            atualizarMateriais(grupoService.listarMateriais(disciplinaSelecionada.getId()));
            lblStatus.setText("Atualizado automaticamente a cada 3 segundos.");

            if (rolarParaUltimaMensagem && !listaMensagens.getItems().isEmpty()) {
                listaMensagens.scrollTo(listaMensagens.getItems().size() - 1);
            }
        } catch (MonitoriumException e) {
            lblStatus.setText(e.getMessage());
        }
    }

    private void atualizarMateriais(List<Material> novos) {
        List<Material> atuais = listaMateriais.getItems();
        if (mesmosMateriais(atuais, novos)) {
            return;
        }
        Material selecionado = listaMateriais.getSelectionModel().getSelectedItem();
        String idSelecionado = selecionado == null ? null : selecionado.getId();

        listaMateriais.getItems().setAll(novos);

        if (idSelecionado != null) {
            for (Material m : atuais) {
                if (m.getId().equals(idSelecionado)) {
                    listaMateriais.getSelectionModel().select(m);
                    break;
                }
            }
        }
    }

    private boolean mesmosMateriais(List<Material> atuais, List<Material> novos) {
        if (atuais.size() != novos.size()) {
            return false;
        }
        for (int i = 0; i < atuais.size(); i++) {
            if (!atuais.get(i).getId().equals(novos.get(i).getId())) {
                return false;
            }
        }
        return true;
    }

    @FXML
    private void aoClicarEnviarMensagem() {
        if (disciplinaSelecionada == null) {
            Mensagens.erro("Selecione uma disciplina.");
            return;
        }

        String conteudo = txtMensagem.getText();
        try {
            grupoService.enviarMensagem(disciplinaSelecionada.getId(), conteudo);
            txtMensagem.clear();
            atualizarCanal(true);
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarEnviarMaterial() {
        if (!(UsuarioLogado.get() instanceof Monitor)) {
            Mensagens.erro("Somente monitores podem compartilhar materiais.");
            return;
        }
        if (disciplinaSelecionada == null) {
            Mensagens.erro("Selecione uma disciplina.");
            return;
        }

        FileChooser seletor = new FileChooser();
        seletor.setTitle("Selecionar material de estudo");
        seletor.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter(
                        "Materiais acadêmicos",
                        "*.pdf", "*.ppt", "*.pptx", "*.doc", "*.docx",
                        "*.txt", "*.java", "*.cpp", "*.c", "*.py",
                        "*.zip", "*.png", "*.jpg", "*.jpeg"),
                new FileChooser.ExtensionFilter("Todos os arquivos", "*.*")
        );

        File arquivo = seletor.showOpenDialog(btnEnviarMaterial.getScene().getWindow());
        if (arquivo == null) {
            return;
        }

        try {
            Material material = grupoService.enviarMaterial(disciplinaSelecionada.getId(), arquivo);
            atualizarCanal(false);
            lblStatus.setText("Material enviado: " + material.getNomeArquivo());
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarAbrirMaterial() {
        Material material = listaMateriais.getSelectionModel().getSelectedItem();
        if (material == null) {
            Mensagens.erro("Selecione um material.");
            return;
        }

        try {
            if (!Desktop.isDesktopSupported()) {
                throw new MonitoriumException("O sistema não permite abrir arquivos pelo aplicativo padrão.");
            }
            Desktop.getDesktop().open(grupoService.caminhoDoMaterial(material).toFile());
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        } catch (Exception e) {
            Mensagens.erro("Não foi possível abrir o material: " + e.getMessage());
        }
    }

    @FXML
    private void aoClicarVoltar() {
        if (atualizacao != null) {
            atualizacao.stop();
        }
        if (UsuarioLogado.get() != null) {
            Navegador.irPara(btnVoltar, UsuarioLogado.get().getTelaInicial());
        }
    }
}
