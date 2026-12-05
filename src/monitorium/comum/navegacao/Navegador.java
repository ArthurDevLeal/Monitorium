package monitorium.comum.navegacao;

import monitorium.comum.excecao.MonitoriumException;
import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;

public final class Navegador {

    private Navegador() {
    }

    public static void irPara(Node origem, String arquivoFxml) {
        URL local = Navegador.class.getResource("/monitorium/view/" + arquivoFxml);
        if (local == null) {
            throw new MonitoriumException("Tela não encontrada: " + arquivoFxml);
        }
        try {
            Scene cena = origem.getScene();
            cena.setRoot(new FXMLLoader(local).load());
        } catch (IOException e) {
            throw new MonitoriumException("Não foi possível abrir a tela " + arquivoFxml, e);
        }
    }
}
