package monitorium.grupo.repository;

import java.time.LocalDateTime;
import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.repository.CsvRepository;
import monitorium.grupo.model.Material;

public class MaterialCSVRepository extends CsvRepository<Material> {

    public MaterialCSVRepository() {
        super("materiais.csv",
                "id;disciplinaId;nomeArquivo;caminhoArquivo;usuarioId;dataEnvio");
    }

    @Override
    protected String[] paraCampos(Material material) {
        return new String[]{
            material.getId(),
            material.getDisciplinaId(),
            material.getNomeArquivo(),
            material.getCaminhoArquivo(),
            material.getUsuarioId(),
            material.getDataEnvio().toString()
        };
    }

    @Override
    protected Material deCampos(String[] campos) {
        if (campos.length != 6) {
            throw new MonitoriumException(
                    "Linha inválida em materiais.csv: esperava 6 campos e veio "
                    + campos.length);
        }

        try {
            return new Material(
                    campos[0],
                    campos[1],
                    campos[2],
                    campos[3],
                    campos[4],
                    LocalDateTime.parse(campos[5])
            );
        } catch (RuntimeException e) {
            throw new MonitoriumException(
                    "Não foi possível interpretar um material de materiais.csv.", e);
        }
    }

    @Override
    protected String getId(Material material) {
        return material.getId();
    }
}
