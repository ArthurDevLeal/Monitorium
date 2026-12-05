package monitorium.grupo.model;
import java.time.LocalDateTime;
import monitorium.comum.util.Exigir;

public class Mensagem {

    private final String id;
    private final String disciplinaId;
    private final String usuarioId;
    private final String conteudo;
    private final LocalDateTime dataHora;

    public Mensagem(String id, String disciplinaId, String usuarioId,
                    String conteudo, LocalDateTime dataHora) {
        this.id = Exigir.exigir(id, "id");
        this.disciplinaId = Exigir.exigir(disciplinaId, "disciplina");
        this.usuarioId = Exigir.exigir(usuarioId, "usuário");
        this.conteudo = Exigir.exigir(conteudo, "conteúdo da mensagem");
        this.dataHora = Exigir.exigir(dataHora, "data e hora");
    }

    public Mensagem(String id, String disciplinaId, String usuarioId,
                    String conteudo) {
        this(id, disciplinaId, usuarioId, conteudo, LocalDateTime.now());
    }

    public String getId() {
        return id;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public String getConteudo() {
        return conteudo;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    @Override
    public String toString() {
        return conteudo;
    }
}