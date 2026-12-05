package monitorium.app;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.util.Mensagens;
import monitorium.usuario.service.AuthService;

public class Main extends Application {

    public static final String ICONE_MASCOTE = "/monitorium/view/assets/coruja-monitorium.jpg";

    @Override
    public void start(Stage janela) throws IOException {
        try {
            new AuthService().criarAdministradorInicial();
        } catch (MonitoriumException e) {
            Mensagens.erro(e.getMessage());
        }

        Parent raiz = new FXMLLoader(Main.class.getResource("/monitorium/view/usuario/login.fxml")).load();
        Rectangle2D limitesTela = Screen.getPrimary().getVisualBounds();
        janela.setTitle("Monitorium");
        janela.getIcons().add(new Image(Main.class.getResourceAsStream(ICONE_MASCOTE)));
        janela.setScene(new Scene(raiz, limitesTela.getWidth(), limitesTela.getHeight()));
        janela.setMinWidth(960);
        janela.setMinHeight(640);
        janela.setMaximized(true);
        janela.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
