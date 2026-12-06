package monitorium.usuario.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.navegacao.Navegador;
import monitorium.comum.util.Mensagens;
import monitorium.usuario.model.Usuario;
import monitorium.usuario.service.AuthService;

public class LoginController {

    private AuthService authService = new AuthService();

    @FXML private Button btnAbaEntrar;
    @FXML private Button btnAbaCadastrar;
    @FXML private Button btnEntrar;
    @FXML private Button btnCadastrar;
    @FXML private VBox painelEntrar;
    @FXML private VBox painelCadastrar;

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtSenha;

    @FXML private TextField txtCadNome;
    @FXML private TextField txtCadUsuario;
    @FXML private TextField txtCadEmail;
    @FXML private PasswordField txtCadSenha;
    @FXML private PasswordField txtCadConfirmar;

    @FXML
    private void aoSelecionarEntrar() {
        painelEntrar.setVisible(true);
        painelEntrar.setManaged(true);
        painelCadastrar.setVisible(false);
        painelCadastrar.setManaged(false);
        btnEntrar.setDefaultButton(true);
        btnCadastrar.setDefaultButton(false);

        btnAbaEntrar.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #2B3B5C; -fx-font-weight: bold; -fx-padding: 9 14 9 14; -fx-background-radius: 8; -fx-cursor: hand;");
        btnAbaCadastrar.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748B; -fx-font-weight: bold; -fx-padding: 9 14 9 14; -fx-background-radius: 8; -fx-cursor: hand;");
    }

    @FXML
    private void aoSelecionarCadastrar() {
        painelEntrar.setVisible(false);
        painelEntrar.setManaged(false);
        painelCadastrar.setVisible(true);
        painelCadastrar.setManaged(true);
        btnEntrar.setDefaultButton(false);
        btnCadastrar.setDefaultButton(true);

        btnAbaEntrar.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748B; -fx-font-weight: bold; -fx-padding: 9 14 9 14; -fx-background-radius: 8; -fx-cursor: hand;");
        btnAbaCadastrar.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #2B3B5C; -fx-font-weight: bold; -fx-padding: 9 14 9 14; -fx-background-radius: 8; -fx-cursor: hand;");
    }

    @FXML
    private void aoClicarEntrar() {
        String usuarioDigitado = txtUsuario.getText();
        String senhaDigitada = txtSenha.getText();

        try {
            Usuario usuario = authService.login(usuarioDigitado, senhaDigitada);
            Navegador.irPara(txtUsuario, usuario.getTelaInicial());
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    @FXML
    private void aoClicarCadastrar() {
        String nome = txtCadNome.getText();
        String usuario = txtCadUsuario.getText();
        String email = txtCadEmail.getText();
        String senha = txtCadSenha.getText();
        String confirmar = txtCadConfirmar.getText();

        if (!senha.equals(confirmar)) {
            Mensagens.erro("As senhas não são iguais.");
            return;
        }

        try {
            authService.cadastrarAluno(nome, usuario, senha, email);
            Mensagens.sucesso("Conta criada! Agora é só entrar.");

            txtUsuario.setText(usuario.trim());
            txtSenha.clear();
            limparCadastro();
            aoSelecionarEntrar();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }
    }

    private void limparCadastro() {
        txtCadNome.clear();
        txtCadUsuario.clear();
        txtCadEmail.clear();
        txtCadSenha.clear();
        txtCadConfirmar.clear();
    }
}
