package monitorium.grupo.model;

import java.time.LocalDateTime;
import monitorium.comum.util.Exigir;

public class Material {

    private final String id;
    private final String disciplinaId;
    private final String nomeArquivo;
    private final String caminhoArquivo;
    private final String usuarioId;
    private final LocalDateTime dataEnvio;

    public Material(String id, String disciplinaId, String nomeArquivo,
                    String caminhoArquivo, String usuarioId,
                    LocalDateTime dataEnvio) {
        this.id = Exigir.exigir(id, "id");
        this.disciplinaId = Exigir.exigir(disciplinaId, "disciplina");
        this.nomeArquivo = Exigir.exigir(nomeArquivo, "nome do arquivo");
        this.caminhoArquivo = Exigir.exigir(caminhoArquivo, "caminho do arquivo");
        this.usuarioId = Exigir.exigir(usuarioId, "usuário");
        this.dataEnvio = Exigir.exigir(dataEnvio, "data de envio");
    }

    public Material(String id, String disciplinaId, String nomeArquivo,
                    String caminhoArquivo, String usuarioId) {
        this(id, disciplinaId, nomeArquivo, caminhoArquivo, usuarioId,
                LocalDateTime.now());
    }

    public String getId() {
        return id;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public String getCaminhoArquivo() {
        return caminhoArquivo;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    @Override
    public String toString() {
        return nomeArquivo;
    }
}
