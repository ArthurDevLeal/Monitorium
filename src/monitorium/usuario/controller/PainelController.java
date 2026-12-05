package monitorium.usuario.controller;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.navegacao.Navegador;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.Mensagens;
import monitorium.monitoria.model.Disciplina;
import monitorium.monitoria.service.DisciplinaService;
import monitorium.relatorio.service.RelatorioService;
import monitorium.usuario.model.Administrador;
import monitorium.usuario.model.Monitor;
import monitorium.usuario.model.Usuario;
import monitorium.usuario.service.AuthService;

public class PainelController {

    private AuthService authService = new AuthService();
    private RelatorioService relatorioService = new RelatorioService();
    private DisciplinaService disciplinaService = new DisciplinaService();

    @FXML
    private Label lblBoasVindas;
    @FXML
    private Label lblPerfil;
    @FXML
    private Label lblDisciplinas;
    @FXML
    private Button btnSair;

    @FXML
    private void initialize() {
        Usuario usuario = UsuarioLogado.get();
        if (usuario == null) {
            lblBoasVindas.setText("Ninguém está logado.");
            lblPerfil.setText("");
        } else {
            lblBoasVindas.setText("Olá, " + usuario.getNome() + "!");
            lblPerfil.setText("Perfil: " + usuario.getPerfil() + "  |  Usuário: " + usuario.getUsuario());
            if (lblDisciplinas != null && usuario instanceof Monitor) {
                lblDisciplinas.setText(textoDisciplinasDoMonitor(usuario.getId()));
            }
        }
    }

    private String textoDisciplinasDoMonitor(String monitorId) {
        List<String> nomes = new ArrayList<>();
        for (Disciplina d : disciplinaService.listar()) {
            if (d.getMonitorId().equals(monitorId)) {
                nomes.add(d.getNome());
            }
        }
        return nomes.isEmpty()
                ? "Disciplinas: nenhuma vinculada."
                : "Disciplinas: " + String.join(", ", nomes);
    }

    @FXML
    private void aoClicarAbrir(ActionEvent evento) {
        Button botao = (Button) evento.getSource();
        String telaDestino = (String) botao.getUserData();
        try {
            Navegador.irPara(botao, telaDestino);
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarExportarMetricas(ActionEvent evento) {
        if (!(UsuarioLogado.get() instanceof Administrador)) {
            Mensagens.erro("Somente o administrador pode gerar relatórios.");
            return;
        }

        FileChooser seletor = new FileChooser();
        seletor.setTitle("Exportar métricas do Monitorium");
        seletor.setInitialFileName("metricas-monitorium-" + LocalDate.now() + ".csv");
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo CSV (*.csv)", "*.csv"));

        File destino = seletor.showSaveDialog(((Node) evento.getSource()).getScene().getWindow());
        if (destino == null) {
            return;
        }

        try {
            Path arquivoSalvo = relatorioService.exportarMetricas(destino.toPath());
            Mensagens.sucesso("Métricas exportadas com sucesso para:\n" + arquivoSalvo.toAbsolutePath());
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarSair() {
        try {
            authService.logout();
            Navegador.irPara(btnSair, "usuario/login.fxml");
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }
}
