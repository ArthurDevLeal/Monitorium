package monitorium.relatorio.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import monitorium.comum.excecao.ArquivoException;

public class RelatorioExportacaoRepository {

    public Path exportar(Path destino, List<String[]> linhas) {
        StringBuilder sb = new StringBuilder();
        for (String[] campos : linhas) {
            for (int i = 0; i < campos.length; i++) {
                if (i > 0) sb.append(';');
                sb.append(campos[i] == null ? "" : campos[i].replace(";", ","));
            }
            sb.append('\n');
        }
        try {
            if (destino.toAbsolutePath().getParent() != null) {
                Files.createDirectories(destino.toAbsolutePath().getParent());
            }
            Files.writeString(destino, sb.toString(), StandardCharsets.UTF_8);
            return destino;
        } catch (IOException e) {
            throw new ArquivoException("Não foi possível exportar o relatório para " + destino, e);
        }
    }
}
