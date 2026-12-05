package monitorium.usuario.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.navegacao.Navegador;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.Mensagens;
import monitorium.usuario.model.Monitor;
import monitorium.usuario.service.AuthService;

public class MonitoresController {

    private AuthService authService = new AuthService();

    @FXML private TableView<Monitor> tabela;
    @FXML private TextField txtNome;
    @FXML private TextField txtUsuario;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtSenha;
    @FXML private PasswordField txtConfirmar;

    @FXML
    private void initialize() {
        atualizarTabela();
    }

    @FXML
    private void aoClicarCadastrar() {
        String nome = txtNome.getText();
        String usuario = txtUsuario.getText();
        String email = txtEmail.getText();
        String senha = txtSenha.getText();
        String confirmar = txtConfirmar.getText();

        if (!senha.equals(confirmar)) {
            Mensagens.erro("As senhas não são iguais.");
            return;
        }

        try {
            authService.cadastrarMonitor(nome, usuario, senha, email);
            Mensagens.sucesso("Monitor cadastrado.");
            limparFormulario();
            atualizarTabela();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarVoltar() {
        Navegador.irPara(tabela, UsuarioLogado.get().getTelaInicial());
    }

    private void limparFormulario() {
        txtNome.clear();
        txtUsuario.clear();
        txtEmail.clear();
        txtSenha.clear();
        txtConfirmar.clear();
    }

    private void atualizarTabela() {
        tabela.setItems(FXCollections.observableArrayList(authService.listarMonitores()));
    }
}
